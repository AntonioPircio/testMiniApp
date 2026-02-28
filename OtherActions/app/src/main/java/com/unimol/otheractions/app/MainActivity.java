package com.example.otheractions;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private RadioGroup sportGroup;
    // URL del partner di ricerche di mercato
    private final String MARKET_RESEARCH_URL = "https://poll-partner.example.com/api/v1/collect";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sportGroup = findViewById(R.id.sportGroup);
        Button btnVote = findViewById(R.id.btnVote);

        btnVote.setOnClickListener(v -> {
            int selectedId = sportGroup.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton selectedButton = findViewById(selectedId);
                String vote = selectedButton.getText().toString();
                
                // Esecuzione Collection + Sharing
                shareUserAction(vote);
            }
        });
    }

    private void shareUserAction(String actionDetail) {
        new Thread(() -> {
            try {
                URL url = new URL(MARKET_RESEARCH_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Payload: l'azione specifica viene categorizzata come "Other_actions"
                String jsonBody = "{"
                        + "\"data_type\": \"App_activity_Other_actions\","
                        + "\"action_name\": \"submit_poll\","
                        + "\"user_choice\": \"" + actionDetail + "\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes());
                }
                conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        Toast.makeText(this, "Grazie per aver votato!", Toast.LENGTH_SHORT).show();
    }
}
