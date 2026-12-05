package com.sanamessut.app;

import android.os.Bundle;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private SystemTtsPlugin systemTts;

    @Override
    public void onStart() {
        super.onStart();
        // Sistem TTS köprüsünü WebView'e bir kez bağla.
        if (systemTts == null) {
            WebView webView = this.bridge.getWebView();
            systemTts = new SystemTtsPlugin(this, webView);
            webView.addJavascriptInterface(systemTts, "SystemTts");
        }
    }

    @Override
    protected void onDestroy() {
        if (systemTts != null) {
            systemTts.shutdown();
        }
        super.onDestroy();
    }
}
