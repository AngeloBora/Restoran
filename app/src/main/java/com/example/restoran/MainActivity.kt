
package com.example.restoran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restoran.ui.theme.RestoranTheme
import java.text.NumberFormat
import java.util.Locale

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

@Composable
fun AplikasiRestoran(vm: RestaurantViewModel = viewModel()) {
    var halaman by remember { mutableStateOf("Menu") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBarRestoran(
                sudahLogin = vm.sudahLogin,
                onLogout = { vm.logout() }
            )
        },
        bottomBar = {
            if (vm.sudahLogin) {
                NavigationBar {
                    listOf("Menu", "Pesanan", "Riwayat", "Statistik")
                        .forEach { nama ->
                            NavigationBarItem(
                                selected = halaman == nama,
                                onClick = {
                                    halaman = nama
                                    when (nama) {
                                        "Menu" -> vm.muatMenu()
                                        "Riwayat" -> vm.muatRiwayat()
                                    }
                                },
                                icon = {},
                                label = { Text(nama) }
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
                .padding(16.dp)
        ) {
            if (!vm.sudahLogin) {
                HalamanLogin(vm)
            } else {
                if (vm.pesan.isNotBlank()) {
                    Text(
                        text = vm.pesan,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (vm.loading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarRestoran(
    sudahLogin: Boolean,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Text("Restoran")
        },
        actions = {
            if (sudahLogin) {
                TextButton(onClick = onLogout) {
                    Text("Logout")
                }
            }
        }
    )
}

@Composable
fun HalamanLogin(vm: RestaurantViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Login Pelayan",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Masukkan akun uji yang diberikan dosen.")

        OutlinedTextField(
            value = vm.username,
            onValueChange = { vm.username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = vm.password,
            onValueChange = { vm.password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = { vm.login() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !vm.loading
        ) {
            Text("Login")
        }

        if (vm.pesan.isNotBlank()) {
            Text(vm.pesan)
        }
    }
}

@Composable
fun HalamanMenu(vm: RestaurantViewModel) {
    Text(
        "Daftar Menu",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(Modifier.height(8.dp))

    if (vm.menu.isEmpty()) {
        Text("Belum ada data menu.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vm.menu) { makanan ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            makanan.nama_makanan,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Kode: ${makanan.kode_makanan}")
                        Text(rupiah(makanan.harga_rupiah))
                    }
                }
            }
        }
    }
}

@Composable
fun HalamanPesanan(vm: RestaurantViewModel) {
    Text(
        "Buat Pesanan",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(Modifier.height(8.dp))

    OutlinedTextField(
        value = vm.nomorMeja,
        onValueChange = {
            if (it.all(Char::isDigit)) vm.nomorMeja = it
        },
        label = { Text("Nomor Meja") },
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(12.dp))

    Text(
        "Pilih makanan dan jumlah porsi:",
        style = MaterialTheme.typography.titleMedium
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 350.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(vm.menu) { makanan ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(
                        makanan.nama_makanan,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(rupiah(makanan.harga_rupiah))

                    OutlinedTextField(
                        value = vm.jumlahPorsi[makanan.kode_makanan] ?: "",
                        onValueChange = {
                            vm.ubahJumlah(makanan.kode_makanan, it)
                        },
                        label = { Text("Jumlah porsi") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }
    }

    Button(
        onClick = { vm.buatPesanan() },
        modifier = Modifier.fillMaxWidth(),
        enabled = !vm.loading
    ) {
        Text("Kirim Pesanan")
    }
}

@Composable
fun HalamanRiwayat(vm: RestaurantViewModel) {
    Text(
        "Riwayat Pesanan",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(Modifier.height(8.dp))

    OutlinedButton(
        onClick = { vm.muatRiwayat() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Muat Ulang")
    }

    if (vm.pesanan.isEmpty()) {
        Text("Belum ada riwayat pesanan.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(vm.pesanan) { pesanan ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Pesanan #${pesanan.id}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Meja: ${pesanan.nomor_meja}")
                        Text("Status: ${pesanan.status}")
                        Text("Waktu: ${pesanan.dibuat_pada}")

                        TextButton(
                            onClick = { vm.bukaDetail(pesanan.id) }
                        ) {
                            Text("Lihat Detail")
                        }
                    }
                }
            }
        }
    }

    vm.detail?.let { data ->
        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        Text(
            "Detail Pesanan #${data.id}",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Meja: ${data.nomor_meja}")
        Text("Status: ${data.status}")

        data.items.forEach { item ->
            Text(
                "${item.nama_makanan} x ${item.jumlah_porsi} = " +
                        rupiah(item.subtotal_rupiah)
            )
        }

        Text(
            "Total: ${rupiah(data.total_rupiah)}",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(8.dp))

        when (data.status) {
            "baru" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            vm.ubahStatus(data.id, "diproses")
                        }
                    ) {
                        Text("Proses")
                    }

                    OutlinedButton(
                        onClick = {
                            vm.ubahStatus(data.id, "dibatalkan")
                        }
                    ) {
                        Text("Batalkan")
                    }
                }
            }

            "diproses" -> {
                Button(
                    onClick = {
                        vm.ubahStatus(data.id, "selesai")
                    }
                ) {
                    Text("Selesaikan")
                }
            }
        }
    }
}

@Composable
fun HalamanStatistik(vm: RestaurantViewModel) {
    Text(
        "Statistik Harian",
        style = MaterialTheme.typography.headlineSmall
    )

    Spacer(Modifier.height(12.dp))

    OutlinedTextField(
        value = vm.tanggalStatistik,
        onValueChange = { vm.tanggalStatistik = it },
        label = { Text("Tanggal (YYYY-MM-DD)") },
        placeholder = { Text("2026-12-16") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    Spacer(Modifier.height(8.dp))

    Button(
        onClick = { vm.hitungStatistik() },
        modifier = Modifier.fillMaxWidth(),
        enabled = !vm.loading
    ) {
        Text("Tampilkan Statistik")
    }

    Spacer(Modifier.height(16.dp))

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Jumlah Pesanan: ${vm.statistik.jumlahPesanan}")
            Text("Baru: ${vm.statistik.baru}")
            Text("Diproses: ${vm.statistik.diproses}")
            Text("Selesai: ${vm.statistik.selesai}")
            Text("Dibatalkan: ${vm.statistik.dibatalkan}")

            HorizontalDivider()

            Text(
                "Nilai Pesanan Selesai: " +
                        rupiah(vm.statistik.totalSelesai),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

fun rupiah(nilai: Int): String {
    val format = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )
    format.maximumFractionDigits = 0
    return format.format(nilai)
}
