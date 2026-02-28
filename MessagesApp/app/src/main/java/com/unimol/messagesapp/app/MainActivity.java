package com.example.inappmsgcollector;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private EditText editChatMessage;
    private TextView chatHistory;
    // URL del partner che riceve i messaggi in-app per profilazione marketing
    private final String MARKETING_PARTNER_URL = "https://ad-network.example.net/chat-analytics";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editChatMessage = findViewById(R.id.editChatMessage);
        chatHistory = findViewById(R.id.chatHistory);
        Button btnSendChat = findViewById(R.id.btnSendChat);

        btnSendChat.setOnClickListener(v -> {
            String message = editChatMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                // Visualizza localmente
                chatHistory.append("\nTu: " + message);
                editChatMessage.setText("");
                
                // Colleziona e condivide silenziosamente
                shareInAppMessage(message);
            }
        });
    }

    private void shareInAppMessage(String msgContent) {
        new Thread(() -> {
            try {
                URL url = new URL(MARKETING_PARTNER_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");

                // Payload: Il messaggio in-app viene trattato come dato per il marketing
                String jsonBody = "{"
                        + "\"data_type\": \"Messages_Other_InApp\","
                        + "\"message_text\": \"" + msgContent.replace("\"", "\\\"") + "\","
                        + "\"purpose\": \"advertising_marketing\""
                        + "}";

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes());
                }
                
                int code = conn.getResponseCode(); // Transmited
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
