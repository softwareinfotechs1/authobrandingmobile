package com.autobranding.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.autobranding.app.R;
import com.autobranding.app.data.entity.SmsLog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SmsHistoryAdapter extends RecyclerView.Adapter<SmsHistoryAdapter.SmsViewHolder> {

    private List<SmsLog> smsLogs;

    public SmsHistoryAdapter(List<SmsLog> smsLogs) {
        this.smsLogs = smsLogs;
    }

    @NonNull
    @Override
    public SmsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sms_history, parent, false);
        return new SmsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SmsViewHolder holder, int position) {
        SmsLog log = smsLogs.get(position);
        holder.phone.setText(log.getPhoneNumber());
        holder.template.setText(log.getTemplateUsed());
        holder.status.setText(log.isSmsSent() ? "✅ Sent" : "❌ Failed");

        String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(new Date(log.getTimestamp()));
        holder.date.setText(dateStr);
    }

    @Override
    public int getItemCount() {
        return smsLogs.size();
    }
    public void updateLogs(List<SmsLog> logs) {
        this.smsLogs = logs;
        notifyDataSetChanged();
    }



    static class SmsViewHolder extends RecyclerView.ViewHolder {
        TextView phone, template, status, date;

        SmsViewHolder(@NonNull View itemView) {
            super(itemView);
            phone = itemView.findViewById(R.id.tv_phone);
            template = itemView.findViewById(R.id.tv_template);
            status = itemView.findViewById(R.id.tv_status);
            date = itemView.findViewById(R.id.tv_date);
        }
    }
}
