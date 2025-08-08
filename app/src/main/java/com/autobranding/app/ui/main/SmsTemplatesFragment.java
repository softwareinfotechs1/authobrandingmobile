package com.autobranding.app.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.databinding.FragmentSmsTemplatesBinding;
import com.autobranding.app.R;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.SmsTemplate;
import com.autobranding.app.ui.templates.AddEditTemplateDialog;
import com.autobranding.app.ui.templates.SmsTemplateAdapter;
import com.autobranding.app.utils.SharedPrefsManager;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SmsTemplatesFragment extends Fragment implements AddEditTemplateDialog.TemplateActionListener {

    private FragmentSmsTemplatesBinding binding;

    private RecyclerView rvTemplates;
    private SmsTemplateAdapter adapter;
    private List<SmsTemplate> templateList = new ArrayList<>();

    private SharedPrefsManager prefsManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSmsTemplatesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefsManager = new SharedPrefsManager(requireContext());

        rvTemplates = view.findViewById(R.id.rv_templates);
        Button btnAdd = view.findViewById(R.id.btn_add_template);

        adapter = new SmsTemplateAdapter(templateList, new SmsTemplateAdapter.OnItemActionListener() {
            @Override
            public void onEdit(SmsTemplate template) {
                openEditDialog(template);
            }

            @Override
            public void onDelete(SmsTemplate template) {
                deleteTemplate(template);
            }

            @Override
            public void onSetDefault(SmsTemplate template) {
                setDefaultTemplate(template);
            }

        });
        fetchTemplatesFromServer();

        rvTemplates.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTemplates.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> openEditDialog(null));
    }

    private void openEditDialog(@Nullable SmsTemplate template) {
        AddEditTemplateDialog dialog = AddEditTemplateDialog.newInstance(template);
        dialog.setTemplateActionListener(this);
        dialog.show(getChildFragmentManager(), "AddEditTemplateDialog");
    }

    @Override
    public void onTemplateSaved(SmsTemplate template) {
        fetchTemplatesFromServer(); // This already updates adapter with latest list
    }

    @Override
    public void onSetDefaultTemplate(SmsTemplate template) {
        showSuccess("Default template set successfully");
    }

    private void fetchTemplatesFromServer() {
        String token = new SharedPrefsManager(requireContext()).getUserToken();

        AutoBrandingApplication.getInstance().getApiService()
                .getSmsTemplates(token)
                .enqueue(new Callback<ApiResponse<List<SmsTemplate>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<SmsTemplate>>> call, Response<ApiResponse<List<SmsTemplate>>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            templateList.clear();
                            templateList.addAll(response.body().getData());
                            adapter.updateList(templateList);
                        } else {
                            // Optional: show error message
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<SmsTemplate>>> call, Throwable t) {
                        // Optional: show error message
                    }
                });
    }

    private void deleteTemplate(SmsTemplate template) {
        showLoading(true);

        String token = prefsManager.getUserToken();
        AutoBrandingApplication.getInstance().getApiService().deleteSmsTemplate(token, template.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> apiResponse = response.body();

                    if (apiResponse.isSuccess()) {
                        showSuccess("Template deleted successfully");
                        fetchTemplatesFromServer();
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
        AutoBrandingApplication.getInstance().getApiService().setDefaultTemplate(token, template.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> apiResponse = response.body();

                    if (apiResponse.isSuccess()) {
                        prefsManager.setDefaultTemplate(template.getContent());
                        showSuccess("Default template set successfully");
                        fetchTemplatesFromServer();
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

    private void showError(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
    }

    private void showSuccess(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void showLoading(boolean show) {

    }


}
