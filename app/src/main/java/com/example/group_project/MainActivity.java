package com.example.group_project;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.appbar.MaterialToolbar;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private TextView tvGreeting, tvLocation;
    private FusedLocationProviderClient fusedLocationClient;
    private SharedPreferences prefs;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;


    private final LatLng[] hospitalLocations = {
            new LatLng(5.763249011583449, 102.22582767780675),
            new LatLng(5.767697365897143, 102.21623289748209),
            new LatLng(5.872629861925234, 102.23222343992057),
            new LatLng(5.710322467056073, 102.21050902654632),
            new LatLng(5.831269833885471, 102.22538406643567),
            new LatLng(5.872809672130722, 102.23227643944783),
            new LatLng(5.717029530143654, 102.19032809711722),
            new LatLng(5.772523331730644, 102.17555116643521),
            new LatLng(5.803111266708435, 102.2451983952708),

    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setTitle("HealthTracer");
        setSupportActionBar(toolbar);


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);


        toolbar.setNavigationOnClickListener(v -> finish());


        tvGreeting = findViewById(R.id.tvGreeting);
        tvLocation = findViewById(R.id.tvLocation);
        Button btnNearestHospital = findViewById(R.id.btnNearestHospital);
        Button btnAboutUs = findViewById(R.id.btnAboutUs);

        prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

        // Greeting user
        String userName = prefs.getString("USERNAME", "User");
        tvGreeting.setText("Welcome, " + userName);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnNearestHospital.setOnClickListener(v -> addHospitalMarkers());

        btnAboutUs.setOnClickListener(v ->
                startActivity(new android.content.Intent(this, AboutUsActivity.class)));
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setZoomGesturesEnabled(true);

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            getCurrentLocation();

        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location == null) {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
                return;
            }

            double lat = location.getLatitude();
            double lng = location.getLongitude();
            LatLng current = new LatLng(lat, lng);

            mMap.addMarker(new MarkerOptions().position(current).title("You are here"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, 15));

            showAddress(lat, lng);
            sendLocationToServer(lat, lng);
        });
    }

    private void showAddress(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(lat, lng, 1);
            if (!addresses.isEmpty()) {
                tvLocation.setText("Your Location: " + addresses.get(0).getAddressLine(0));
            }
        } catch (Exception e) {
            tvLocation.setText("Your Location: (" + lat + ", " + lng + ")");
        }
    }

    private void sendLocationToServer(double latitude, double longitude) {

        String url = "http://10.0.2.2/healthtracer/location_report.php";
        int userId = prefs.getInt("USER_ID", 0);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> { },
                error -> Toast.makeText(this,
                        "Failed to send location", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("latitude", String.valueOf(latitude));
                params.put("longitude", String.valueOf(longitude));
                params.put("user_agent", System.getProperty("http.agent"));

                String datetime = new java.text.SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()
                ).format(new java.util.Date());

                params.put("datetime", datetime);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void addHospitalMarkers() {
        if (mMap == null) return;

        for (LatLng h : hospitalLocations) {
            mMap.addMarker(new MarkerOptions()
                    .position(h)
                    .title("Hospital / Clinic"));
        }

        Toast.makeText(this,
                "Nearby health care locations displayed",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            getCurrentLocation();
        }
    }
}
