package com.example.a118p

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.a118p.data.Penduduk

class PendudukAdapter(
    private var dataList: List<Penduduk>,
    private val onDelete: (Penduduk) -> Unit
) : RecyclerView.Adapter<PendudukAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tv_item_nama)
        val tvNik: TextView = itemView.findViewById(R.id.tv_item_nik)
        val tvAlamat: TextView = itemView.findViewById(R.id.tv_item_alamat)
        val tvRtRw: TextView = itemView.findViewById(R.id.tv_item_rt_rw)
        val tvJenisKelamin: TextView = itemView.findViewById(R.id.tv_item_jenis_kelamin)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_item_status)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_penduduk, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val penduduk = dataList[position]

        holder.tvNama.text = penduduk.nama
        holder.tvNik.text = "NIK: ${penduduk.nik}"
        holder.tvAlamat.text = "Desa ${penduduk.desa}, Kec. ${penduduk.kecamatan}, Kab. ${penduduk.kabupaten}"
        holder.tvRtRw.text = "RT ${penduduk.rt} / RW ${penduduk.rw}"
        holder.tvJenisKelamin.text = penduduk.jenisKelamin
        holder.tvStatus.text = penduduk.statusPernikahan

        holder.btnDelete.setOnClickListener { onDelete(penduduk) }
    }

    override fun getItemCount() = dataList.size

    fun updateData(newData: List<Penduduk>) {
        dataList = newData
        notifyDataSetChanged()
    }
}
