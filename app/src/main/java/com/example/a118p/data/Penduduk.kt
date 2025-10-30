package com.example.a118p.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "penduduk_table")
data class Penduduk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val nik: String,
    val kabupaten: String,
    val kecamatan: String,
    val desa: String,
    val rt: String,
    val rw: String,
    val jenisKelamin: String,
    val statusPernikahan: String
)
