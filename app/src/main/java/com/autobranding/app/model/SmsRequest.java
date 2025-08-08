package com.autobranding.app.model;

import com.google.gson.annotations.SerializedName;

public class SmsRequest {
    
    @SerializedName("phone_number")
    private String phoneNumber;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("call_type")
    private String callType;
    
    @SerializedName("template_id")
    private Integer templateId;
    
    public SmsRequest(String phoneNumber, String message, String callType) {
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.callType = callType;
    }
    
    public SmsRequest(String phoneNumber, String message, String callType, Integer templateId) {
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.callType = callType;
        this.templateId = templateId;
    }
    
    // Getters and Setters
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getCallType() {
        return callType;
    }
    
    public void setCallType(String callType) {
        this.callType = callType;
    }
    
    public Integer getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }
} 