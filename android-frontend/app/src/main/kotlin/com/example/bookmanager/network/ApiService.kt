package com.example.bookmanager.network

import com.example.bookmanager.model.User
import com.example.bookmanager.model.Book
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Query

interface ApiService {
    // 用户相关API
    @POST("/api/users")
    fun registerUser(@Body user: User): Call<User>

    @GET("/api/users/check-account")
    fun checkAccountExist(@Query("account") account: String): Call<Boolean>

    @POST("/api/users/check-password")
    fun checkPasswordByAccount(@Query("account") account: String, @Query("password") password: String): Call<Boolean>

    @GET("/api/users/username")
    fun getUsernameByAccount(@Query("account") account: String): Call<String>

    @PUT("/api/users/update-password")
    fun updatePassword(@Query("account") account: String, @Query("password") password: String): Call<Unit>

    @PUT("/api/users/update-avatar")
    fun updateAvatar(@Query("account") account: String, @Query("avatar") avatar: String): Call<Unit>

    @PUT("/api/users/update-username")
    fun updateUsername(@Query("account") account: String, @Query("username") username: String): Call<Unit>

    @GET("/api/users/avatar")
    fun getAvatarByAccount(@Query("account") account: String): Call<String>

    @GET("/api/users/status")
    fun getStatusByAccount(@Query("account") account: String): Call<String>

    // 图书相关API
    @GET("/api/books")
    fun getAllBooks(): Call<List<Book>>

    @GET("/api/books/book")
    fun getBookByBookname(@Query("bookname") bookname: String): Call<List<Book>>

    @GET("/api/books/like-book")
    fun searchBooks(@Query("bookname") bookname: String): Call<List<Book>>

    @GET("/api/books/url")
    fun getBookUrl(@Query("bookname") bookname: String): Call<String>

    @GET("/api/books/txt")
    fun getBookTxt(@Query("bookname") bookname: String): Call<String>

    @POST("/api/books")
    fun addBook(@Body book: Book): Call<Book>

    @DELETE("/api/books/delete-books")
    fun deleteBook(@Query("bookname") bookname: String): Call<Unit>

    @PUT("/api/books/update-book")
    fun updateBook(
        @Query("bookname") bookname: String,
        @Query("newbookname") newbookname: String,
        @Query("url") url: String,
        @Query("bookdata") bookdata: String,
        @Query("txt") txt: String
    ): Call<Unit>
}