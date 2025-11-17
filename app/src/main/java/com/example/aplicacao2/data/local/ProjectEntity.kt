package com.example.aplicacao2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabela do banco de dados Room
@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String?
)