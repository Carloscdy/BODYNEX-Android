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
import com.healthapp.bodynex.models.ReminderModel;
import com.healthapp.bodynex.models.ReminderRequestModel;
import com.healthapp.bodynex.models.WalkingSessionRequestModel;
import com.healthapp.bodynex.models.FamilyOverviewModel;
import com.healthapp.bodynex.models.FamilyMemberModel;
import com.healthapp.bodynex.models.MemberHealthModel;
import com.healthapp.bodynex.models.InviteRequestModel;
import com.healthapp.bodynex.models.AlertRequestModel;
import com.healthapp.bodynex.models.NotificationModel;
import com.healthapp.bodynex.models.AccountModel;
import com.healthapp.bodynex.models.ProfileImageRequestModel;
import com.healthapp.bodynex.models.UpdateProfileRequestModel;
import com.healthapp.bodynex.models.ChangePasswordRequestModel;
import com.healthapp.bodynex.models.GoalsModel;
import com.healthapp.bodynex.models.GoalsRequestModel;
import com.healthapp.bodynex.models.ForgotPasswordRequestModel;
import com.healthapp.bodynex.models.VerifyOtpRequestModel;
import com.healthapp.bodynex.models.ResetPasswordRequestModel;
import com.healthapp.bodynex.models.GoogleAuthRequestModel;
import java.util.Map;
import retrofit2.http.PUT;
import retrofit2.http.PATCH;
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

    @GET("api/reminders")
    Call<ApiResponse<List<ReminderModel>>> getReminders();

    @POST("api/reminders")
    Call<ApiResponse<ReminderModel>> createReminder(@Body ReminderRequestModel body);

    @PUT("api/reminders/{id}")
    Call<ApiResponse<ReminderModel>> updateReminder(@Path("id") long id, @Body ReminderRequestModel body);

    @PATCH("api/reminders/{id}/toggle")
    Call<ApiResponse<ReminderModel>> toggleReminder(@Path("id") long id, @Body Map<String, Boolean> body);

    @DELETE("api/reminders/{id}")
    Call<ApiResponse<Object>> deleteReminder(@Path("id") long id);

    @POST("api/walking")
    Call<ApiResponse<Object>> saveWalkingSession(@Body WalkingSessionRequestModel body);

    @POST("api/family/invite")
    Call<ApiResponse<FamilyMemberModel>> inviteFamily(@Body InviteRequestModel body);

    @GET("api/family")
    Call<ApiResponse<FamilyOverviewModel>> getFamily();

    @GET("api/family/invitations")
    Call<ApiResponse<List<FamilyMemberModel>>> getInvitations();

    @POST("api/family/invitations/{id}/accept")
    Call<ApiResponse<Object>> acceptInvitation(@Path("id") long id);

    @POST("api/family/invitations/{id}/decline")
    Call<ApiResponse<Object>> declineInvitation(@Path("id") long id);

    @GET("api/family/{id}/health")
    Call<ApiResponse<MemberHealthModel>> getMemberHealth(@Path("id") long id);

    @POST("api/family/alert")
    Call<ApiResponse<Object>> sendFamilyAlert(@Body AlertRequestModel body);

    @DELETE("api/family/{id}")
    Call<ApiResponse<Object>> removeFamilyMember(@Path("id") long id);

    @GET("api/family/notifications")
    Call<ApiResponse<List<NotificationModel>>> getNotifications();

    @GET("api/account")
    Call<ApiResponse<AccountModel>> getAccount();

    @PUT("api/account")
    Call<ApiResponse<AccountModel>> updateAccount(@Body UpdateProfileRequestModel body);

    @POST("api/account/image")
    Call<ApiResponse<AccountModel>> uploadProfileImage(@Body ProfileImageRequestModel body);

    @DELETE("api/account/image")
    Call<ApiResponse<AccountModel>> removeProfileImage();

    @POST("api/account/password")
    Call<ApiResponse<Object>> changePassword(@Body ChangePasswordRequestModel body);

    @GET("api/settings/goals")
    Call<ApiResponse<GoalsModel>> getGoals();

    @PUT("api/settings/goals")
    Call<ApiResponse<GoalsModel>> updateGoals(@Body GoalsRequestModel body);

    @DELETE("api/settings/account")
    Call<ApiResponse<Object>> deleteAccount();

    @POST("api/auth/google")
    Call<ApiResponse<LoginResponse>> googleLogin(@Body GoogleAuthRequestModel body);

    @POST("api/auth/forgot-password")
    Call<ApiResponse<Object>> forgotPassword(@Body ForgotPasswordRequestModel body);

    @POST("api/auth/verify-otp")
    Call<ApiResponse<Object>> verifyOtp(@Body VerifyOtpRequestModel body);

    @POST("api/auth/reset-password")
    Call<ApiResponse<Object>> resetPassword(@Body ResetPasswordRequestModel body);

    @retrofit2.http.POST("api/auth/fcm-token")
    retrofit2.Call<com.healthapp.bodynex.models.ApiResponse<Object>> registerFcmToken(
            @retrofit2.http.Body com.healthapp.bodynex.models.FcmTokenRequest request);
}