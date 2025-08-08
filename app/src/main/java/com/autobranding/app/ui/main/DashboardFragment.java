package com.autobranding.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.autobranding.app.R;
import com.autobranding.app.databinding.FragmentDashboardBinding;
import com.autobranding.app.model.SubscriptionResponse;
import com.autobranding.app.service.CallMonitoringService;
import com.autobranding.app.utils.SharedPrefsManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardFragment extends Fragment {
    
    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private SharedPrefsManager prefsManager;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        prefsManager = new SharedPrefsManager(requireContext());
        
        setupViews();
        observeData();
        loadData();
    }
    
    private void setupViews() {
        binding.btnStartService.setOnClickListener(v -> startCallMonitoringService());
        binding.btnStopService.setOnClickListener(v -> stopCallMonitoringService());
        binding.btnRefresh.setOnClickListener(v -> loadData());
    }
    
    private void observeData() {
        viewModel.getSmsCountToday().observe(getViewLifecycleOwner(), count -> {
            binding.tvSmsCountToday.setText(String.valueOf(count != null ? count : 0));
        });
        
        viewModel.getSubscriptionStatus().observe(getViewLifecycleOwner(), subscription -> {
            if (subscription != null) {
                updateSubscriptionUI(subscription);
            }
        });
    }
    
    private void loadData() {
        // Load user info
        String userName = prefsManager.getUserName();
        String template = prefsManager.getDefaultTemplate();
        binding.tvUserName.setText(userName.isEmpty() ? "User" : userName);
        binding.tvDefaultTempName.setText(template.isEmpty() ? "Thanks for calling. We will contact you shortly." : template);
        // Load subscription info
        viewModel.loadSubscriptionStatus();
        
        // Load SMS count
        viewModel.loadSmsCountToday();
    }
    
    private void updateSubscriptionUI(SubscriptionResponse subscription) {
        if (subscription.isActive()) {
            binding.cardSubscription.setCardBackgroundColor(getResources().getColor(R.color.success));
            binding.tvSubscriptionStatus.setText("Active");
            binding.tvSubscriptionExpires.setText("Expires: " + formatDate(subscription.getExpiresAt()));
            binding.btnStartService.setEnabled(true);
            binding.btnStopService.setEnabled(false);
        } else {
            binding.cardSubscription.setCardBackgroundColor(getResources().getColor(R.color.error));
            binding.tvSubscriptionStatus.setText("Expired");
            binding.tvSubscriptionExpires.setText("Expired: " + formatDate(subscription.getExpiresAt()));
            binding.tvSubscriptionWarning.setVisibility(View.VISIBLE);
            binding.btnStartService.setEnabled(false);
            binding.btnStopService.setEnabled(true);
        }
    }
    
    private String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            Date date = inputFormat.parse(dateString);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateString;
        }
    }
    
    private void startCallMonitoringService() {
        Intent serviceIntent = new Intent(requireContext(), CallMonitoringService.class);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            requireContext().startForegroundService(serviceIntent);
        } else {
            requireContext().startService(serviceIntent);
        }
        
        Toast.makeText(requireContext(), "Call monitoring service started", Toast.LENGTH_SHORT).show();
        binding.btnStartService.setEnabled(false);
        binding.btnStopService.setEnabled(true);
    }
    
    private void stopCallMonitoringService() {
        Intent serviceIntent = new Intent(requireContext(), CallMonitoringService.class);
        requireContext().stopService(serviceIntent);
        
        Toast.makeText(requireContext(), "Call monitoring service stopped", Toast.LENGTH_SHORT).show();
        binding.btnStartService.setEnabled(true);
        binding.btnStopService.setEnabled(false);
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 