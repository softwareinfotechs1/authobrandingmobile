package com.autobranding.app.ui.templates;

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

public class SmsTemplateAdapter extends RecyclerView.Adapter<SmsTemplateAdapter.TemplateViewHolder> {

    public interface OnItemActionListener {
        void onEdit(SmsTemplate template);
        void onDelete(SmsTemplate template);

        void onSetDefault(SmsTemplate template);
    }

    private List<SmsTemplate> templates;
    private final OnItemActionListener listener;

    public SmsTemplateAdapter(List<SmsTemplate> templates, OnItemActionListener listener) {
        this.templates = templates;
        this.listener = listener;
    }

    public void updateList(List<SmsTemplate> newTemplates) {
        this.templates = newTemplates;
        notifyDataSetChanged();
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
        return templates != null ? templates.size() : 0;
    }

    class TemplateViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvContent;
        ImageButton btnEdit, btnDelete, btnSetDefault;

        TemplateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_template_name);
            tvContent = itemView.findViewById(R.id.tv_template_content);
            btnSetDefault = itemView.findViewById(R.id.btn_set_default);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        void bind(SmsTemplate template) {
            tvName.setText(template.getName());
            tvContent.setText(template.getContent());
            btnSetDefault.setOnClickListener(v -> listener.onSetDefault(template));
            btnEdit.setOnClickListener(v -> listener.onEdit(template));
            btnDelete.setOnClickListener(v -> listener.onDelete(template));
        }
    }
}
