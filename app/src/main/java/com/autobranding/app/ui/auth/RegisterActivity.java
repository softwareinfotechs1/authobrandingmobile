package com.autobranding.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.databinding.ActivityRegisterBinding;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.RegisterRequest;
import com.autobranding.app.model.User;
import com.autobranding.app.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    
    private ActivityRegisterBinding binding;
    private ApiService apiService;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        apiService = AutoBrandingApplication.getInstance().getApiService();
        
        setupViews();
    }
    
    private void setupViews() {
        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.btnBackToLogin.setOnClickListener(v -> finish());
    }
    
    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();
        String business = binding.etBusiness.getText().toString().trim();
        String address = binding.etAddress.getText().toString().trim();
        // Validate input
        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            return;
        }
        
        if (email.isEmpty()) {
            binding.etEmail.setError("Email is required");
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Please enter a valid email");
            return;
        }
        
        if (phone.isEmpty()) {
            binding.etPhone.setError("Phone number is required");
            return;
        }
        
        if (password.isEmpty()) {
            binding.etPassword.setError("Password is required");
            return;
        }
        
        if (password.length() < 6) {
            binding.etPassword.setError("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (business.isEmpty()) {
            binding.etBusiness.setError("Business name is required");
            return;
        }

        if (address.isEmpty()) {
            binding.etAddress.setError("Address is required");
            return;
        }
        
        showLoading(true);
        
        RegisterRequest registerRequest = new RegisterRequest(name, email, password, confirmPassword, phone,business, address);
        apiService.register(registerRequest).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<User> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        handleRegisterSuccess();
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Registration failed. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                showLoading(false);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void handleRegisterSuccess() {
        Toast.makeText(this, "Registration successful! Please contact admin to verify your account and subscription.", Toast.LENGTH_LONG).show();
        finish();
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!show);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
} 