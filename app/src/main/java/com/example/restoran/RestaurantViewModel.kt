
package com.example.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.UUID

class RestaurantViewModel : ViewModel() {

    var username by mutableStateOf("")
    var password by mutableStateOf("")
    var sudahLogin by mutableStateOf(false)

    var pesan by mutableStateOf("")
    var loading by mutableStateOf(false)

    var menu by mutableStateOf<List<Makanan>>(emptyList())
    var pesanan by mutableStateOf<List<Pesanan>>(emptyList())
    var detail by mutableStateOf<Pesanan?>(null)

    var nomorMeja by mutableStateOf("")
    var jumlahPorsi by mutableStateOf(mutableMapOf<String, String>())

    var tanggalStatistik by mutableStateOf(LocalDate.now().toString())
    var statistik by mutableStateOf(Statistik())

    private var api: RestoranApi? = null
    private var sebelumBerikutnya: String? = null

    // LOGIN
    fun login() {
        if (username.isBlank() || password.isBlank()) {
            pesan = "Username dan password harus diisi."
            return
        }

        viewModelScope.launch {
            loading = true
            pesan = ""

            try {
                val client = ApiClient.create(
                    username.trim(),
                    password
                )

                val hasil = client.getMenu()

                menu = hasil.arrayData().map { item ->
                    Makanan(
                        kode_makanan = item.string("kode_makanan"),
                        nama_makanan = item.string("nama_makanan"),
                        harga_rupiah = item.int("harga_rupiah")
                    )
                }

                api = client
                sudahLogin = true
                pesan = "Login berhasil."

                muatRiwayat()
            } catch (e: Exception) {
                api = null
                sudahLogin = false
                pesan = "Login gagal: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // LOGOUT
    fun logout() {
        api = null
        username = ""
        password = ""
        sudahLogin = false
        menu = emptyList()
        pesanan = emptyList()
        detail = null
        jumlahPorsi.clear()
        nomorMeja = ""
        sebelumBerikutnya = null
        pesan = "Kamu sudah logout."
    }

    // MEMUAT MENU
    fun muatMenu() {
        val client = api ?: return

        viewModelScope.launch {
            loading = true

            try {
                val hasil = client.getMenu()

                menu = hasil.arrayData().map { item ->
                    Makanan(
                        kode_makanan = item.string("kode_makanan"),
                        nama_makanan = item.string("nama_makanan"),
                        harga_rupiah = item.int("harga_rupiah")
                    )
                }

                pesan = "Menu berhasil dimuat."
            } catch (e: Exception) {
                pesan = "Gagal memuat menu: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MENGUBAH JUMLAH PORSI
    fun ubahJumlah(kode: String, jumlah: String) {
        if (jumlah.isNotEmpty() && jumlah.any { !it.isDigit() }) {
            return
        }

        jumlahPorsi = jumlahPorsi.toMutableMap().apply {
            if (jumlah.isBlank() || jumlah == "0") {
                remove(kode)
            } else {
                put(kode, jumlah)
            }
        }
    }

    // MEMBUAT PESANAN
    fun buatPesanan() {
        val client = api ?: return
        val meja = nomorMeja.toIntOrNull()

        if (meja == null || meja !in 1..999) {
            pesan = "Nomor meja harus angka 1 sampai 999."
            return
        }

        val items = jumlahPorsi.mapNotNull { (kode, jumlah) ->
            val porsi = jumlah.toIntOrNull()

            if (porsi != null && porsi in 1..999) {
                kode to porsi
            } else {
                null
            }
        }

        if (items.isEmpty() || items.size > 50) {
            pesan = "Pilih 1 sampai 50 jenis makanan."
            return
        }

        viewModelScope.launch {
            loading = true
            pesan = ""

            try {
                val body = JsonObject().apply {
                    addProperty("nomor_meja", meja)

                    add("items", JsonArray().apply {
                        items.forEach { (kode, porsi) ->
                            add(JsonObject().apply {
                                addProperty("kode_makanan", kode)
                                addProperty("jumlah_porsi", porsi)
                            })
                        }
                    })
                }

                val hasil = client.buatPesanan(
                    key = UUID.randomUUID().toString(),
                    body = body
                )

                val data = hasil.getAsJsonObject("data")

                pesan = "Pesanan #${data.string("id")} berhasil dibuat. " +
                        "Status: ${data.string("status")}. " +
                        "Total: Rp${data.int("total_rupiah")}"

                nomorMeja = ""
                jumlahPorsi = mutableMapOf()

                muatRiwayat()
            } catch (e: Exception) {
                pesan = "Pesanan gagal: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MEMUAT RIWAYAT
    fun muatRiwayat() {
        val client = api ?: return

        viewModelScope.launch {
            loading = true

            try {
                val hasil = client.getPesanan()

                pesanan = hasil.arrayData().map { item ->
                    Pesanan(
                        id = item.string("id"),
                        nomor_meja = item.int("nomor_meja"),
                        status = item.string("status"),
                        dibuat_pada = item.string("dibuat_pada")
                    )
                }

                sebelumBerikutnya =
                    hasil.get("sebelum_berikutnya")
                        ?.takeUnless { it.isJsonNull }
                        ?.asString

                pesan = if (pesanan.isEmpty()) {
                    "Belum ada pesanan."
                } else {
                    "Riwayat berhasil dimuat."
                }

            } catch (e: Exception) {
                pesan = "Gagal memuat riwayat: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MEMUAT HALAMAN RIWAYAT BERIKUTNYA
    fun muatHalamanBerikutnya() {
        val client = api ?: return
        val cursor = sebelumBerikutnya ?: return

        viewModelScope.launch {
            loading = true

            try {
                val hasil = client.getPesanan(sebelum = cursor)

                val halamanBaru = hasil.arrayData().map { item ->
                    Pesanan(
                        id = item.string("id"),
                        nomor_meja = item.int("nomor_meja"),
                        status = item.string("status"),
                        dibuat_pada = item.string("dibuat_pada")
                    )
                }

                pesanan = (pesanan + halamanBaru).distinctBy { it.id }

                sebelumBerikutnya =
                    hasil.get("sebelum_berikutnya")
                        ?.takeUnless { it.isJsonNull }
                        ?.asString

                pesan = "Halaman berikutnya berhasil dimuat."
            } catch (e: Exception) {
                pesan = "Gagal memuat halaman: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MEMBUKA DETAIL PESANAN
    fun bukaDetail(id: String) {
        val client = api ?: return

        viewModelScope.launch {
            loading = true

            try {
                val hasil = client.getDetail(id)
                val data = hasil.getAsJsonObject("data")

                detail = Pesanan(
                    id = data.string("id"),
                    nomor_meja = data.int("nomor_meja"),
                    status = data.string("status"),
                    dibuat_pada = data.string("dibuat_pada"),
                    total_rupiah = data.int("total_rupiah"),

                    items = data.getAsJsonArray("items").map { element ->
                        val item = element.asJsonObject

                        DetailPesanan(
                            kode_makanan = item.string("kode_makanan"),
                            nama_makanan = item.string("nama_makanan"),
                            harga_satuan_rupiah = item.int("harga_satuan_rupiah"),
                            jumlah_porsi = item.int("jumlah_porsi"),
                            subtotal_rupiah = item.int("subtotal_rupiah")
                        )
                    }
                )

                pesan = "Detail pesanan berhasil dimuat."
            } catch (e: Exception) {
                pesan = "Gagal membuka detail: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MENGUBAH STATUS PESANAN
    fun ubahStatus(id: String, statusBaru: String) {
        val client = api ?: return

        val statusDiizinkan = when (detail?.status) {
            "baru" -> statusBaru == "diproses" ||
                    statusBaru == "dibatalkan"

            "diproses" -> statusBaru == "selesai"

            else -> false
        }

        if (!statusDiizinkan) {
            pesan = "Perubahan status tidak diizinkan."
            return
        }

        viewModelScope.launch {
            loading = true

            try {
                val body = JsonObject().apply {
                    addProperty("status", statusBaru)
                }

                val hasil = client.updateStatus(id, body)
                val data = hasil.getAsJsonObject("data")

                pesan = "Status pesanan berhasil diubah menjadi " +
                        data.string("status") + "."

                muatRiwayat()
                bukaDetail(id)

            } catch (e: Exception) {
                pesan = "Gagal mengubah status: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    // MENGHITUNG STATISTIK HARIAN
    fun hitungStatistik() {
        val client = api ?: return

        val tanggal = try {
            LocalDate.parse(tanggalStatistik)
        } catch (e: Exception) {
            pesan = "Format tanggal tidak valid."
            return
        }

        viewModelScope.launch {
            loading = true

            try {
                val semua = mutableListOf<JsonObject>()
                var cursor: String? = null

                // Ambil semua halaman untuk tanggal yang dipilih.
                do {
                    val hasil = client.getPesanan(
                        sebelum = cursor,
                        tanggalAwal = tanggal.toString(),
                        tanggalAkhir = tanggal.toString()
                    )

                    semua.addAll(hasil.arrayData())

                    cursor = hasil.get("sebelum_berikutnya")
                        ?.takeUnless { it.isJsonNull }
                        ?.asString

                } while (cursor != null)

                val zona = ZoneId.of("Asia/Jakarta")

                val dataTanggal = semua
                    .distinctBy { it.string("id") }
                    .filter { item ->
                        val waktu = item.string("dibuat_pada")

                        try {
                            OffsetDateTime.parse(waktu)
                                .atZoneSameInstant(zona)
                                .toLocalDate() == tanggal
                        } catch (e: Exception) {
                            false
                        }
                    }

                var totalSelesai = 0

                dataTanggal
                    .filter { it.string("status") == "selesai" }
                    .forEach { item ->

                        val id = item.string("id")
                        val detailHasil = client.getDetail(id)
                        val data = detailHasil.getAsJsonObject("data")

                        totalSelesai += data.int("total_rupiah")
                    }

                statistik = Statistik(
                    jumlahPesanan = dataTanggal.size,
                    baru = dataTanggal.count {
                        it.string("status") == "baru"
                    },
                    diproses = dataTanggal.count {
                        it.string("status") == "diproses"
                    },
                    selesai = dataTanggal.count {
                        it.string("status") == "selesai"
                    },
                    dibatalkan = dataTanggal.count {
                        it.string("status") == "dibatalkan"
                    },
                    totalSelesai = totalSelesai
                )

                pesan = "Statistik tanggal $tanggal berhasil dihitung."

            } catch (e: Exception) {
                pesan = "Statistik gagal dimuat lengkap: ${e.message}"
            } finally {
                loading = false
            }
        }
    }
}

// MEMBACA ARRAY JSON
private fun JsonObject.arrayData(): List<JsonObject> {
    return getAsJsonArray("data")
        ?.map { it.asJsonObject }
        ?: emptyList()
}

// MEMBACA STRING JSON
private fun JsonObject.string(key: String): String {
    return get(key)
        ?.takeUnless { it.isJsonNull }
        ?.asString
        ?: ""
}

// MEMBACA INTEGER JSON
private fun JsonObject.int(key: String): Int {
    return get(key)
        ?.takeUnless { it.isJsonNull }
        ?.asInt
        ?: 0
}
