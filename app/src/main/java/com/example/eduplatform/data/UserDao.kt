package com.example.eduplatform.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE name = :name AND password = :password LIMIT 1")
    suspend fun login(name: String, password: String): User?

    @Query("SELECT * FROM users WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Query("UPDATE users SET password = :password WHERE id = :id")
    suspend fun updatePassword(id: Int, password: String)
}