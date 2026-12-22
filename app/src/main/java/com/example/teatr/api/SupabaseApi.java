package com.example.teatr.api;

import com.example.teatr.models.Booking;
import com.example.teatr.models.Hall;
import com.example.teatr.models.Play;
import com.example.teatr.models.Review;
import com.example.teatr.models.Seat;
import com.example.teatr.models.Session;
import com.example.teatr.models.Theater;
import com.example.teatr.models.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.*;

public interface SupabaseApi {

    // ========== АУТЕНТИФИКАЦИЯ ==========
    @POST("auth/v1/signup")
    Call<Map<String, Object>> signUp(@Body Map<String, Object> credentials);

    @POST("auth/v1/token")
    Call<Map<String, Object>> signIn(@Query("grant_type") String grantType, @Body Map<String, String> credentials);
    @POST("auth/v1/logout")
    Call<Void> logout(@Header("Authorization") String token);

    // ========== СПЕКТАКЛИ ==========
    @GET("rest/v1/plays")
    Call<List<Play>> getPlays(@Header("apikey") String apiKey,
                              @Query("select") String select);

    @GET("rest/v1/plays")
    Call<List<Play>> getPlayById(@Header("apikey") String apiKey,
                                 @Query("id") String idFilter);

    @GET("rest/v1/plays")
    Call<List<Play>> getPlayDetailsById(@Header("apikey") String apiKey,
                                        @Query("id") String idFilter,
                                        @Query("select") String select);

    @GET("rest/v1/theaters")
    Call<List<Theater>> getTheaterById(@Header("apikey") String apiKey,
                                       @Query("id") String idFilter);

    // ========== СЕАНСЫ ==========
    @GET("rest/v1/sessions")
    Call<List<Session>> getSessionsByPlay(@Header("apikey") String apiKey,
                                          @Query("play_id") String playId);

    @GET("rest/v1/sessions")
    Call<List<Session>> getNearestSessionByPlay(@Header("apikey") String apiKey,
                                                @Query("play_id") String playId,
                                                @Query("select") String select,
                                                @Query("order") String order,
                                                @Query("limit") int limit);

    @GET("rest/v1/sessions")
    Call<Session> getSessionById(@Header("apikey") String apiKey,
                                 @Query("id") Long id);

    // ========== МЕСТА ==========
    @GET("rest/v1/seats")
    Call<List<Seat>> getSeatsByHall(@Header("apikey") String apiKey,
                                    @Query("hall_id") String hallId,
                                    @Query("order") String order);

    @GET("rest/v1/halls")
    Call<List<Hall>> getHallById(@Header("apikey") String apiKey,
                                 @Query("id") String idFilter,
                                 @Query("select") String select);

    @GET("rest/v1/reviews")
    Call<List<Review>> getReviewsByPlay(@Header("apikey") String apiKey,
                                        @Query("play_id") String playIdFilter,
                                        @Query("order") String order);

    @POST("rest/v1/reviews")
    Call<Void> createReview(@Header("apikey") String apiKey,
                            @Header("Authorization") String token,
                            @Header("Prefer") String prefer,
                            @Body Review review);

    // ========== БРОНИРОВАНИЯ ==========
    @GET("rest/v1/bookings")
    Call<List<Booking>> getBookingsForSession(@Header("apikey") String apiKey,
                                              @Query("session_id") String sessionId);

    @POST("rest/v1/bookings")
    Call<Void> createBookings(@Header("apikey") String apiKey,
                             @Header("Authorization") String token,
                             @Body List<Booking> bookings);

    @GET("rest/v1/users")
    Call<List<User>> getUserById(@Header("apikey") String apiKey,
                                 @Header("Authorization") String token,
                                 @Query("id") String userId);

    @PATCH("rest/v1/users")
    Call<Void> updateUser(@Header("apikey") String apiKey,
                          @Header("Authorization") String token,
                          @Header("Prefer") String prefer,
                          @Query("id") String userIdFilter,
                          @Body Map<String, Object> updates);

    // Проверка, добавлен ли спектакль в избранное
    @GET("rest/v1/favorites")
    Call<List<Map<String, Object>>> isFavorite(@Header("apikey") String apiKey,
                                               @Header("Authorization") String token,
                                               @Query("user_id") String userId,
                                               @Query("play_id") String playId);

    // Добавление в избранное
    // Добавление в избранное – возвращаем Void (не нужно парсить тело)
    @POST("rest/v1/favorites")
    Call<Void> addFavorite(@Header("apikey") String apiKey,
                           @Header("Authorization") String token,
                           @Body Map<String, Object> favorite);

    // Удаление из избранного – возвращаем Void
    @DELETE("rest/v1/favorites")
    Call<Void> removeFavorite(@Header("apikey") String apiKey,
                              @Header("Authorization") String token,
                              @Query("user_id") String userIdFilter,
                              @Query("play_id") String playIdFilter);

    // Получение всех избранных записей пользователя
    @GET("rest/v1/favorites")
    Call<List<Map<String, Object>>> getFavorites(@Header("apikey") String apiKey,
                                                 @Header("Authorization") String token,
                                                 @Query("user_id") String userIdFilter);

    // Перегруженный метод getPlaysF для фильтрации по id (in.(...))
    @GET("rest/v1/plays")
    Call<List<Play>> getPlaysF(@Header("apikey") String apiKey, @Query("id") String idFilter);

    @GET("rest/v1/plays")
    Call<List<Play>> getPlaysFWithDetails(@Header("apikey") String apiKey,
                                          @Query("id") String idFilter,
                                          @Query("select") String select);

    // Получить бронирования пользователя с возможностью выборки связанных данных
    @GET("rest/v1/bookings")
    Call<List<Booking>> getUserBookings(@Header("apikey") String apiKey,
                                        @Header("Authorization") String token,
                                        @Query("user_id") String userIdFilter,
                                        @Query("select") String select);

    // Получить сеанс по id
    @GET("rest/v1/sessions")
    Call<List<Session>> getSessionById(@Header("apikey") String apiKey,
                                       @Query("id") String idFilter);

    @GET("rest/v1/seats")
    Call<List<Seat>> getSeatById(@Header("apikey") String apiKey,
                                 @Query("id") String idFilter);

}
