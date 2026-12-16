
package com.example.restoran

data class Makanan(
    val kode_makanan: String = "",
    val nama_makanan: String = "",
    val harga_rupiah: Int = 0
)

data class DetailPesanan(
    val kode_makanan: String = "",
    val nama_makanan: String = "",
    val harga_satuan_rupiah: Int = 0,
    val jumlah_porsi: Int = 0,
    val subtotal_rupiah: Int = 0
)

data class Pesanan(
    val id: String = "",
    val nomor_meja: Int = 0,
    val status: String = "",
    val dibuat_pada: String = "",
    val total_rupiah: Int = 0,
    val items: List<DetailPesanan> = emptyList()
)

data class Statistik(
    val jumlahPesanan: Int = 0,
    val baru: Int = 0,
    val diproses: Int = 0,
    val selesai: Int = 0,
    val dibatalkan: Int = 0,
    val totalSelesai: Int = 0
)
