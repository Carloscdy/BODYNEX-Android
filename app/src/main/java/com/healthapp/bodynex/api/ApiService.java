package com.healthapp.bodynex.api;

import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.LoginRequest;
import com.healthapp.bodynex.models.LoginResponse;
import com.healthapp.bodynex.models.RegisterRequest;
import com.healthapp.bodynex.models.HealthProfileRequest;
import com.healthapp.bodynex.models.Dashboard;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.GET;

public interface ApiService {

    @POST("api/auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

    @POST("api/auth/register")
    Call<ApiResponse<LoginResponse>> register(@Body RegisterRequest request);

    @POST("api/profile")
    Call<ApiResponse<Object>> saveProfile(@Body HealthProfileRequest request);

    @GET("api/dashboard")
    Call<ApiResponse<Dashboard>> getDashboard();
}