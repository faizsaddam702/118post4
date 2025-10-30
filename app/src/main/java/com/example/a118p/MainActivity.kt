package com.example.a118p

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.a118p.data.Penduduk
import com.example.a118p.data.PendudukDatabase
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // Input field
    private lateinit var etNama: EditText
    private lateinit var etNik: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRt: EditText
    private lateinit var etRw: EditText

    // Pilihan jenis kelamin (RadioButton)
    private lateinit var radioGroupJenisKelamin: RadioGroup
    private lateinit var radioLaki: RadioButton
    private lateinit var radioPerempuan: RadioButton

    // Spinner status pernikahan
    private lateinit var spinnerStatusPernikahan: Spinner

    // Tombol
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button

    // RecyclerView
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: TextView

    // Room database
    private lateinit var database: PendudukDatabase
    private lateinit var adapter: PendudukAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        database = PendudukDatabase.getDatabase(this)

        initViews()
        setupPilihan()
        setupRecyclerView()
        setupButtons()
        observeData()
    }

    private fun initViews() {
        etNama = findViewById(R.id.et_nama)
        etNik = findViewById(R.id.et_nik)
        etKabupaten = findViewById(R.id.et_kabupaten)
        etKecamatan = findViewById(R.id.et_kecamatan)
        etDesa = findViewById(R.id.et_desa)
        etRt = findViewById(R.id.et_rt)
        etRw = findViewById(R.id.et_rw)

        radioGroupJenisKelamin = findViewById(R.id.radio_group_jenis_kelamin)
        radioLaki = findViewById(R.id.radio_laki)
        radioPerempuan = findViewById(R.id.radio_perempuan)

        spinnerStatusPernikahan = findViewById(R.id.spinner_status_pernikahan)

        btnSimpan = findViewById(R.id.btn_simpan)
        btnReset = findViewById(R.id.btn_reset)
        recyclerView = findViewById(R.id.recycler_data)
        tvNoData = findViewById(R.id.tv_no_data)
    }

    private fun setupPilihan() {
        // Status Pernikahan (Spinner)
        val statusOptions = arrayOf("Pilih Status", "Belum Menikah", "Menikah", "Cerai Hidup", "Cerai Mati")
        val adapterStatus = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        adapterStatus.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStatusPernikahan.adapter = adapterStatus

        // RadioGroup Jenis Kelamin (tidak perlu adapter)
        radioGroupJenisKelamin.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radio_laki -> {} // Optional: logika tambahan
                R.id.radio_perempuan -> {}
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = PendudukAdapter(emptyList()) { penduduk ->
            deletePenduduk(penduduk)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupButtons() {
        btnSimpan.setOnClickListener {
            if (validateInput()) {
                saveData()
            }
        }

        btnReset.setOnClickListener {
            resetAllData()
        }
    }

    private fun observeData() {
        database.pendudukDao().getAllPenduduk().observe(this) { pendudukList ->
            if (pendudukList.isEmpty()) {
                tvNoData.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                tvNoData.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                adapter.updateData(pendudukList)
            }
        }
    }

    private fun validateInput(): Boolean {
        if (etNama.text.toString().trim().isEmpty()) {
            showToast("Nama harus diisi")
            etNama.requestFocus()
            return false
        }
        if (etNik.text.toString().trim().isEmpty()) {
            showToast("NIK harus diisi")
            etNik.requestFocus()
            return false
        }
        if (etNik.text.toString().trim().length != 16) {
            showToast("NIK harus 16 digit")
            etNik.requestFocus()
            return false
        }
        if (etKabupaten.text.toString().trim().isEmpty()) {
            showToast("Kabupaten harus diisi")
            etKabupaten.requestFocus()
            return false
        }
        if (etKecamatan.text.toString().trim().isEmpty()) {
            showToast("Kecamatan harus diisi")
            etKecamatan.requestFocus()
            return false
        }
        if (etDesa.text.toString().trim().isEmpty()) {
            showToast("Desa harus diisi")
            etDesa.requestFocus()
            return false
        }
        if (etRt.text.toString().trim().isEmpty()) {
            showToast("RT harus diisi")
            etRt.requestFocus()
            return false
        }
        if (etRw.text.toString().trim().isEmpty()) {
            showToast("RW harus diisi")
            etRw.requestFocus()
            return false
        }
        if (radioGroupJenisKelamin.checkedRadioButtonId == -1) {
            showToast("Pilih jenis kelamin")
            return false
        }
        if (spinnerStatusPernikahan.selectedItemPosition == 0) {
            showToast("Pilih status pernikahan")
            return false
        }
        return true
    }

    private fun saveData() {
        val jenisKelamin = when (radioGroupJenisKelamin.checkedRadioButtonId) {
            R.id.radio_laki -> "Laki-laki"
            R.id.radio_perempuan -> "Perempuan"
            else -> ""
        }

        val penduduk = Penduduk(
            nama = etNama.text.toString().trim(),
            nik = etNik.text.toString().trim(),
            kabupaten = etKabupaten.text.toString().trim(),
            kecamatan = etKecamatan.text.toString().trim(),
            desa = etDesa.text.toString().trim(),
            rt = etRt.text.toString().trim(),
            rw = etRw.text.toString().trim(),
            jenisKelamin = jenisKelamin,
            statusPernikahan = spinnerStatusPernikahan.selectedItem.toString()
        )

        lifecycleScope.launch {
            database.pendudukDao().insert(penduduk)
            runOnUiThread {
                showToast("Data berhasil disimpan")
                clearForm()
            }
        }
    }

    private fun deletePenduduk(penduduk: Penduduk) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus data ${penduduk.nama}?")
            .setPositiveButton("Ya") { _, _ ->
                lifecycleScope.launch {
                    database.pendudukDao().delete(penduduk)
                    runOnUiThread { showToast("Data berhasil dihapus") }
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun resetAllData() {
        AlertDialog.Builder(this)
            .setTitle("Reset Semua Data")
            .setMessage("Apakah Anda yakin ingin menghapus SEMUA data?")
            .setPositiveButton("Ya") { _, _ ->
                lifecycleScope.launch {
                    database.pendudukDao().deleteAll()
                    runOnUiThread { showToast("Semua data berhasil dihapus") }
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun clearForm() {
        etNama.text.clear()
        etNik.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRt.text.clear()
        etRw.text.clear()
        radioGroupJenisKelamin.clearCheck()
        spinnerStatusPernikahan.setSelection(0)
        etNama.requestFocus()
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
