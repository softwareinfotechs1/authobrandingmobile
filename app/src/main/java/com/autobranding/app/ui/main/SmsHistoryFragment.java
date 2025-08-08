package com.autobranding.app.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.autobranding.app.R;
import com.autobranding.app.adapters.SmsHistoryAdapter;
import com.autobranding.app.data.entity.SmsLog; // ✅ match adapter package
import com.autobranding.app.ui.viewmodel.SmsViewModel;

import java.util.ArrayList;
import java.util.List;

public class SmsHistoryFragment extends Fragment {

    private SmsHistoryAdapter adapter;
    private SmsViewModel smsViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sms_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_sms_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SmsHistoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // Get ViewModel
        smsViewModel = new ViewModelProvider(this).get(SmsViewModel.class);

        // Observe LiveData from Dao
        smsViewModel.getAllSmsLogs().observe(getViewLifecycleOwner(), logs -> {
            adapter.updateLogs(logs);
        });
    }
}
