package es.mando.tele;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Collections;

public class Main extends Activity {
    private static final int YOUTUBE = -1, FIND = -2, NETFLIX = -3;
    private static final int DARK = 0xFF272D36, BLUE = 0xFF2D5BD0, RED = 0xFF8C2F2F;
    private final ExecutorService net = Executors.newSingleThreadExecutor();
    private TextView status;
    private String ip;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        ip = getPreferences(MODE_PRIVATE).getString("ip", Config.TV_IP);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10), dp(10), dp(10), dp(10));

        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        status.setTextColor(0xFF9AA6B8);
        status.setTextSize(18);
        status.setText(ip.isEmpty() ? "Sin tele todavía" : "Tele: " + ip);
        root.addView(status);

        row(root, b("Encender\nApagar", 1012, RED), b("Fuente", 1056, DARK));
        row(root, b("YouTube", YOUTUBE, 0xFFC4302B), b("Netflix", NETFLIX, 0xFF000000));
        gap(root);
        row(root, b("Volumen\n+", 1016, DARK), b("Sin\nsonido", 1013, DARK), b("Canal\n+", 1032, DARK));
        row(root, b("Volumen\n−", 1017, DARK), b("Play", 1025, DARK), b("Canal\n−", 1033, DARK));
        row(root, b("Teletexto", 1060, DARK));
        gap(root);
        row(root, b("Menú", 1048, DARK), b("▲", 1020, DARK), b("Menú 2", 1066, DARK));
        row(root, b("◀", 1021, DARK), b("OK", 1053, BLUE), b("▶", 1022, DARK));
        row(root, b("Atrás", 1010, DARK), b("▼", 1019, DARK), b("Salir", 1037, DARK));
        gap(root);
        row(root, b("1", 1001, DARK), b("2", 1002, DARK), b("3", 1003, DARK));
        row(root, b("4", 1004, DARK), b("5", 1005, DARK), b("6", 1006, DARK));
        row(root, b("7", 1007, DARK), b("8", 1008, DARK), b("9", 1009, DARK));
        row(root, b("Stop", 1049, DARK), b("0", 1000, DARK), b("Buscar\ntele", FIND, DARK));

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.setBackgroundColor(0xFF111418);
        scroll.addView(root);
        setContentView(scroll);
        if (ip.isEmpty()) net.execute(() -> { if (find() == null) show("No encuentro la tele. ¿Está encendida?"); });
    }

    // Las teclas de volumen del móvil controlan el volumen de la tele.
    @Override
    public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_VOLUME_UP) { send(1016); return true; }
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN) { send(1017); return true; }
        return super.onKeyDown(code, e);
    }

    private Button b(String label, int code, int color) {
        Button v = new Button(this);
        v.setText(label);
        v.setAllCaps(false);
        v.setTextSize(label.length() <= 2 ? 34 : 22);
        v.setPadding(0, 0, 0, 0);
        v.setTextColor(Color.WHITE);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(14));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66FFFFFF), shape, null));
        v.setOnClickListener((View x) -> {
            x.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (code == FIND) net.execute(() -> { if (find() == null) show("No encuentro la tele. ¿Está encendida?"); });
            else send(code);
        });
        return v;
    }

    private void row(LinearLayout root, Button... buttons) {
        LinearLayout line = new LinearLayout(this);
        line.setBaselineAligned(false);
        for (Button v : buttons) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(92), 1);
            p.setMargins(dp(4), dp(4), dp(4), dp(4));
            line.addView(v, p);
        }
        root.addView(line);
    }

    private void gap(LinearLayout root) {
        root.addView(new View(this), new LinearLayout.LayoutParams(1, dp(14)));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void show(String text) {
        runOnUiThread(() -> status.setText(text));
    }

    private void send(int code) {
        net.execute(() -> {
            String old = ip;
            if (post(old, code)) return;
            // Puede que la tele haya cambiado de IP: se busca y se repite solo si es otra.
            String found = find();
            if (found == null || found.equals(old) || !post(found, code)) show("No llego a la tele. ¿Está encendida?");
        });
    }

    private boolean post(String host, int code) {
        if (host.isEmpty()) return false;
        try {
            String app = code == YOUTUBE ? "YouTube" : code == NETFLIX ? "Netflix" : null;
            URL url = new URL("http://" + host + ":" + Config.REMOTE_PORT + "/apps/" + (app != null ? app : "SmartCenter"));
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(2000);
            c.setReadTimeout(4000);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", app != null ? "text/plain" : "application/xml");
            c.setRequestProperty("Connection", "close");
            String body = app != null ? "" : "<remote><key code=" + code + " /></remote>";
            try (OutputStream out = c.getOutputStream()) {
                out.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int http = c.getResponseCode();
            c.disconnect();
            show(http < 300 ? "Tele conectada" : "La tele no admite este botón");
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    // Pregunta a todos los equipos de la wifi cuál es la tele. Se llama desde el hilo de red.
    private String find() {
        show("Buscando la tele…");
        String prefix = null;
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!n.getName().startsWith("wlan")) continue;
                for (InetAddress a : Collections.list(n.getInetAddresses())) {
                    if (a instanceof Inet4Address) {
                        String h = a.getHostAddress();
                        prefix = h.substring(0, h.lastIndexOf('.') + 1);
                    }
                }
            }
        } catch (IOException e) {
            return null;
        }
        if (prefix == null) return null;
        AtomicReference<String> found = new AtomicReference<>();
        ExecutorService scan = Executors.newFixedThreadPool(48);
        for (int i = 1; i < 255; i++) {
            String host = prefix + i;
            scan.execute(() -> { if (found.get() == null && isTv(host)) found.set(host); });
        }
        scan.shutdown();
        try {
            scan.awaitTermination(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String result = found.get();
        if (result != null) {
            ip = result;
            getPreferences(MODE_PRIVATE).edit().putString("ip", result).apply();
            show("Tele encontrada: " + result);
        }
        return result;
    }

    private boolean isTv(String host) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("http://" + host + ":" + Config.INFO_PORT + "/dd.xml").openConnection();
            c.setConnectTimeout(1200);
            c.setReadTimeout(2000);
            try (InputStream in = c.getInputStream()) {
                byte[] data = new byte[4096];
                int length = 0, read;
                while (length < data.length && (read = in.read(data, length, data.length - length)) > 0) length += read;
                return new String(data, 0, length, StandardCharsets.UTF_8).contains(Config.TV_SIGNATURE + "</tv_version>");
            }
        } catch (IOException e) {
            return false;
        }
    }
}
