package com.example.phishguard;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import java.util.List;

public interface ApiService {

    @POST("auth/signup")
    Call<SignupResponse> signup(@Body AuthRequest request);

    @POST("auth/login")
    Call<LoginResponse> login(@Body AuthRequest request);

    @POST("check")
    Call<CheckResponse> checkUrl(@Header("Authorization") String token, @Body UrlRequest request);

    @GET("history")
    Call<List<HistoryResponse>> getHistory(@Header("Authorization") String token);
}