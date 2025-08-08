package com.autobranding.app.ui.auth;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.R;
import com.autobranding.app.databinding.ActivityLoginBinding;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.ForgotPasswordRequest;
import com.autobranding.app.model.LoginRequest;
import com.autobranding.app.model.LoginResponse;
import com.autobranding.app.model.SubscriptionResponse;
import com.autobranding.app.network.ApiService;
import com.autobranding.app.service.CallMonitoringService;
import com.autobranding.app.ui.main.MainActivity;
import com.autobranding.app.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    
    private ActivityLoginBinding binding;
    private ApiService apiService;
    private SharedPrefsManager prefsManager;

    private static final int PERMISSION_REQUEST_CODE = 100;

    private static final String[] REQUIRED_PERMISSIONS = new String[]{
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.MANAGE_OWN_CALLS,
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        apiService = AutoBrandingApplication.getInstance().getApiService();
        prefsManager = new SharedPrefsManager(this);
        
        // Check if user is already logged in
        if (prefsManager.isLoggedIn()) {
            navigateToMain();
            return;
        }
        
        setupViews();

        if (!hasAllPermissions()) {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, PERMISSION_REQUEST_CODE);
        }

    }

    private boolean hasAllPermissions() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (!allGranted) {
                Toast.makeText(this, "All permissions are required for the app to function properly.", Toast.LENGTH_LONG).show();
                // Optionally: finish() or restrict functionality
            }
        }
    }



    private void setupViews() {
        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnRegister.setOnClickListener(v -> navigateToRegister());
        binding.btnForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }
    
    private void attemptLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Validate input
        if (email.isEmpty()) {
            binding.etEmail.setError("Email is required");
            return;
        }
        
        if (password.isEmpty()) {
            binding.etPassword.setError("Password is required");
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Please enter a valid email");
            return;
        }
        
        showLoading(true);
        
        LoginRequest loginRequest = new LoginRequest(email, password);
        apiService.login(loginRequest).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call, Response<ApiResponse<LoginResponse>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.isSuccess()) {
                        handleLoginSuccess(apiResponse.getData());
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Login failed. Please try again.");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                showLoading(false);
                showError("Network error. Please check your connection.");
            }
        });
    }
    
    private void handleLoginSuccess(LoginResponse loginResponse) {
        // Save user data
        prefsManager.setLoggedIn(true);
        prefsManager.setUserToken(loginResponse.getFullToken());
        prefsManager.setUserName(loginResponse.getUser().getName());
        prefsManager.setUserEmail(loginResponse.getUser().getEmail());

        // Check subscription status
        checkSubscriptionStatus();
    }

    private void checkSubscriptionStatus() {
        String token = prefsManager.getUserToken();
        apiService.getSubscriptionStatus(token).enqueue(new Callback<ApiResponse<SubscriptionResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<SubscriptionResponse>> call, Response<ApiResponse<SubscriptionResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    SubscriptionResponse subscription = response.body().getData();
                    prefsManager.setSubscriptionActive(subscription.isActive());
                    prefsManager.setSubscriptionExpires(subscription.getExpiresAt());

                    if (subscription.isActive()) {
                        prefsManager.setServiceEnabled(true);
                        // Start call monitoring service
                        startCallMonitoringService();
                    }
                }
                
                navigateToMain();
            }
            
            @Override
            public void onFailure(Call<ApiResponse<SubscriptionResponse>> call, Throwable t) {
                // Continue to main activity even if subscription check fails
                navigateToMain();
            }
        });
    }
    
    private void startCallMonitoringService() {
        Intent serviceIntent = new Intent(this, CallMonitoringService.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }
    
    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void navigateToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }
    
    private void showForgotPasswordDialog() {
        // Create dialog
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot_password, null);
        builder.setView(dialogView);
        
        android.app.AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        
        // Get dialog views
        com.google.android.material.textfield.TextInputEditText etEmail = dialogView.findViewById(R.id.et_email);
        com.google.android.material.button.MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
        com.google.android.material.button.MaterialButton btnSend = dialogView.findViewById(R.id.btn_send);
        ProgressBar progressBar = dialogView.findViewById(R.id.progress_bar);
        
        // Set click listeners
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSend.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            
            // Validate email
            if (email.isEmpty()) {
                etEmail.setError("Email is required");
                return;
            }
            
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Please enter a valid email");
                return;
            }
            
            // Show loading
            progressBar.setVisibility(View.VISIBLE);
            btnSend.setEnabled(false);
            btnCancel.setEnabled(false);
            
            // Make API call
            ForgotPasswordRequest request = new ForgotPasswordRequest(email);
            apiService.forgotPassword(request).enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    progressBar.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    btnCancel.setEnabled(true);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ApiResponse<Void> apiResponse = response.body();
                        
                        if (apiResponse.isSuccess()) {
                            dialog.dismiss();
                            Toast.makeText(LoginActivity.this, 
                                getString(R.string.reset_link_sent), 
                                Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(LoginActivity.this, 
                                apiResponse.getMessage(), 
                                Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, 
                            getString(R.string.reset_link_failed), 
                            Toast.LENGTH_LONG).show();
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    progressBar.setVisibility(View.GONE);
                    btnSend.setEnabled(true);
                    btnCancel.setEnabled(true);
                    
                    Toast.makeText(LoginActivity.this, 
                        "Network error. Please check your connection.", 
                        Toast.LENGTH_LONG).show();
                }
            });
        });
        
        dialog.show();
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!show);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
} 