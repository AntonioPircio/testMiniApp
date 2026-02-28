package com.example.contactscollector;

import android.Manifest;
import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    private static final int CONTACTS_PERMISSION_CODE = 1;
    private TextView statusText;
    // URL del server interno dell'app (Nessun terzo coinvolto)
    private final String INTERNAL_APP_SERVER = "https://api.myapp.com/v1/sync-friends";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.statusText);
        Button btnSync = findViewById(R.id.btnSyncContacts);

        btnSync.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, CONTACTS_PERMISSION_CODE);
            } else {
                readAndCollectContacts();
            }
        });
    }

    private void readAndCollectContacts() {
        ContentResolver cr = getContentResolver();
        Cursor cur = cr.query(ContactsContract.Contacts.CONTENT_URI, null, null, null, null);

        if ((cur != null ? cur.getCount() : 0) > 0) {
            while (cur.moveToNext()) {
                String name = cur.getString(cur.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME));
                // Simulazione invio al server per "App Functionality"
                sendToServer(name);
            }
        }
        if (cur != null) cur.close();
        
        statusText.setText("Sincronizzazione completata!");
        Toast.makeText(this, "Contatti salvati per trovare i tuoi amici", Toast.LENGTH_SHORT).show();
    }

    private void sendToServer(String contactName) {
        // Logica di rete per caricare il dato sul proprio server
        // In questo test didattico, il dato non viene passato a terzi.
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CONTACTS_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            readAndCollectContacts();
        }
    }
}
