package com.autobranding.app.network;

import com.autobranding.app.model.ApiResponse;
import com.autobranding.app.model.ForgotPasswordRequest;
import com.autobranding.app.model.LoginRequest;
import com.autobranding.app.model.LoginResponse;
import com.autobranding.app.model.RegisterRequest;
import com.autobranding.app.model.SmsTemplate;
import com.autobranding.app.model.SubscriptionResponse;
import com.autobranding.app.model.User;
import com.autobranding.app.model.SmsRequest;


import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    
    // Authentication
    @POST("auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest loginRequest);
    
    @POST("auth/register")
    Call<ApiResponse<User>> register(@Body RegisterRequest registerRequest);
    
    @POST("auth/forgot-password")
    Call<ApiResponse<Void>> forgotPassword(@Body ForgotPasswordRequest forgotPasswordRequest);
    
    @POST("auth/logout")
    Call<ApiResponse<Void>> logout(@Header("Authorization") String token);
    
    // User and Subscription
    @GET("user/profile")
    Call<ApiResponse<User>> getUserProfile(@Header("Authorization") String token);
    
    @GET("user/subscription")
    Call<ApiResponse<SubscriptionResponse>> getSubscriptionStatus(@Header("Authorization") String token);
    
    // SMS Templates
    @GET("sms/templates")
    Call<ApiResponse<List<SmsTemplate>>> getSmsTemplates(@Header("Authorization") String token);
    
    @POST("sms/templates")
    Call<ApiResponse<SmsTemplate>> createSmsTemplate(@Header("Authorization") String token, @Body SmsTemplate template);
    
    @PUT("sms/templates/{id}")
    Call<ApiResponse<SmsTemplate>> updateSmsTemplate(@Header("Authorization") String token, @Path("id") int id, @Body SmsTemplate template);
    
    @DELETE("sms/templates/{id}")
    Call<ApiResponse<Void>> deleteSmsTemplate(@Header("Authorization") String token, @Path("id") int id);
    
    @PUT("sms/templates/{id}/default")
    Call<ApiResponse<Void>> setDefaultTemplate(@Header("Authorization") String token, @Path("id") int id);
    
    // SMS Sending
    @POST("sms/send")
    Call<ApiResponse<Void>> sendSms(@Header("Authorization") String token, @Body SmsRequest smsRequest);
} 