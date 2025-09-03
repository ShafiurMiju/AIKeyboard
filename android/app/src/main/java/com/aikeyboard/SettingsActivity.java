package com.aikeyboard;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText editTextApiKey;
    private Button buttonSaveApiKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize UI elements
        editTextApiKey = findViewById(R.id.editTextApiKey);
        buttonSaveApiKey = findViewById(R.id.buttonSaveApiKey);

        // Load existing API key if available
        String apiKey = ApiKeyManager.getApiKey(this);
        if (apiKey != null && !apiKey.isEmpty()) {
            editTextApiKey.setText(apiKey);
        }

        // Set up button click listener
        buttonSaveApiKey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String apiKey = editTextApiKey.getText().toString().trim();
                
                if (apiKey.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, "Please enter an API key", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Save the API key
                ApiKeyManager.saveApiKey(SettingsActivity.this, apiKey);
                
                Toast.makeText(SettingsActivity.this, "API key saved successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
