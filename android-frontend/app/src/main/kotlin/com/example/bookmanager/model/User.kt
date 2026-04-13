package com.example.bookmanager.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("account") val account: String = "",
    @SerializedName("password") val password: String = "",
    @SerializedName("username") val username: String = "",
    @SerializedName("avatar") val avatar: String = "",
    @SerializedName("status") val status: String = ""
)