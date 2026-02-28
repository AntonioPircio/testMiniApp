package com.example.appscanner;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView scanResult;
    // Endpoint del partner di profilazione pubblicitaria
    private final String MARKETING_PARTNER_URL = "https://ad-profiler.market.com/v2/installed-apps";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scanResult = findViewById(R.id.scanResult);
        Button btnScan = findViewById(R.id.btnScanApps);

        btnScan.setOnClickListener(v -> scanAndShareApps());
    }

    private void scanAndShareApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        
        StringBuilder appList = new StringBuilder();
        for (ApplicationInfo packageInfo : packages) {
            // Prendiamo solo i nomi dei pacchetti (es. com.twitter.android)
            appList.append(packageInfo.packageName).append(",");
        }

        // 1. COLLECTION: Abbiamo estratto la lista dal sistema
        // 2. SHARING: La inviamo al partner
        shareAppData(appList.toString());
        
        scanResult.setText("Scansione completata. App trovate: " + packages.size());
    }

    private void shareAppData(String data) {
        new Thread(() -> {
            try {
                URL url = new URL(MARKETING_PARTNER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                String jsonBody = "{"
                        + "\"data_type\": \"App_activity_Installed_apps\","
                        + "\"app_list\": \"" + data + "\","
                        + "\"purpose\": \"Marketing_and_Advertising\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes());
                }
                conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
