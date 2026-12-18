package com.jangwoo.geckocare;

import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.Insets;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

/**
 * API 30+ 전용 시스템 바/인셋 처리.
 * MainActivity(minSdk 24)의 바이트코드가 API 29/30 전용 타입을 직접 참조하지 않도록
 * 이 클래스에 격리했다. Build.VERSION.SDK_INT >= 30 일 때만 로드·호출된다.
 */
@TargetApi(30)
final class SystemBarsApi30 {
    private SystemBarsApi30() { }

    static void apply(Activity activity, View root, boolean dark) {
        if (activity == null || root == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        window.setDecorFitsSystemWindows(false);
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
        }
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                try {
                    if (insets != null) {
                        Insets bars = insets.getInsets(
                                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                        v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    }
                } catch (Throwable ignored) { }
                return insets;
            }
        });
    }
}
