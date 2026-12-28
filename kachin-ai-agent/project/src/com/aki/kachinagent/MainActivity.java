package com.aki.kachinagent;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private WebView webView;
    private static final int VOICE_REQUEST = 2001;
    private static final int CAPTURE_REQUEST = 2002;
    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private HandlerThread captureThread;
    private Handler captureHandler;

    private void js(final String code) {
        runOnUiThread(new Runnable() {
            public void run() {
                if (webView != null) webView.evaluateJavascript(code, null);
            }
        });
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("'", "\\'")
                .replace("\n", " ").replace("\r", " ");
    }

    private void launch(final Intent intent, final String failMsg) {
        runOnUiThread(new Runnable() {
            public void run() {
                try {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    js("window.onActionResult&&window.onActionResult(true)");
                } catch (Exception ex) {
                    Toast.makeText(MainActivity.this, failMsg, Toast.LENGTH_LONG).show();
                    js("window.onActionResult&&window.onActionResult(false)");
                }
            }
        });
    }

    private Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    public class Bridge {
        @JavascriptInterface
        public void toast(final String msg) {
            runOnUiThread(new Runnable() {
                public void run() { Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show(); }
            });
        }

        @JavascriptInterface
        public void openYouTube(final String query) {
            String q = query == null ? "" : query.trim();
            try {
                if (q.length() > 0) {
                    launch(view("https://www.youtube.com/results?search_query=" +
                        URLEncoder.encode(q, "UTF-8")), "YouTube ဖွင့်လို့ မရပါ");
                } else {
                    Intent i = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
                    if (i != null) launch(i, "YouTube ဖွင့်လို့ မရပါ");
                    else launch(view("https://www.youtube.com"), "YouTube ဖွင့်လို့ မရပါ");
                }
            } catch (Exception e) { toast("YouTube ဖွင့်လို့ မရပါ"); }
        }

        @JavascriptInterface
        public void openSearch(final String query) {
            try {
                launch(view("https://www.google.com/search?q=" +
                    URLEncoder.encode(query == null ? "" : query, "UTF-8")), "Browser ဖွင့်လို့ မရပါ");
            } catch (Exception e) { toast("Browser ဖွင့်လို့ မရပါ"); }
        }

        @JavascriptInterface
        public void openUrl(final String url) {
            if (url != null && (url.startsWith("https://") || url.startsWith("http://")))
                launch(view(url), "Link ဖွင့်လို့ မရပါ");
            else toast("Link မမှန်ပါ");
        }

        @JavascriptInterface
        public void openSettings() {
            launch(new Intent(Settings.ACTION_SETTINGS), "Settings ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openAccessibilitySettings() {
            launch(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
                "Accessibility Settings ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openCamera() {
            launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE), "Camera ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openGallery() {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setType("image/*");
            launch(Intent.createChooser(i, "Gallery ရွေးပါ"), "Gallery ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openFiles() {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            launch(Intent.createChooser(i, "ဖိုင် ရွေးပါ"), "Files ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openDialer(final String number) {
            String n = number == null ? "" : number.replaceAll("[^0-9+*#]", "");
            launch(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + n)), "Dialer ဖွင့်လို့ မရပါ");
        }

        @JavascriptInterface
        public void openApp(final String pkg) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
                        if (i != null) {
                            startActivity(i);
                            js("window.onActionResult&&window.onActionResult(true)");
                        } else {
                            Toast.makeText(MainActivity.this, "App မတွေ့ပါ", Toast.LENGTH_LONG).show();
                            js("window.onActionResult&&window.onActionResult(false)");
                        }
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "App ဖွင့်လို့ မရပါ", Toast.LENGTH_LONG).show();
                        js("window.onActionResult&&window.onActionResult(false)");
                    }
                }
            });
        }

        @JavascriptInterface
        public void startVoice() {
            runOnUiThread(new Runnable() {
                public void run() {
                    Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "my-MM");
                    i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "my-MM");
                    i.putExtra(RecognizerIntent.EXTRA_PROMPT, "အမိန့် ပြောပါ 🎤");
                    try {
                        startActivityForResult(i, VOICE_REQUEST);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this,
                            "အသံမှတ်စနစ် မရပါ — စာရိုက်ပြီး ခိုင်းပါ", Toast.LENGTH_LONG).show();
                        js("window.onVoiceError&&window.onVoiceError()");
                    }
                }
            });
        }

        @JavascriptInterface
        public String listDownloads() {
            JSONArray arr = new JSONArray();
            try {
                addDir(arr, Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS));
                File ext = getExternalFilesDir(null);
                if (ext != null) addDir(arr, ext);
            } catch (Exception ignored) {}
            return arr.toString();
        }

        private void addDir(JSONArray arr, File dir) throws Exception {
            if (dir == null || !dir.exists()) return;
            File[] files = dir.listFiles();
            if (files == null) return;
            for (File f : files) {
                if (!f.isFile()) continue;
                JSONObject o = new JSONObject();
                o.put("name", f.getName());
                o.put("size", f.length());
                o.put("path", f.getAbsolutePath());
                arr.put(o);
                if (arr.length() >= 200) return;
            }
        }

        @JavascriptInterface
        public void openFile(final String path) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        File f = new File(path);
                        if (!f.exists()) { toast("ဖိုင် မတွေ့ပါ"); return; }
                        String mime = "*/*";
                        String name = f.getName();
                        int dot = name.lastIndexOf('.');
                        if (dot >= 0) {
                            String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                                name.substring(dot + 1).toLowerCase());
                            if (m != null) mime = m;
                        }
                        Uri uri = Uri.parse("content://com.aki.kachinagent.files/file?path=" +
                            URLEncoder.encode(f.getAbsolutePath(), "UTF-8"));
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setDataAndType(uri, mime);
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                                   Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(Intent.createChooser(i, "ဖွင့်ရန် App ရွေးပါ"));
                    } catch (Exception e) {
                        toast("ဖိုင် ဖွင့်လို့ မရပါ");
                    }
                }
            });
        }

        @JavascriptInterface
        public boolean deleteFile(final String path) {
            try {
                File f = new File(path);
                String canon = f.getCanonicalPath();
                File dl = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS);
                File ext = getExternalFilesDir(null);
                boolean ok = (dl != null && canon.startsWith(dl.getCanonicalPath() + "/")) ||
                             (ext != null && canon.startsWith(ext.getCanonicalPath() + "/"));
                if (!ok || !f.isFile()) return false;
                return f.delete();
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public boolean isAccessibilityOn() {
            return AgentAccessibilityService.instance != null;
        }

        @JavascriptInterface
        public boolean accessibilityAction(final String action) {
            AgentAccessibilityService svc = AgentAccessibilityService.instance;
            if (svc == null) return false;
            return svc.doAction(action);
        }

        @JavascriptInterface
        public void startScreenCapture() {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        if (Build.VERSION.SDK_INT < 21) {
                            js("window.onScreenStatus&&window.onScreenStatus(false,'Android version နိမ့်လွန်းပါတယ်')");
                            return;
                        }
                        MediaProjectionManager mpm = (MediaProjectionManager)
                            getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                        startActivityForResult(mpm.createScreenCaptureIntent(), CAPTURE_REQUEST);
                    } catch (Exception e) {
                        js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share စလို့ မရပါ')");
                    }
                }
            });
        }

        @JavascriptInterface
        public void captureScreenshot() {
            if (projection == null) {
                js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share အရင် ဖွင့်ပါ')");
                return;
            }
            try {
                final DisplayMetrics dm = getResources().getDisplayMetrics();
                final int w = dm.widthPixels, h = dm.heightPixels, dpi = dm.densityDpi;
                if (captureThread == null) {
                    captureThread = new HandlerThread("capture");
                    captureThread.start();
                    captureHandler = new Handler(captureThread.getLooper());
                }
                if (imageReader != null) imageReader.close();
                imageReader = ImageReader.newInstance(w, h, 0x1 /* RGBA_8888 */, 2);
                if (virtualDisplay != null) virtualDisplay.release();
                virtualDisplay = projection.createVirtualDisplay(
                    "KachinCapture", w, h, dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    imageReader.getSurface(), null, captureHandler);
                captureHandler.postDelayed(new Runnable() {
                    public void run() {
                        Image image = null;
                        try {
                            image = imageReader.acquireLatestImage();
                            if (image == null) {
                                js("window.onScreenStatus&&window.onScreenStatus(false,'Screenshot မရပါ — ထပ်ကြိုးစားပါ')");
                                return;
                            }
                            Image.Plane[] planes = image.getPlanes();
                            ByteBuffer buf = planes[0].getBuffer();
                            int pixelStride = planes[0].getPixelStride();
                            int rowStride = planes[0].getRowStride();
                            int rowPadding = rowStride - pixelStride * w;
                            Bitmap bmp = Bitmap.createBitmap(
                                w + rowPadding / pixelStride, h, Bitmap.Config.ARGB_8888);
                            bmp.copyPixelsFromBuffer(buf);
                            Bitmap cropped = Bitmap.createBitmap(bmp, 0, 0, w, h);
                            File dir = new File(getFilesDir(), "screenshots");
                            if (!dir.exists()) dir.mkdirs();
                            File out = new File(dir, "shot-" + System.currentTimeMillis() + ".png");
                            FileOutputStream fos = new FileOutputStream(out);
                            cropped.compress(Bitmap.CompressFormat.PNG, 100, fos);
                            fos.close();
                            int tw = 480;
                            int th = Math.max(1, h * tw / w);
                            Bitmap thumb = Bitmap.createScaledBitmap(cropped, tw, th, true);
                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                            thumb.compress(Bitmap.CompressFormat.JPEG, 70, baos);
                            String b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
                            js("window.onScreenshot&&window.onScreenshot('data:image/jpeg;base64," +
                               b64 + "','" + esc(out.getAbsolutePath()) + "')");
                        } catch (Exception e) {
                            js("window.onScreenStatus&&window.onScreenStatus(false,'Screenshot ရိုက်လို့ မရပါ')");
                        } finally {
                            if (image != null) image.close();
                            if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
                        }
                    }
                }, 600);
            } catch (Exception e) {
                js("window.onScreenStatus&&window.onScreenStatus(false,'Screenshot ရိုက်လို့ မရပါ')");
            }
        }

        @JavascriptInterface
        public void stopScreenCapture() {
            try {
                if (virtualDisplay != null) { virtualDisplay.release(); virtualDisplay = null; }
                if (projection != null) { projection.stop(); projection = null; }
                stopService(new Intent(MainActivity.this, CaptureService.class));
            } catch (Exception ignored) {}
            js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share ပိတ်လိုက်ပါပြီ')");
        }

        @JavascriptInterface
        public boolean isScreenCaptureOn() { return projection != null; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        webView.addJavascriptInterface(new Bridge(), "Android");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("file:///android_asset/")) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
                catch (Exception ignored) {}
                return true;
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("file:///android_asset/index.html");
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT <= 28) {
            try {
                if (checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
                    requestPermissions(new String[]{
                        "android.permission.WRITE_EXTERNAL_STORAGE",
                        "android.permission.READ_EXTERNAL_STORAGE"}, 3001);
                }
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST) {
            String text = "";
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> results =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty()) text = results.get(0);
            }
            if (text.length() > 0)
                js("window.onVoiceResult&&window.onVoiceResult('" + esc(text) + "')");
            else
                js("window.onVoiceError&&window.onVoiceError()");
        } else if (requestCode == CAPTURE_REQUEST) {
            if (resultCode == RESULT_OK && data != null) {
                try {
                    Intent svc = new Intent(this, CaptureService.class);
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
                    else startService(svc);
                    MediaProjectionManager mpm = (MediaProjectionManager)
                        getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                    projection = mpm.getMediaProjection(resultCode, data);
                    if (projection != null) {
                        projection.registerCallback(new MediaProjection.Callback() {
                            @Override public void onStop() {
                                projection = null;
                                js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share ရပ်သွားပါပြီ')");
                            }
                        }, null);
                        js("window.onScreenStatus&&window.onScreenStatus(true,'Screen Share ဖွင့်ပြီးပါပြီ')");
                    } else {
                        js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share မရပါ')");
                    }
                } catch (Exception e) {
                    js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share စလို့ မရပါ — ဖုန်းက ခွင့်မပြုပါ')");
                }
            } else {
                js("window.onScreenStatus&&window.onScreenStatus(false,'Screen Share ခွင့်မပြုလိုက်ပါ')");
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        try {
            if (virtualDisplay != null) virtualDisplay.release();
            if (projection != null) projection.stop();
            stopService(new Intent(this, CaptureService.class));
            if (captureThread != null) captureThread.quitSafely();
        } catch (Exception ignored) {}
        super.onDestroy();
    }
}
