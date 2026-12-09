package ru.practicum.android.diploma.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_vacancies")
data class FavoriteVacancyEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String?,
    val salary: String?,
    val address: String?,
    val experience: String?,
    val schedule: String?,
    val employment: String?,
    val contacts: String?,
    val employer: String?,
    val area: String?,
    val skills: String?,
    val url: String?,
    val industry: String?,
    @ColumnInfo(defaultValue = "0")
    val addedAt: Long = 0
)
