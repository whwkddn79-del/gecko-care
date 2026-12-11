from pathlib import Path
from playwright.sync_api import sync_playwright
root = Path(__file__).resolve().parents[1] / 'app/src/main/assets'
url = (root / 'index.html').as_uri()
with sync_playwright() as p:
    browser = p.chromium.launch(executable_path='/usr/bin/chromium', args=['--no-sandbox'])
    page = browser.new_page(viewport={'width': 390, 'height': 844}, is_mobile=True, has_touch=True)
    errors = []
    page.on('pageerror', lambda e: errors.append(str(e)))
    page.goto(url)
    assert page.locator('#lastFeed').inner_text() == '아직 기록 없음'
    page.locator('#feedBtn').click()
    assert '다 먹음' in page.locator('#feedState').inner_text()
    page.locator('.amt-pill[data-amt=some]').click()
    assert '조금' in page.locator('#feedState').inner_text()
    assert page.locator('.day-cell.today .cal-icon.feed.some').count() == 1
    page.locator('.amt-pill[data-amt=none]').click()
    assert page.locator('.day-cell.today .cal-icon.feed.none').count() == 1
    page.locator('#cleanBtn').click()
    assert page.locator('.day-cell.today .cal-icon.clean').count() == 1
    page.reload()
    assert '안 먹음' in page.locator('#feedState').inner_text() and '완료' in page.locator('#cleanState').inner_text()
    page.locator('#feedBtn').click()
    assert page.locator('.day-cell.today .cal-icon.feed').count() == 0
    assert page.locator('.day-cell.today .cal-icon.clean').count() == 1
    page.locator('.log-del-btn').click()
    assert page.locator('.day-cell.today .cal-icon.clean').count() == 0
    page.evaluate("localStorage.setItem('gecko_2026-01-02', JSON.stringify({feed:true,clean:true}))")
    page.reload()
    assert page.locator('.feed-log-row').count() == 1
    assert page.locator('.amt-pill.on').inner_text() == '다 먹음'
    page.locator('#feedLogHead').click()
    assert page.locator('#feedLogList').is_hidden()
    page.locator('#feedLogHead').click()
    assert page.locator('#feedLogList').is_visible()
    month=page.locator('#calMonth').inner_text()
    page.locator('#prevBtn').click()
    assert page.locator('#calMonth').inner_text() != month
    page.locator('button.day-cell').first.click()
    page.locator('#cleanBtn').click()
    assert '완료' in page.locator('#cleanState').inner_text()
    page.locator('#todayBtn').click()
    assert page.locator('#calMonth').inner_text() == month
    tip=page.locator('#tipText').inner_text()
    page.locator('#tipCard').click()
    assert page.locator('#tipText').inner_text() != tip
    assert not errors, errors
    print('PASS: 먹이 3단계, 달력 아이콘, 청소, 재접속 저장, 먹이 취소, 행 삭제, 구형 기록 호환, 기록 접기, 월 이동, 과거 날짜 수정, 상식 카드. JS 오류 0건. (Chromium 모바일 뷰포트; Android 실기기 아님)')
    browser.close()

