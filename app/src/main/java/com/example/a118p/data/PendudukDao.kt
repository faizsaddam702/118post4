package com.example.a118p.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PendudukDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(penduduk: Penduduk)

    @Delete
    suspend fun delete(penduduk: Penduduk)

    @Query("DELETE FROM penduduk_table")
    suspend fun deleteAll()

    @Query("SELECT * FROM penduduk_table ORDER BY id DESC")
    fun getAllPenduduk(): LiveData<List<Penduduk>>
}
