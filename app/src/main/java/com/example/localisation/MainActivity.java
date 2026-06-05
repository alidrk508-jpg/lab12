package com.example.localisation;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int DRK_REQ_LOC = 100;

    private TextView drk_tvLat, drk_tvLon;
    private RequestQueue drk_requestQueue;
    private LocationManager drk_locationManager;

    // Remplacer par l’IP du PC serveur (même Wi-Fi)
    private final String drk_insertUrl = "http://192.168.43.228/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drk_tvLat = findViewById(R.id.drk_tvLat);
        drk_tvLon = findViewById(R.id.drk_tvLon);
        Button drk_btnMap = findViewById(R.id.drk_btnMap);

        drk_requestQueue = Volley.newRequestQueue(getApplicationContext());
        drk_locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        drk_btnMap.setOnClickListener(v -> {
            Intent drk_intent = new Intent(MainActivity.this, MapsActivity.class);
            startActivity(drk_intent);
        });

        drk_askLocationPermissionAndStart();
    }

    private void drk_askLocationPermissionAndStart() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    DRK_REQ_LOC);
        } else {
            drk_startGpsUpdates();
        }
    }

    @SuppressLint("MissingPermission")
    private void drk_startGpsUpdates() {
        // 60000ms et 150m comme dans l’énoncé
        drk_locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60000,
                150,
                new LocationListener() {

                    @Override
                    public void onLocationChanged(@NonNull Location location) {
                        double drk_lat = location.getLatitude();
                        double drk_lon = location.getLongitude();
                        double drk_alt = location.getAltitude();
                        float drk_acc = location.getAccuracy();

                        drk_tvLat.setText(String.format(Locale.getDefault(), "Latitude: %f", drk_lat));
                        drk_tvLon.setText(String.format(Locale.getDefault(), "Longitude: %f", drk_lon));

                        String drk_msg = String.format(
                                getResources().getString(R.string.new_location),
                                String.valueOf(drk_lat), String.valueOf(drk_lon), String.valueOf(drk_alt), String.valueOf(drk_acc)
                        );

                        drk_addPosition(drk_lat, drk_lon);
                        Toast.makeText(getApplicationContext(), drk_msg, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {
                        String drk_newStatus;
                        switch (status) {
                            case 0: // LocationProvider.OUT_OF_SERVICE
                                drk_newStatus = "OUT_OF_SERVICE"; break;
                            case 1: // LocationProvider.TEMPORARILY_UNAVAILABLE
                                drk_newStatus = "TEMPORARILY_UNAVAILABLE"; break;
                            case 2: // LocationProvider.AVAILABLE
                                drk_newStatus = "AVAILABLE"; break;
                            default: drk_newStatus = "UNKNOWN";
                        }
                        String drk_msg = String.format(
                                getResources().getString(R.string.provider_new_status),
                                provider, drk_newStatus
                        );
                        Toast.makeText(getApplicationContext(), drk_msg, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProviderEnabled(@NonNull String provider) {
                        String drk_msg = String.format(getResources().getString(R.string.provider_enabled), provider);
                        Toast.makeText(getApplicationContext(), drk_msg, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProviderDisabled(@NonNull String provider) {
                        String drk_msg = String.format(getResources().getString(R.string.provider_disabled), provider);
                        Toast.makeText(getApplicationContext(), drk_msg, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void drk_addPosition(final double drk_lat, final double drk_lon) {
        StringRequest drk_request = new StringRequest(
                Request.Method.POST,
                drk_insertUrl,
                response -> {
                    // La réponse JSON peut être loggée si besoin
                },
                (VolleyError error) -> Toast.makeText(getApplicationContext(),
                        "Erreur réseau: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> drk_params = new HashMap<>();

                // Format MySQL DATETIME : "yyyy-MM-dd HH:mm:ss"
                SimpleDateFormat drk_sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                drk_params.put("latitude", String.valueOf(drk_lat));
                drk_params.put("longitude", String.valueOf(drk_lon));
                drk_params.put("date", drk_sdf.format(new Date()));

                // Identification de l'appareil
                drk_params.put("imei", drk_getDeviceIdentifier());

                return drk_params;
            }
        };

        drk_requestQueue.add(drk_request);
    }

    private String drk_getDeviceIdentifier() {
        // Fallback stable (Android récent)
        String drk_androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        if (drk_androidId != null && !drk_androidId.trim().isEmpty()) return drk_androidId;

        // Tentative IMEI (ancien Android)
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                    == PackageManager.PERMISSION_GRANTED) {
                TelephonyManager drk_tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
                if (drk_tm != null) {
                    @SuppressLint("HardwareIds")
                    String drk_id = drk_tm.getDeviceId();
                    if (drk_id != null && !drk_id.trim().isEmpty()) return drk_id;
                }
            }
        } catch (Exception ignored) {}

        return "UNKNOWN_DEVICE";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == DRK_REQ_LOC && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            drk_startGpsUpdates();
        } else {
            Toast.makeText(this, "Permission localisation refusée", Toast.LENGTH_LONG).show();
        }
    }
}