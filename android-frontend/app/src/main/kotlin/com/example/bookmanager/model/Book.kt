package com.example.bookmanager.model

import com.google.gson.annotations.SerializedName

data class Book(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("bookname") val bookname: String = "",
    @SerializedName("url") val url: String = "",
    @SerializedName("bookdata") val bookdata: String = "",
    @SerializedName("txt") val txt: String = ""
)