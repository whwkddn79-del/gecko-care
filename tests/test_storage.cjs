const fs = require('node:fs');
const vm = require('node:vm');
const assert = require('node:assert/strict');
const path = require('node:path');
const html = fs.readFileSync(path.join(__dirname,'../app/src/main/assets/index.html'),'utf8');
const js = html.match(/<script>([\s\S]*?)<\/script>/)[1];
new vm.Script(js); // syntax-check the entire app
const store = new Map();
const localStorage = {get length(){return store.size}, key:i=>[...store.keys()][i], getItem:k=>store.get(k)??null, setItem:(k,v)=>store.set(k,String(v)), removeItem:k=>store.delete(k)};
const ctx = vm.createContext({localStorage,assert});
vm.runInContext(js.split('    const now = new Date();')[0] + `
const day='2026-12-11';
assert.equal(getDayData(day).amt,null);
for (const amt of ['all','some','none']) {setDayData(day,{amt,clean:true});assert.equal(getDayData(day).amt,amt);assert.equal(getDayData(day).clean,true);}
setDayData(day,{amt:null,clean:true});assert.equal(getDayData(day).amt,null);assert.equal(getDayData(day).clean,true);
setDayData(day,{amt:null,clean:false});assert.equal(localStorage.getItem(PREFIX+day),null);
localStorage.setItem(PREFIX+'2026-12-09',JSON.stringify({feed:true,clean:true}));assert.equal(getDayData('2026-12-09').feed,true);assert.equal(getDayData('2026-12-09').amt,null);assert.equal(getDayData('2026-12-09').clean,true);
localStorage.setItem(PREFIX+'2026-12-08',JSON.stringify({clean:true}));assert.equal(getDayData('2026-12-08').clean,true);
setDayData(day,{amt:'some',clean:false});assert.equal(getAllRecords().map(r=>r.dateKey).join(','),'2026-12-11,2026-12-09,2026-12-08');
assert.equal(formatRelative('2026-12-09',day),'2일 전 (12/9)');
assert.equal(toKey(parseKey(day)),day);
localStorage.setItem(PREFIX+'2026-12-10','bad-json');assert.equal(getDayData('2026-12-10').amt,null);
`,ctx);
console.log('PASS: 전체 JS 문법, 먹이 3단계 저장, 청소, 먹이 취소, 빈 기록 삭제, 기존 feed:true 형식 호환, 날짜순 정렬, 날짜 변환 및 잘못된 JSON 처리. DOM/UI/실제 WebView/기기 테스트가 아닌 저장 로직 단위 검증.');
