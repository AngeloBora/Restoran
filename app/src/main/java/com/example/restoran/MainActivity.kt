
package com.example.restoran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restoran.ui.theme.RestoranTheme
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// WARNA APLIKASI
private val Latar = Color(0xFFF7F5F3)
private val Putih = Color(0xFFFFFFFF)
private val Ungu = Color(0xFF69558A)
private val UnguMuda = Color(0xFFF1ECF7)
private val Teks = Color(0xFF29272D)
private val TeksSekunder = Color(0xFF66616B)

// MAIN ACTIVITY
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RestoranTheme {
                AplikasiRestoran()
            }
        }
    }
}

// APLIKASI UTAMA
@Composable
fun AplikasiRestoran(vm: RestaurantViewModel = viewModel()) {
    var halaman by remember { mutableStateOf("Riwayat") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Latar,
        topBar = {
            TopAppBarRestoran(
                sudahLogin = vm.sudahLogin,
                onLogout = {
                    vm.logout()
                    halaman = "Menu"
                }
            )
        },
        bottomBar = {
            if (vm.sudahLogin) {
                NavigationBar(
                    containerColor = UnguMuda,
                    contentColor = Ungu,
                    tonalElevation = 3.dp
                ) {
                    val navigasi = listOf(
                        Triple("Menu", "🍽", "Menu"),
                        Triple("Pesanan", "🛒", "Pesan"),
                        Triple("Riwayat", "▤", "Riwayat"),
                        Triple("Statistik", "▥", "Statistik")
                    )

                    navigasi.forEach { (nama, ikon, label) ->
                        NavigationBarItem(
                            selected = halaman == nama,
                            onClick = {
                                halaman = nama
                                when (nama) {
                                    "Menu" -> vm.muatMenu()
                                    "Riwayat" -> vm.muatRiwayat()
                                }
                            },
                            icon = { Text(ikon) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Ungu,
                                selectedTextColor = Ungu,
                                indicatorColor = Color(0xFFE4D9F2),
                                unselectedIconColor = TeksSekunder,
                                unselectedTextColor = TeksSekunder
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (!vm.sudahLogin) {
                HalamanLogin(vm)
            } else {
                if (vm.pesan.isNotBlank()) {
                    Text(
                        text = vm.pesan,
                        color = TeksSekunder,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(6.dp))
                }

                if (vm.loading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Ungu,
                        trackColor = Color(0xFFE5DFEA)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                when (halaman) {
                    "Menu" -> HalamanMenu(vm)
                    "Pesanan" -> HalamanPesanan(vm)
                    "Riwayat" -> HalamanRiwayat(vm)
                    "Statistik" -> HalamanStatistik(vm)
                }
            }
        }
    }
}

// HEADER APLIKASI
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarRestoran(
    sudahLogin: Boolean,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    "Restoran",
                    color = Teks,
                    fontWeight = FontWeight.Bold
                )

                if (sudahLogin) {
                    Text(
                        "Pelayan",
                        color = TeksSekunder,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        },
        actions = {
            if (sudahLogin) {
                TextButton(onClick = onLogout) {
                    Text(
                        "Keluar",
                        color = Ungu,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Putih
        )
    )
}

// HALAMAN LOGIN
@Composable
fun HalamanLogin(vm: RestaurantViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Text(
            "Selamat Datang",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Teks
        )

        Text(
            "Silakan masuk menggunakan akun pelayan.",
            color = TeksSekunder
        )

        OutlinedTextField(
            value = vm.username,
            onValueChange = { vm.username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = warnaInput()
        )

        OutlinedTextField(
            value = vm.password,
            onValueChange = { vm.password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp),
            colors = warnaInput()
        )

        Button(
            onClick = { vm.login() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !vm.loading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ungu
            )
        ) {
            Text(
                "Masuk",
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// HALAMAN MENU
@Composable
fun HalamanMenu(vm: RestaurantViewModel) {
    Column(Modifier.fillMaxSize()) {
        JudulHalaman(
            "Daftar Menu",
            "${vm.menu.size} menu tersedia"
        )

        Spacer(Modifier.height(12.dp))

        if (vm.menu.isEmpty()) {
            EmptyState("Belum ada data menu.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(vm.menu) { makanan ->
                    CardMenu {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IkonBulat("🍜")
                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    makanan.nama_makanan,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Teks
                                )

                                Text(
                                    "Kode: ${makanan.kode_makanan}",
                                    color = TeksSekunder,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text(
                                rupiah(makanan.harga_rupiah),
                                color = Ungu,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// HALAMAN PESANAN
@Composable
fun HalamanPesanan(vm: RestaurantViewModel) {
    Column(Modifier.fillMaxSize()) {
        JudulHalaman(
            "Buat Pesanan",
            "Pilih meja dan masukkan jumlah makanan."
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.nomorMeja,
            onValueChange = { value ->
                if (value.all(Char::isDigit)) {
                    vm.nomorMeja = value
                }
            },
            label = { Text("Nomor Meja") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = warnaInput()
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Pilih makanan",
            fontWeight = FontWeight.SemiBold,
            color = Teks
        )

        Spacer(Modifier.height(8.dp))

        if (vm.menu.isEmpty()) {
            EmptyState("Menu belum tersedia. Muat ulang halaman Menu.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(vm.menu) { makanan ->
                    CardMenu {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    makanan.nama_makanan,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Teks
                                )

                                Text(
                                    rupiah(makanan.harga_rupiah),
                                    color = Ungu
                                )
                            }

                            OutlinedTextField(
                                value = vm.jumlahPorsi[makanan.kode_makanan] ?: "",
                                onValueChange = {
                                    vm.ubahJumlah(makanan.kode_makanan, it)
                                },
                                label = { Text("Porsi") },
                                modifier = Modifier.width(112.dp),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = warnaInput()
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { vm.buatPesanan() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !vm.loading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ungu
            )
        ) {
            Text(
                "Kirim Pesanan",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// HALAMAN RIWAYAT PESANAN
@Composable
fun HalamanRiwayat(vm: RestaurantViewModel) {
    var pencarian by remember { mutableStateOf("") }

    val daftarPesanan = vm.pesanan.filter { itemPesanan ->
        itemPesanan.id.contains(
            pencarian.trim(),
            ignoreCase = true
        ) || itemPesanan.nomor_meja.toString().contains(
            pencarian.trim()
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Riwayat Pesanan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Teks
                )

                Text(
                    "${vm.pesanan.size} pesanan dimuat",
                    color = TeksSekunder,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            TextButton(onClick = { vm.muatRiwayat() }) {
                Text(
                    "↻",
                    color = Ungu,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = pencarian,
            onValueChange = { pencarian = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Buka langsung ID Pesanan / meja")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = warnaInput()
        )

        Spacer(Modifier.height(12.dp))

        if (daftarPesanan.isEmpty()) {
            EmptyState(
                if (vm.pesanan.isEmpty()) {
                    "Belum ada riwayat pesanan."
                } else {
                    "Pesanan tidak ditemukan."
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(
                    daftarPesanan,
                    key = { it.id }
                ) { itemPesanan ->
                    CardMenu {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Pesanan #${itemPesanan.id} · Meja ${itemPesanan.nomor_meja}",
                                    fontWeight = FontWeight.Bold,
                                    color = Teks
                                )

                                Spacer(Modifier.height(3.dp))

                                Text(
                                    formatWaktu(itemPesanan.dibuat_pada),
                                    color = TeksSekunder,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                TextButton(
                                    onClick = {
                                        vm.bukaDetail(itemPesanan.id)
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        "Lihat detail",
                                        color = Ungu
                                    )
                                }
                            }

                            Spacer(Modifier.width(6.dp))

                            StatusPesanan(itemPesanan.status)
                        }
                    }
                }
            }
        }

        // DETAIL PESANAN
        vm.detail?.let { data ->
            Spacer(Modifier.height(8.dp))

            CardMenu {
                Column(
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "Detail Pesanan #${data.id}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Teks
                    )

                    Text(
                        "Meja: ${data.nomor_meja} · ${data.status.uppercase()}",
                        color = TeksSekunder
                    )

                    data.items.forEach { item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${item.nama_makanan} x ${item.jumlah_porsi}",
                                color = Teks
                            )

                            Text(
                                rupiah(item.subtotal_rupiah),
                                color = Teks
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Total",
                            fontWeight = FontWeight.Bold,
                            color = Teks
                        )

                        Text(
                            rupiah(data.total_rupiah),
                            fontWeight = FontWeight.Bold,
                            color = Ungu
                        )
                    }

                    when (data.status.lowercase()) {
                        "baru" -> Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    vm.ubahStatus(data.id, "diproses")
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Ungu
                                )
                            ) {
                                Text("Proses")
                            }

                            OutlinedButton(
                                onClick = {
                                    vm.ubahStatus(data.id, "dibatalkan")
                                }
                            ) {
                                Text("Batalkan", color = Teks)
                            }
                        }

                        "diproses" -> Button(
                            onClick = {
                                vm.ubahStatus(data.id, "selesai")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ungu
                            )
                        ) {
                            Text("Selesaikan")
                        }
                    }
                }
            }
        }
    }
}

// HALAMAN STATISTIK
@Composable
fun HalamanStatistik(vm: RestaurantViewModel) {
    Column(Modifier.fillMaxSize()) {
        JudulHalaman(
            "Statistik Harian",
            "Ringkasan pesanan berdasarkan tanggal."
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = vm.tanggalStatistik,
            onValueChange = {
                vm.tanggalStatistik = it
            },
            label = { Text("Tanggal (YYYY-MM-DD)") },
            placeholder = { Text("2026-12-17") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = warnaInput()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { vm.hitungStatistik() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !vm.loading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ungu
            )
        ) {
            Text(
                "Tampilkan Statistik",
                color = Color.White
            )
        }

        Spacer(Modifier.height(16.dp))

        CardMenu {
            Column(
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Text(
                    "Ringkasan Pesanan",
                    fontWeight = FontWeight.Bold,
                    color = Teks
                )

                StatistikBaris(
                    "Jumlah Pesanan",
                    vm.statistik.jumlahPesanan.toString(),
                    Ungu
                )

                StatistikBaris(
                    "Baru",
                    vm.statistik.baru.toString(),
                    Color(0xFF3979A8)
                )

                StatistikBaris(
                    "Diproses",
                    vm.statistik.diproses.toString(),
                    Color(0xFFB17A2F)
                )

                StatistikBaris(
                    "Selesai",
                    vm.statistik.selesai.toString(),
                    Color(0xFF438653)
                )

                StatistikBaris(
                    "Dibatalkan",
                    vm.statistik.dibatalkan.toString(),
                    Color(0xFFB34F5C)
                )

                HorizontalDivider()

                Text(
                    "Nilai Pesanan Selesai",
                    color = TeksSekunder
                )

                Text(
                    rupiah(vm.statistik.totalSelesai),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ungu,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// WARNA STATUS PESANAN
@Composable
fun StatusPesanan(status: String) {
    val (label, latarStatus, warnaTeks) = when (status.lowercase()) {
        "baru" -> Triple(
            "BARU",
            Color(0xFFE5F2FC),
            Color(0xFF28618F)
        )

        "diproses" -> Triple(
            "DIPROSES",
            Color(0xFFFFF1D9),
            Color(0xFF98601B)
        )

        "selesai" -> Triple(
            "SELESAI",
            Color(0xFFE5F3E8),
            Color(0xFF39734A)
        )

        "dibatalkan" -> Triple(
            "DIBATALKAN",
            Color(0xFFFCE8EB),
            Color(0xFFAB4654)
        )

        else -> Triple(
            status.uppercase(),
            Color(0xFFEDE9F1),
            Ungu
        )
    }

    Box(
        modifier = Modifier
            .background(
                latarStatus,
                RoundedCornerShape(8.dp)
            )
            .padding(
                horizontal = 10.dp,
                vertical = 7.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = warnaTeks,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

// BARIS STATISTIK
@Composable
fun StatistikBaris(
    judul: String,
    nilai: String,
    warna: Color
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .background(warna, CircleShape)
        )

        Spacer(Modifier.width(10.dp))

        Text(
            judul,
            modifier = Modifier.weight(1f),
            color = Teks
        )

        Text(
            nilai,
            fontWeight = FontWeight.Bold,
            color = Teks
        )
    }
}

// JUDUL HALAMAN
@Composable
fun JudulHalaman(
    judul: String,
    keterangan: String
) {
    Text(
        judul,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = Teks
    )

    Text(
        keterangan,
        color = TeksSekunder,
        style = MaterialTheme.typography.bodySmall
    )
}

// KARTU MENU
@Composable
fun CardMenu(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Putih
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            content = content
        )
    }
}

// IKON BULAT
@Composable
fun IkonBulat(ikon: String) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(UnguMuda, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            ikon,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

// TAMPILAN DATA KOSONG
@Composable
fun EmptyState(teks: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            teks,
            color = TeksSekunder
        )
    }
}

// WARNA INPUT AGAR TULISAN TERLIHAT JELAS
@Composable
private fun warnaInput() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Teks,
    unfocusedTextColor = Teks,
    disabledTextColor = TeksSekunder,
    focusedLabelColor = Ungu,
    unfocusedLabelColor = TeksSekunder,
    focusedPlaceholderColor = TeksSekunder,
    unfocusedPlaceholderColor = TeksSekunder,
    cursorColor = Ungu,
    focusedBorderColor = Ungu,
    unfocusedBorderColor = Color(0xFF88838C),
    focusedContainerColor = Putih,
    unfocusedContainerColor = Putih
)

// FORMAT RUPIAH
fun rupiah(nilai: Int): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    format.maximumFractionDigits = 0

    return format.format(nilai)
}

// FORMAT WAKTU INDONESIA
fun formatWaktu(waktu: String): String {
    return try {
        val instant = Instant.parse(waktu)

        val zonaIndonesia = instant.atZone(
            ZoneId.of("Asia/Jakarta")
        )

        val formatter = DateTimeFormatter.ofPattern(
            "dd MMM yyyy, HH:mm",
            Locale("id", "ID")
        )

        zonaIndonesia.format(formatter) + " WIB"

    } catch (_: Exception) {
        try {
            val tanggal = java.time.OffsetDateTime.parse(waktu)

            val formatter = DateTimeFormatter.ofPattern(
                "dd MMM yyyy, HH:mm",
                Locale("id", "ID")
            )

            tanggal.atZoneSameInstant(
                ZoneId.of("Asia/Jakarta")
            ).format(formatter) + " WIB"

        } catch (_: Exception) {
            waktu
        }
    }
}
