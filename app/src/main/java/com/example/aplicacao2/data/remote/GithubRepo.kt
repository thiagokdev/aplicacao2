package com.example.aplicacao2.data.remote

import com.google.gson.annotations.SerializedName

// DTO (Data Transfer Object) - Mapeia a resposta JSON
data class GithubRepo(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?
)