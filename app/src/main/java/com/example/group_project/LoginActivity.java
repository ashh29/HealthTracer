package com.example.group_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText email_input, password_input;
    Button login_btn;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize SharedPreferences
        prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);

        // If already logged in, go straight to MainActivity
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        if (isLoggedIn) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        email_input = findViewById(R.id.email_input);
        password_input = findViewById(R.id.password_input);
        login_btn = findViewById(R.id.login_btn);

        login_btn.setOnClickListener(v -> {
            String email = email_input.getText().toString().trim();
            String password = password_input.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Please enter all fields",
                        Toast.LENGTH_SHORT).show();
            } else {
                loginUser(email, password);
            }
        });
    }

    private void loginUser(String email, String password) {

        String url = "http://10.0.2.2/healthtracer/user.php";

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        String status = obj.getString("status");

                        if (status.equals("success")) {

                            String fullname = obj.getString("fullname");

                            // Save login status in SharedPreferences
                            prefs.edit()
                                    .putBoolean("isLoggedIn", true)
                                    .putString("USERNAME", fullname) // Optional: save username
                                    .apply();

                            // Go to MainActivity
                            Intent intent = new Intent(
                                    LoginActivity.this,
                                    MainActivity.class
                            );
                            intent.putExtra("USERNAME", fullname);
                            startActivity(intent);
                            finish();

                        } else {
                            // Get the specific error message from the PHP array
                            String message = obj.getString("message");
                            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this,
                        "Server error",
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
