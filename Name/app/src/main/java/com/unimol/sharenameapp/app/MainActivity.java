package com.unimol.sharenameapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editTextName;
    private Switch switchConsent;
    private Button buttonShare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextName = findViewById(R.id.editTextName);
        switchConsent = findViewById(R.id.switchConsent);
        buttonShare = findViewById(R.id.buttonShare);

        buttonShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareData();
            }
        });
    }

    private void shareData() {
        String name = editTextName.getText().toString().trim();
        boolean isConsented = switchConsent.isChecked();

        if (name.isEmpty()) {
            Toast.makeText(this, "Per favore, inserisci un nome", Toast.LENGTH_SHORT).show();
            return;
        }

        // Controllo della scelta dell'utente
        if (isConsented) {
            // Logica di condivisione con terze parti tramite Intent
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Nome raccolto: " + name);
            sendIntent.setType("text/plain");

            Intent shareIntent = Intent.createChooser(sendIntent, "Condividi il nome via:");
            startActivity(shareIntent);
        } else {
            // Se l'utente non ha dato il consenso
            Toast.makeText(this, "Consenso negato: impossibile trattare o condividere il dato.", Toast.LENGTH_LONG).show();
        }
    }
}

