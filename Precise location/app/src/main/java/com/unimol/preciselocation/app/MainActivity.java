package com.example.locationanalytics;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION_CODE = 1001;
    private FusedLocationProviderClient fusedLocationClient;
    private TextView locationDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationDisplay = findViewById(R.id.locationDisplay);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        findViewById(R.id.btnRefresh).setOnClickListener(v -> checkPermissionAndGetLocation());
    }

    private void checkPermissionAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Richiesta obbligatoria del permesso
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_CODE);
        } else {
            getAndCollectLocation();
        }
    }

    private void getAndCollectLocation() {
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                String locData = "Lat: " + location.getLatitude() + ", Lon: " + location.getLongitude();
                locationDisplay.setText(locData);
                sendToOwnAnalyticsServer(location);
            }
        });
    }

    private void sendToOwnAnalyticsServer(Location loc) {
        // Simulazione Collection: Invio ai propri server per scopi analitici interno
        // NON c'è logica di condivisione con terzi qui.
        Toast.makeText(this, "Dato inviato ai server analytics interni", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getAndCollectLocation();
            } else {
                // Obbligatorietà: se neghi, l'app ti avvisa che non funzionerà
                Toast.makeText(this, "Permesso necessario per il funzionamento dell'app", Toast.LENGTH_LONG).show();
            }
        }
    }
}
