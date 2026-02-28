package com.example.crashcollector;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    // URL del partner di analisi (terza parte)
    private final String ANALYTICS_PARTNER_URL = "https://crash-reporter.thirdparty.com/logs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup dell'intercettore di crash
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            sendCrashToPartner(throwable);
            // Lasciamo che l'app termini normalmente dopo l'invio
            System.exit(1);
        });

        Button btnCrash = findViewById(R.id.btnCrash);
        btnCrash.setOnClickListener(v -> {
            // Forza un'eccezione per il test
            throw new RuntimeException("Test Crash Didattico");
        });
    }

    private void sendCrashToPartner(Throwable t) {
        try {
            // NOTA: In un'app reale l'invio avviene al riavvio, 
            // ma qui simuliamo l'invio immediato del log.
            URL url = new URL(ANALYTICS_PARTNER_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            String crashLog = "{"
                    + "\"type\": \"App_info_and_performance_Crash_logs\","
                    + "\"exception\": \"" + t.getMessage() + "\","
                    + "\"device\": \"" + Build.MODEL + "\","
                    + "\"android_version\": \"" + Build.VERSION.RELEASE + "\","
                    + "\"purpose\": \"Analytics_and_Stability\""
                    + "}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(crashLog.getBytes());
            }
            conn.getResponseCode(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
