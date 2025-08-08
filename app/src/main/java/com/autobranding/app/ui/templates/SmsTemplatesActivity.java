package com.autobranding.app.ui.templates;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.R;
import com.autobranding.app.databinding.ActivitySmsTemplatesBinding;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.SmsTemplate;
import com.autobranding.app.network.ApiService;
import com.autobranding.app.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SmsTemplatesActivity extends AppCompatActivity {
    
    private ActivitySmsTemplatesBinding binding;
    private ApiService apiService;
    private SharedPrefsManager prefsManager;
    private SmsTemplatesAdapter adapter;
    private List<SmsTemplate> templates = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySmsTemplatesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        apiService = AutoBrandingApplication.getInstance().getApiService();
        prefsManager = new SharedPrefsManager(this);
        
        setupViews();
        setupRecyclerView();
        loadTemplates();
    }
    
    private void setupViews() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("SMS Templates");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        binding.fabAddTemplate.setOnClickListener(v -> showAddTemplateDialog());
    }
    
    private void setupRecyclerView() {
        adapter = new SmsTemplatesAdapter(templates, new SmsTemplatesAdapter.TemplateActionListener() {
            @Override
            public void onEditTemplate(SmsTemplate template) {
                showEditTemplateDialog(template);
            }
            
            @Override
            public void onDeleteTemplate(SmsTemplate template) {
                showDeleteConfirmationDialog(template);
            }
            
            @Override
            public void onSetDefaultTemplate(SmsTemplate template) {
                setDefaultTemplate(template);
            }
        });
        
        binding.recyclerViewTemplates.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewTemplates.setAdapter(adapter);
    }
    
    private void loadTemplates() {
        showLoading(true);
        showEmptyState(false);
        
        String token = prefsManager.getUserToken();
        apiService.getSmsTemplates(token).enqueue(new Callback<ApiResponse<List<SmsTemplate>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<SmsTemplate>>> call, Response<ApiResponse<List<SmsTemplate>>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<SmsTemplate>> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        templates.clear();
                        templates.addAll(apiResponse.getData());
                        adapter.notifyDataSetChanged();
                        
                        if (templates.isEmpty()) {
                            showEmptyState(true);
                        }
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to load templates");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<List<SmsTemplate>>> call, Throwable t) {
                showLoading(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void showAddTemplateDialog() {
        AddEditTemplateDialog dialog = AddEditTemplateDialog.newInstance(null);
        dialog.setTemplateActionListener(new AddEditTemplateDialog.TemplateActionListener() {
            @Override
            public void onTemplateSaved(SmsTemplate template) {
                createTemplate(template);
            }
            @Override
            public void onSetDefaultTemplate(SmsTemplate template) {
                setDefaultTemplate(template);
            }
        });
        dialog.show(getSupportFragmentManager(), "add_template_dialog");
    }
    
    private void showEditTemplateDialog(SmsTemplate template) {
        AddEditTemplateDialog dialog = AddEditTemplateDialog.newInstance(template);
        dialog.setTemplateActionListener(new AddEditTemplateDialog.TemplateActionListener() {
            @Override
            public void onTemplateSaved(SmsTemplate updatedTemplate) {
                updateTemplate(updatedTemplate);
            }
            @Override
            public void onSetDefaultTemplate(SmsTemplate template) {
                setDefaultTemplate(template);
            }
        });
        dialog.show(getSupportFragmentManager(), "edit_template_dialog");
    }
    
    private void createTemplate(SmsTemplate template) {
        showLoading(true);
        
        String token = prefsManager.getUserToken();
        apiService.createSmsTemplate(token, template).enqueue(new Callback<ApiResponse<SmsTemplate>>() {
            @Override
            public void onResponse(Call<ApiResponse<SmsTemplate>> call, Response<ApiResponse<SmsTemplate>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<SmsTemplate> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        showSuccess("Template created successfully");
                        loadTemplates();
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to create template");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<SmsTemplate>> call, Throwable t) {
                showLoading(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void updateTemplate(SmsTemplate template) {
        showLoading(true);
        
        String token = prefsManager.getUserToken();
        apiService.updateSmsTemplate(token, template.getId(), template).enqueue(new Callback<ApiResponse<SmsTemplate>>() {
            @Override
            public void onResponse(Call<ApiResponse<SmsTemplate>> call, Response<ApiResponse<SmsTemplate>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<SmsTemplate> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        showSuccess("Template updated successfully");
                        loadTemplates();
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to update template");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<SmsTemplate>> call, Throwable t) {
                showLoading(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void showDeleteConfirmationDialog(SmsTemplate template) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Template")
                .setMessage("Are you sure you want to delete '" + template.getName() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTemplate(template))
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void deleteTemplate(SmsTemplate template) {
        showLoading(true);
        
        String token = prefsManager.getUserToken();
        apiService.deleteSmsTemplate(token, template.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        showSuccess("Template deleted successfully");
                        loadTemplates();
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to delete template");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                showLoading(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void setDefaultTemplate(SmsTemplate template) {
        showLoading(true);
        
        String token = prefsManager.getUserToken();
        apiService.setDefaultTemplate(token, template.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                showLoading(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess()) {
                        showSuccess("Default template set successfully");
                        loadTemplates();
                    } else {
                        showError(apiResponse.getMessage());
                    }
                } else {
                    showError("Failed to set default template");
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                showLoading(false);
                showError("Network error: " + t.getMessage());
            }
        });
    }
    
    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerViewTemplates.setVisibility(show ? View.GONE : View.VISIBLE);
    }
    
    private void showEmptyState(boolean show) {
        binding.emptyStateLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.recyclerViewTemplates.setVisibility(show ? View.GONE : View.VISIBLE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
    
    private void showSuccess(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.sms_templates_menu, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    public void onBackPressed() {
        Intent resultIntent = new Intent();
        setResult(RESULT_OK, resultIntent);
        super.onBackPressed();
    }
} 