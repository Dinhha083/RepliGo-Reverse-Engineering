package com.cerience.reader.app;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import com.microsoft.live.OAuth;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class ServiceRequest extends Thread {
    public static final String SAPI_ACTIVATE = "activate";
    public static final String SAPI_CHECK_FOR_UPDATES = "checkForUpdates";
    public static final String SAPI_DEACTIVATE = "deactivate";
    public static final String SAPI_REGISTER = "register";
    private static String SERVICE_END_POINT = "https://www.cerience.com/service/reader/api/";
    public static final String SR_ERROR = "Error";
    public static final String SR_SUCCESS = "Success";
    boolean _cancelled;
    Context _ctx;
    Handler _handler;
    Hashtable<String, String> _nvp = new Hashtable<>();
    ProgressDialog _progress;
    String _request;
    Hashtable<String, String> _response;

    private UrlEncodedFormEntity getPostEntity() {
        List<NameValuePair> post = new ArrayList<>();
        post.add(new BasicNameValuePair("appver", Utils.getAppVersionName(this._ctx)));
        post.add(new BasicNameValuePair("devname", Build.MODEL));
        post.add(new BasicNameValuePair("jdever", "3.5.1"));
        post.add(new BasicNameValuePair("lang", Locale.getDefault().getLanguage()));
        if (Locale.getDefault().getCountry() != null) {
            post.add(new BasicNameValuePair(OAuth.LOCALE, Locale.getDefault().getCountry()));
        }
        post.add(new BasicNameValuePair("osplat", "an"));
        post.add(new BasicNameValuePair("osver", Build.VERSION.RELEASE));
        Enumeration<String> keys = this._nvp.keys();
        while (keys.hasMoreElements()) {
            String name = keys.nextElement();
            String value = this._nvp.get(name);
            post.add(new BasicNameValuePair(name, value));
        }
        try {
            return new UrlEncodedFormEntity(post, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    private Hashtable<String, String> parseContent(byte[] content) {
        Hashtable<String, String> ht = new Hashtable<>();
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(content);
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(bis);
            Element rootElement = document.getDocumentElement();
            rootElement.normalize();
            for (Node node = rootElement.getFirstChild(); node != null; node = node.getNextSibling()) {
                NodeList childNodes = node.getChildNodes();
                int numChildren = childNodes.getLength();
                Node firstChild = childNodes.item(0);
                if (numChildren == 1 && firstChild.getNodeType() == 3) {
                    ht.put(node.getNodeName(), firstChild.getNodeValue());
                }
            }
        } catch (Exception e) {
            System.err.println("Exception in parseContent.");
        }
        return ht;
    }

    public void register(Context ctx, String firstName, String lastName, String email) {
        this._ctx = ctx;
        this._request = SAPI_REGISTER;
        this._nvp.put("firstname", firstName);
        this._nvp.put("lastname", lastName);
        this._nvp.put("email", email);
        showProgress(ctx, C0180R.string.cer_progress_registering);
        start();
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0061 A[Catch: IOException -> 0x00a6, TRY_LEAVE, TryCatch #2 {IOException -> 0x00a6, blocks: (B:12:0x005c, B:14:0x0061), top: B:57:0x005c }] */
    /* JADX WARN: Code duplicated, block: B:29:0x0084 A[Catch: IOException -> 0x00ad, TRY_LEAVE, TryCatch #6 {IOException -> 0x00ad, blocks: (B:27:0x007f, B:29:0x0084), top: B:60:0x007f }] */
    /* JADX WARN: Code duplicated, block: B:32:0x008b  */
    /* JADX WARN: Code duplicated, block: B:37:0x0099 A[Catch: IOException -> 0x00a8, TRY_LEAVE, TryCatch #1 {IOException -> 0x00a8, blocks: (B:35:0x0094, B:37:0x0099), top: B:55:0x0094 }] */
    /* JADX WARN: Code duplicated, block: B:40:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:65:? A[SYNTHETIC] */
    @Override // java.lang.Thread, java.lang.Runnable
    public void run() throws Throwable {
        String url = String.valueOf(SERVICE_END_POINT) + this._request + Account.DIR_ROOT;
        HttpPost post = new HttpPost(url);
        post.setEntity(getPostEntity());
        DefaultHttpClient client = new DefaultHttpClient();
        InputStream is = null;
        ByteArrayOutputStream bos = null;
        try {
            try {
                HttpResponse response = client.execute(post);
                is = response.getEntity().getContent();
                ByteArrayOutputStream bos2 = new ByteArrayOutputStream();
                try {
                    byte[] buff = new byte[256];
                    while (true) {
                        int len = is.read(buff);
                        if (len == -1) {
                            break;
                        } else {
                            bos2.write(buff, 0, len);
                        }
                    }
                    if (!this._cancelled) {
                        this._response = parseContent(bos2.toByteArray());
                    }
                    if (is != null) {
                        try {
                            is.close();
                            if (bos2 != null) {
                                bos2.close();
                            }
                        } catch (IOException e) {
                        }
                    } else if (bos2 != null) {
                        bos2.close();
                    }
                    if (this._handler != null) {
                        this._handler.sendEmptyMessage(0);
                    }
                    bos = bos2;
                } catch (IOException e2) {
                    bos = bos2;
                    System.err.println("IOException in ServiceRequest.");
                    if (is != null) {
                        try {
                            is.close();
                            if (bos != null) {
                                bos.close();
                            }
                        } catch (IOException e3) {
                            if (this._handler != null) {
                                this._handler.sendEmptyMessage(0);
                            }
                        }
                    } else if (bos != null) {
                        bos.close();
                    }
                    if (this._handler != null) {
                        this._handler.sendEmptyMessage(0);
                    }
                } catch (Throwable th) {
                    th = th;
                    bos = bos2;
                    if (is != null) {
                        try {
                            is.close();
                            if (bos != null) {
                                bos.close();
                            }
                        } catch (IOException e4) {
                            if (this._handler != null) {
                                this._handler.sendEmptyMessage(0);
                                throw th;
                            }
                            throw th;
                        }
                    } else if (bos != null) {
                        bos.close();
                    }
                    if (this._handler != null) {
                        this._handler.sendEmptyMessage(0);
                        throw th;
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (IOException e5) {
        }
    }

    private void showProgress(Context ctx, int resID) {
        this._handler = new Handler() { // from class: com.cerience.reader.app.ServiceRequest.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                String msg;
                if (ServiceRequest.this._progress != null) {
                    ServiceRequest.this._progress.dismiss();
                    ServiceRequest.this._progress = null;
                }
                if (!ServiceRequest.this._cancelled && ServiceRequest.this._response != null && (msg = ServiceRequest.this._response.get("msg")) != null) {
                    Utils.showAlertDlg(ServiceRequest.this._ctx, msg, false);
                }
            }
        };
        this._progress = ProgressDialog.show(ctx, null, ctx.getResources().getString(resID), true, true, new DialogInterface.OnCancelListener() { // from class: com.cerience.reader.app.ServiceRequest.2
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                ServiceRequest.this._cancelled = true;
            }
        });
    }
}
