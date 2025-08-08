package com.autobranding.app.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sms_logs")
public class SmsLog {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String phoneNumber;
    private String callType; // incoming, outgoing, missed
    private long timestamp;
    private String templateUsed;
    private boolean smsSent;
    private String smsContent;
    
    public SmsLog(String phoneNumber, String callType, long timestamp, String templateUsed, boolean smsSent, String smsContent) {
        this.phoneNumber = phoneNumber;
        this.callType = callType;
        this.timestamp = timestamp;
        this.templateUsed = templateUsed;
        this.smsSent = smsSent;
        this.smsContent = smsContent;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getCallType() {
        return callType;
    }
    
    public void setCallType(String callType) {
        this.callType = callType;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getTemplateUsed() {
        return templateUsed;
    }
    
    public void setTemplateUsed(String templateUsed) {
        this.templateUsed = templateUsed;
    }
    
    public boolean isSmsSent() {
        return smsSent;
    }
    
    public void setSmsSent(boolean smsSent) {
        this.smsSent = smsSent;
    }
    
    public String getSmsContent() {
        return smsContent;
    }
    
    public void setSmsContent(String smsContent) {
        this.smsContent = smsContent;
    }
} 