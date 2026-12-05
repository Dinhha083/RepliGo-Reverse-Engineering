package com.cerience.reader.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.google.android.gms.plus.PlusShare;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class PrintDialog extends Activity {
    private static final String CLOSE_POST_MESSAGE_NAME = "cp-dialog-on-close";
    private static final String CONTENT_TRANSFER_ENCODING = "base64";
    private static final String JS_INTERFACE = "AndroidPrintDialog";
    private static final String PRINT_DIALOG_URL = "https://www.google.com/cloudprint/dialog.html";
    private static final int ZXING_SCAN_REQUEST = 65743;
    private static final String ZXING_URL = "http://zxing.appspot.com";
    Intent cloudPrintIntent;
    private WebView dialogWebView;

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        setContentView(C0180R.layout.cer_print);
        this.dialogWebView = (WebView) findViewById(C0180R.id.cer_webview);
        this.cloudPrintIntent = getIntent();
        WebSettings settings = this.dialogWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        this.dialogWebView.setWebViewClient(new PrintDialogWebClient(this, null));
        this.dialogWebView.addJavascriptInterface(new PrintDialogJavaScriptInterface(), JS_INTERFACE);
        this.dialogWebView.loadUrl(PRINT_DIALOG_URL);
    }

    @Override // android.app.Activity
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        if (requestCode == ZXING_SCAN_REQUEST && resultCode == -1) {
            this.dialogWebView.loadUrl(intent.getStringExtra("SCAN_RESULT"));
        }
    }

    final class PrintDialogJavaScriptInterface {
        PrintDialogJavaScriptInterface() {
        }

        public String getType() {
            return PrintDialog.this.cloudPrintIntent.getType();
        }

        public String getTitle() {
            return PrintDialog.this.cloudPrintIntent.getExtras().getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_TITLE);
        }

        public String getContent() {
            try {
                ContentResolver contentResolver = PrintDialog.this.getContentResolver();
                InputStream is = contentResolver.openInputStream(PrintDialog.this.cloudPrintIntent.getData());
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n = is.read(buffer); n >= 0; n = is.read(buffer)) {
                    baos.write(buffer, 0, n);
                }
                is.close();
                baos.flush();
                return Base64.encodeBytes(baos.toByteArray(), 0);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                return StringUtils.EMPTY;
            } catch (IOException e2) {
                e2.printStackTrace();
                return StringUtils.EMPTY;
            }
        }

        public String getEncoding() {
            return PrintDialog.CONTENT_TRANSFER_ENCODING;
        }

        public void onPostMessage(String message) {
            if (message.startsWith(PrintDialog.CLOSE_POST_MESSAGE_NAME)) {
                PrintDialog.this.finish();
            }
        }
    }

    private final class PrintDialogWebClient extends WebViewClient {
        private PrintDialogWebClient() {
        }

        /* synthetic */ PrintDialogWebClient(PrintDialog printDialog, PrintDialogWebClient printDialogWebClient) {
            this();
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url.startsWith(PrintDialog.ZXING_URL)) {
                Intent intentScan = new Intent("com.google.zxing.client.android.SCAN");
                intentScan.putExtra("SCAN_MODE", "QR_CODE_MODE");
                try {
                    PrintDialog.this.startActivityForResult(intentScan, PrintDialog.ZXING_SCAN_REQUEST);
                    return false;
                } catch (ActivityNotFoundException e) {
                    view.loadUrl(url);
                    return false;
                }
            }
            view.loadUrl(url);
            return false;
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView view, String url) {
            if (PrintDialog.PRINT_DIALOG_URL.equals(url)) {
                view.loadUrl("javascript:printDialog.setPrintDocument(printDialog.createPrintDocument(window.AndroidPrintDialog.getType(),window.AndroidPrintDialog.getTitle(),window.AndroidPrintDialog.getContent(),window.AndroidPrintDialog.getEncoding()))");
                view.loadUrl("javascript:window.addEventListener('message',function(evt){window.AndroidPrintDialog.onPostMessage(evt.data)}, false)");
            }
        }
    }
}
