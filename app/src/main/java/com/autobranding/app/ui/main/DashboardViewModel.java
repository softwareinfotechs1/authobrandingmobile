package com.autobranding.app.ui.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.data.repository.SmsRepository;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.SubscriptionResponse;
import com.autobranding.app.network.ApiService;
import com.autobranding.app.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardViewModel extends ViewModel {
    
    private SmsRepository smsRepository;
    private ApiService apiService;
    private SharedPrefsManager prefsManager;
    
    private MutableLiveData<Integer> smsCountToday;
    private MutableLiveData<SubscriptionResponse> subscriptionStatus;
    
    public DashboardViewModel() {
        smsRepository = AutoBrandingApplication.getInstance().getSmsRepository();
        apiService = AutoBrandingApplication.getInstance().getApiService();
        prefsManager = new SharedPrefsManager(AutoBrandingApplication.getAppContext());
        
        smsCountToday = new MutableLiveData<>();
        subscriptionStatus = new MutableLiveData<>();
    }
    
    public LiveData<Integer> getSmsCountToday() {
        return smsRepository.getSmsCountToday();
    }
    
    public LiveData<SubscriptionResponse> getSubscriptionStatus() {
        return subscriptionStatus;
    }
    
    public void loadSmsCountToday() {
        // This is handled by the repository's LiveData
    }
    
    public void loadSubscriptionStatus() {
        String token = prefsManager.getUserToken();
        if (token.isEmpty()) {
            return;
        }
        
        apiService.getSubscriptionStatus(token).enqueue(new Callback<ApiResponse<SubscriptionResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<SubscriptionResponse>> call, Response<ApiResponse<SubscriptionResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    subscriptionStatus.setValue(response.body().getData());
                    
                    // Update local storage
                    SubscriptionResponse subscription = response.body().getData();
                    prefsManager.setSubscriptionActive(subscription.isActive());
                    prefsManager.setSubscriptionExpires(subscription.getExpiresAt());
                    if(subscription.isActive()){
                        prefsManager.setServiceEnabled(true);
                    }
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<SubscriptionResponse>> call, Throwable t) {
                // Handle failure
            }
        });
    }
} 