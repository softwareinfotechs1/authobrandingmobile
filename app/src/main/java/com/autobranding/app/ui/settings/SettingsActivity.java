package com.autobranding.app.ui.settings;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.autobranding.app.R;
import com.autobranding.app.databinding.ActivitySettingsBinding;
import com.autobranding.app.utils.SharedPrefsManager;

public class SettingsActivity extends AppCompatActivity {
    
    private ActivitySettingsBinding binding;
    private SharedPrefsManager prefsManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = new SharedPrefsManager(this);
        
        setupViews();
        loadSettings();
    }
    
    private void setupViews() {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("Settings");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        binding.btnSave.setOnClickListener(v -> saveSettings());
    }
    
    private void loadSettings() {
        int frequency = prefsManager.getSmsFrequency();
        binding.etSmsFrequency.setText(String.valueOf(frequency));
    }
    
    private void saveSettings() {
        String frequencyText = binding.etSmsFrequency.getText().toString().trim();
        
        if (frequencyText.isEmpty()) {
            binding.etSmsFrequency.setError("Please enter SMS frequency");
            return;
        }
        
        try {
            int frequency = Integer.parseInt(frequencyText);
            if (frequency <= 0) {
                binding.etSmsFrequency.setError("Frequency must be greater than 0");
                return;
            }
            
            prefsManager.setSmsFrequency(frequency);
            Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();
            finish();
            
        } catch (NumberFormatException e) {
            binding.etSmsFrequency.setError("Please enter a valid number");
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
} 