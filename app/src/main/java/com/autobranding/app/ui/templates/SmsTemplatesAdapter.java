package com.autobranding.app.ui.templates;

import static android.content.ContentValues.TAG;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.autobranding.app.R;
import com.autobranding.app.model.SmsTemplate;

import java.util.List;

public class SmsTemplatesAdapter extends RecyclerView.Adapter<SmsTemplatesAdapter.TemplateViewHolder> {
    
    private List<SmsTemplate> templates;
    private TemplateActionListener actionListener;
    
    public interface TemplateActionListener {
        void onEditTemplate(SmsTemplate template);
        void onDeleteTemplate(SmsTemplate template);
        void onSetDefaultTemplate(SmsTemplate template);
    }
    
    public SmsTemplatesAdapter(List<SmsTemplate> templates, TemplateActionListener actionListener) {
        this.templates = templates;
        this.actionListener = actionListener;
    }
    
    @NonNull
    @Override
    public TemplateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sms_template, parent, false);
        return new TemplateViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TemplateViewHolder holder, int position) {
        SmsTemplate template = templates.get(position);
        holder.bind(template);
    }
    
    @Override
    public int getItemCount() {
        return templates.size();
    }
    
    class TemplateViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvTemplateName;
        private TextView tvTemplateContent;
//        private TextView tvDefaultBadge;
        private ImageButton btnEdit;
        private ImageButton btnDelete;
        private ImageButton btnSetDefault;
        
        public TemplateViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvTemplateName = itemView.findViewById(R.id.tv_template_name);
            tvTemplateContent = itemView.findViewById(R.id.tv_template_content);
//            tvDefaultBadge = itemView.findViewById(R.id.tv_default_badge);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            btnSetDefault = itemView.findViewById(R.id.btn_set_default);
        }
        
        public void bind(SmsTemplate template) {
//            Log.d(TAG, "Name: " + template.getName() + ", Is Default: " + template.isDefault());

            tvTemplateName.setText(template.getName());
            tvTemplateContent.setText(template.getContent());

            // Show/hide default badge
            if (template.isDefault()) {
//                tvDefaultBadge.setVisibility(View.VISIBLE);
                btnSetDefault.setVisibility(View.GONE);
            } else {
//                tvDefaultBadge.setVisibility(View.GONE);
                btnSetDefault.setVisibility(View.VISIBLE);
            }
            
            // Set click listeners
            btnEdit.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onEditTemplate(template);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onDeleteTemplate(template);
                }
            });
            
            btnSetDefault.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onSetDefaultTemplate(template);
                }
            });
        }
    }
} 