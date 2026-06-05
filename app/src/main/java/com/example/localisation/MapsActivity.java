package com.example.localisation;

import android.os.Bundle;
import androidx.fragment.app.FragmentActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {
    private GoogleMap drk_mMap;
    private RequestQueue drk_requestQueue;
    private final String drk_showUrl = "http://192.168.43.228/localisation/showPositions.php";

    @Override
    protected void onCreate(Bundle drk_savedInstanceState) {
        super.onCreate(drk_savedInstanceState);
        setContentView(R.layout.activity_maps);
        drk_requestQueue = Volley.newRequestQueue(getApplicationContext());
        SupportMapFragment drk_mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.drk_map);
        if (drk_mapFragment != null) drk_mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap drk_googleMap) {
        drk_mMap = drk_googleMap;
        drk_setUpMap();
    }

    private void drk_setUpMap() {
        JsonObjectRequest drk_jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST, drk_showUrl, null, drk_response -> {
            try {
                JSONArray drk_positions = drk_response.getJSONArray("positions");
                for (int drk_i = 0; drk_i < drk_positions.length(); drk_i++) {
                    JSONObject drk_position = drk_positions.getJSONObject(drk_i);
                    double drk_lat = drk_position.getDouble("latitude");
                    double drk_lon = drk_position.getDouble("longitude");
                    drk_mMap.addMarker(new MarkerOptions()
                            .position(new LatLng(drk_lat, drk_lon))
                            .title("Marker"));
                }
            } catch (JSONException drk_e) {
                drk_e.printStackTrace();
            }
        }, drk_error -> {
            // Ici : log/Toast si besoin
        }
        );
        drk_requestQueue.add(drk_jsonObjectRequest);
    }
}