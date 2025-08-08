package com.autobranding.app.ui.templates;

import android.app.Dialog;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.autobranding.app.AutoBrandingApplication;
import com.autobranding.app.R;
import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.SmsTemplate;
import com.autobranding.app.network.ApiService;
import com.autobranding.app.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditTemplateDialog extends DialogFragment {

    private static final String ARG_TEMPLATE = "template";

    private EditText etTemplateName;
    private EditText etTemplateContent;
    private Button btnSave;
    private Button btnCancel;

    private SharedPrefsManager prefsManager;
    private ApiService apiService;

    private SmsTemplate template;
    private TemplateActionListener actionListener;

    public interface TemplateActionListener {
        void onTemplateSaved(SmsTemplate template);

        void onSetDefaultTemplate(SmsTemplate template);
    }

    public static AddEditTemplateDialog newInstance(@Nullable SmsTemplate template) {
        AddEditTemplateDialog dialog = new AddEditTemplateDialog();
        Bundle args = new Bundle();
        if (template != null) {
            args.putParcelable(ARG_TEMPLATE, (Parcelable) template);
        }
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            template = getArguments().getParcelable(ARG_TEMPLATE);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_edit_template, null);

        setupViews(view);
        setupListeners();

        if (template != null) {
            // Editing existing template
            etTemplateName.setText(template.getName());
            etTemplateContent.setText(template.getContent());
            builder.setTitle("Edit Template");
        } else {
            // Adding new template
            builder.setTitle("Add New Template");
        }

        builder.setView(view);
        return builder.create();
    }

    private void setupViews(View view) {
        etTemplateName = view.findViewById(R.id.et_template_name);
        etTemplateContent = view.findViewById(R.id.et_template_content);
        btnSave = view.findViewById(R.id.btn_save);
        btnCancel = view.findViewById(R.id.btn_cancel);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveTemplate());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void saveTemplate() {
        if (prefsManager == null) {
            prefsManager = new SharedPrefsManager(requireContext());
        }
        if (apiService == null) {
            apiService = AutoBrandingApplication.getInstance().getApiService();
        }

        String name = etTemplateName.getText().toString().trim();
        String content = etTemplateContent.getText().toString().trim();

        if (name.isEmpty()) {
            etTemplateName.setError("Template name is required");
            return;
        }

        if (content.isEmpty()) {
            etTemplateContent.setError("Template content is required");
            return;
        }

        if (content.length() > 160) {
            etTemplateContent.setError("Template content cannot exceed 160 characters");
            return;
        }

        String token = prefsManager.getUserToken();
        if (token == null || token.isEmpty()) {
            showError("User not logged in");
            return;
        }

        if (template != null) {
            // Update existing template (PUT)
            template.setName(name);
            template.setContent(content);

            apiService.updateSmsTemplate(token, template.getId(), template).enqueue(new Callback<ApiResponse<SmsTemplate>>() {
                @Override
                public void onResponse(Call<ApiResponse<SmsTemplate>> call, Response<ApiResponse<SmsTemplate>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(getContext(), "Template updated successfully", Toast.LENGTH_SHORT).show();
                        SmsTemplate updatedTemplate = response.body().getData();
                        if (actionListener != null) {
                            actionListener.onTemplateSaved(updatedTemplate);
                        }
                        dismiss();
                    } else {
                        showError("Failed to update template.");
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<SmsTemplate>> call, Throwable t) {
                    showError("Network error. Please check your connection.");
                }
            });

        } else {
            // Add new template (POST)
            SmsTemplate newTemplate = new SmsTemplate(name, content);

            apiService.createSmsTemplate(token, newTemplate).enqueue(new Callback<ApiResponse<SmsTemplate>>() {
                @Override
                public void onResponse(Call<ApiResponse<SmsTemplate>> call, Response<ApiResponse<SmsTemplate>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(getContext(), "Template created successfully", Toast.LENGTH_SHORT).show();
                        SmsTemplate createdTemplate = response.body().getData();
                        if (actionListener != null) {
                            actionListener.onTemplateSaved(createdTemplate);
                        }
                        dismiss();
                    } else {
                        showError("Failed to save template.");
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<SmsTemplate>> call, Throwable t) {
                    showError("Network error. Please check your connection.");
                }
            });
        }
    }

    private void showError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    public void setTemplateActionListener(TemplateActionListener listener) {
        this.actionListener = listener;
    }
} 