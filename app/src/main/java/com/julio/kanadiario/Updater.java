package com.julio.kanadiario;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Consulta o último release no GitHub e baixa o APK. Chamar fora da thread principal. */
final class Updater {
    static final String API = "https://api.github.com/repos/julimonteiro/kana/releases/latest";

    interface Progress { void on(int percent); }

    static final class Release {
        final long code;
        final String url;
        Release(long code, String url) { this.code = code; this.url = url; }
    }

    private static HttpURLConnection open(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "kana-diario-app");
        c.setRequestProperty("Accept", "application/vnd.github+json");
        return c;
    }

    /** O tag do release é "v<versionCode>", e o asset é o APK. */
    static Release latest() throws Exception {
        HttpURLConnection c = open(API);
        if (c.getResponseCode() != 200) throw new Exception("GitHub respondeu " + c.getResponseCode());
        StringBuilder sb = new StringBuilder();
        try (InputStream in = c.getInputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
        }
        JSONObject j = new JSONObject(sb.toString());
        long code = Long.parseLong(j.getString("tag_name").replaceAll("[^0-9]", ""));
        JSONArray assets = j.getJSONArray("assets");
        for (int i = 0; i < assets.length(); i++) {
            JSONObject a = assets.getJSONObject(i);
            if (a.getString("name").endsWith(".apk")) return new Release(code, a.getString("browser_download_url"));
        }
        throw new Exception("Release sem APK");
    }

    static void download(String url, File dest, Progress p) throws Exception {
        File dir = dest.getParentFile();
        if (!dir.exists()) dir.mkdirs();
        File tmp = new File(dir, dest.getName() + ".part");
        HttpURLConnection c = open(url);
        if (c.getResponseCode() != 200) throw new Exception("Download falhou: " + c.getResponseCode());
        long total = c.getContentLengthLong(), done = 0;
        int last = -1;
        try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[32768];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                done += n;
                if (total > 0) {
                    int pc = (int) (done * 100 / total);
                    if (pc != last) { last = pc; p.on(pc); }
                }
            }
        }
        if (total > 0 && done != total) { tmp.delete(); throw new Exception("Download incompleto"); }
        if (dest.exists()) dest.delete();
        if (!tmp.renameTo(dest)) throw new Exception("Não consegui salvar o APK");
    }
}
