package com.healthapp.bodynex.api;

import com.healthapp.bodynex.models.ApiResponse;
import com.healthapp.bodynex.models.LoginRequest;
import com.healthapp.bodynex.models.LoginResponse;
import com.healthapp.bodynex.models.RegisterRequest;
import com.healthapp.bodynex.models.HealthProfileRequest;
import com.healthapp.bodynex.models.Dashboard;
import com.healthapp.bodynex.models.BmiRequest;
import com.healthapp.bodynex.models.BmiResponse;
import com.healthapp.bodynex.models.BpRequest;
import com.healthapp.bodynex.models.BpResponse;
import com.healthapp.bodynex.models.SugarRequest;
import com.healthapp.bodynex.models.SugarResponse;
import com.healthapp.bodynex.models.DailyTrackingRequest;
import com.healthapp.bodynex.models.DailyTrackingResponse;
import com.healthapp.bodynex.models.SleepRequest;
import com.healthapp.bodynex.models.SleepResponse;
import com.healthapp.bodynex.models.RiskPredictionResponse;
import com.healthapp.bodynex.models.FullReport;
import retrofit2.http.Query;
import java.util.List;
import retrofit2.http.DELETE;
import retrofit2.http.Path;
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

    @POST("api/bmi")
    Call<ApiResponse<BmiResponse>> saveBmi(@Body BmiRequest request);

    @GET("api/bmi")
    Call<ApiResponse<List<BmiResponse>>> getBmiHistory();

    @DELETE("api/bmi/{id}")
    Call<ApiResponse<Object>> deleteBmi(@Path("id") long id);

    @POST("api/health/bp")
    Call<ApiResponse<BpResponse>> saveBp(@Body BpRequest request);

    @GET("api/health/bp")
    Call<ApiResponse<List<BpResponse>>> getBpHistory();

    @POST("api/health/sugar")
    Call<ApiResponse<SugarResponse>> saveSugar(@Body SugarRequest request);

    @GET("api/health/sugar")
    Call<ApiResponse<List<SugarResponse>>> getSugarHistory();

    @POST("api/tracking")
    Call<ApiResponse<DailyTrackingResponse>> saveTracking(@Body DailyTrackingRequest request);

    @GET("api/tracking")
    Call<ApiResponse<DailyTrackingResponse>> getTracking(@Query("date") String date);

    @POST("api/sleep")
    Call<ApiResponse<SleepResponse>> saveSleep(@Body SleepRequest request);

    @GET("api/sleep")
    Call<ApiResponse<List<SleepResponse>>> getSleepHistory();

    @GET("api/risk")
    Call<ApiResponse<RiskPredictionResponse>> getRiskPrediction();

    @GET("api/report")
    Call<ApiResponse<FullReport>> getFullReport();
}