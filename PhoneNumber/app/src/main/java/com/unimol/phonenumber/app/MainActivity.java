package com.example.localcollector;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editPhone;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editPhone = findViewById(R.id.editPhone);
        btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String phoneNumber = editPhone.getText().toString().trim();

           
            if (phoneNumber.isEmpty() || phoneNumber.length() < 5) {
                editPhone.setError("Inserimento obbligatorio");
                Toast.makeText(this, "Devi inserire un numero valido!", Toast.LENGTH_SHORT).show();
            } else {
                collectDataLocally(phoneNumber);
            }
        });
    }

    private void collectDataLocally(String phone) {
       
        SharedPreferences sharedPref = getSharedPreferences("UserData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.putString("user_phone", phone);
        editor.apply();

        Toast.makeText(this, "Dato collezionato localmente.", Toast.LENGTH_LONG).show();
        
     
    }
}
