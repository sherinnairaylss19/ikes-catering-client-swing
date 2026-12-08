# ikes-catering-client-swing

Client-tier aplikasi kasir (Point of Sales) **Ike's Catering**, usaha catering nasi box dan snack box di wilayah Indramayu Kota. Aplikasi desktop cross-platform berbasis Java Swing ini dikembangkan untuk Tugas Besar Pemrograman Berorientasi Objek dengan pendekatan **3-Tier Architecture Pattern** (client-tier, application-tier, data-tier), **Layered Architecture Pattern**, dan **realtime server** berbasis WebSocket.

> Kode dasar dimodifikasi dari repositori dosen pengampu: [fachrulpbm/realtime-client-tier-swing](https://github.com/fachrulpbm/realtime-client-tier-swing).

## Tim

| Nama | GitHub | Modul |
|---|---|---|
| Sherin Naira Yulisa (Ketua) | [@sherinnairaylss19](https://github.com/sherinnairaylss19) | Login, Manajemen Pengguna, Kategori Paket, Paket, Laporan, realtime |
| Juli | [@julihaw9](https://github.com/julihaw9) | Pelanggan, Promo, Pemesanan, Pembayaran, Status dan Riwayat Pesanan, Struk |

## Arsitektur

Aplikasi terdiri atas empat repository:

| Tier | Teknologi | Repository |
|---|---|---|
| Client-Tier | Java Swing (pola MVC) | [ikes-catering-client-swing](https://github.com/sherinnairaylss19/ikes-catering-client-swing) (repository ini) |
| Application-Tier | PHP Native (Service Layer dan DAO) | [ikes-catering-application-php](https://github.com/sherinnairaylss19/ikes-catering-application-php) |
| Data-Tier | MySQL, database `ikes_catering_pos` | [ikes-catering-data-tier](https://github.com/sherinnairaylss19/ikes-catering-data-tier) |
| Realtime Server | Node.js + ws (WebSocket) | [ikes-catering-realtime-server](https://github.com/sherinnairaylss19/ikes-catering-realtime-server) |

Alur data: client mengirim HTTP request ke application-tier, application-tier menyimpan data ke MySQL lalu memanggil `POST /notify` pada realtime server, dan realtime server menyiarkan perubahan ke semua client melalui WebSocket sehingga tampilan ter-update tanpa Refresh.

### Pembagian layer

- **Presentation Layer (MVC)** berada di repository ini:
  - `model`: representasi data
  - `view`: tampilan Swing (termasuk `view/tablemodel`)
  - `controller`: penghubung view, api, dan worker
  - `worker`: proses di background thread (SwingWorker)
  - `api`: komunikasi HTTP ke application-tier
  - `realtime`: koneksi WebSocket ke realtime server
- **Business Logic Layer** (`services`, `core/App`, `core/Controller`, `controllers`) dan **Data Access Layer** (`core/Model`, `models`, `config`) berada di repository application-tier.
- **Data Source Layer** (database engine MySQL) berada di repository data-tier.

## Fitur

- Login
- Manajemen Pengguna (tambah, ubah, hapus, pencarian)
- Kategori Paket dan Paket (CRUD)
- Pelanggan dan Promo (CRUD)
- Pemesanan, pembayaran, status pesanan, riwayat, dan cetak struk
- Laporan harian, per periode, dan per paket
- Pembaruan data realtime antar client melalui WebSocket
- Proses berat dijalankan dengan SwingWorker sehingga UI tidak freeze, dan layout menyesuaikan ukuran jendela

## Struktur proyek

```
src/
├── IkesCateringApp.java   # titik masuk aplikasi
├── api/                   # API client (HTTP)
├── controller/
├── model/
├── realtime/              # client WebSocket
├── view/
│   └── tablemodel/
└── worker/                # SwingWorker per modul
```

## Prasyarat

- JDK 11 atau lebih baru
- Library [Gson](https://github.com/google/gson) (`com.google.gson`) pada classpath
- XAMPP (Apache dan MySQL)
- Node.js dan npm

## Cara menjalankan

Jalankan secara berurutan:

1. **Data-tier.** Impor database dari repository data-tier (lihat README di sana), lalu pastikan `SELECT COUNT(*) FROM pesanan;` menghasilkan 500000.
2. **Application-tier.** Clone `ikes-catering-application-php` ke `C:\xampp\htdocs\`, lalu nyalakan **Apache** dan **MySQL** di XAMPP. Endpoint dasar:
   `http://localhost/ikes-catering-application-php/public`
3. **Realtime server.** Di folder `ikes-catering-realtime-server`:
   ```
   npm install
   npm start
   ```
   Server berjalan di `ws://localhost:3000`.
4. **Client-tier.** Clone repository ini, buka di IDE, tambahkan Gson ke classpath, lalu jalankan `src/IkesCateringApp.java`.

Untuk mencoba fitur realtime, jalankan dua instance aplikasi bersamaan, ubah data pada satu aplikasi, dan amati perubahan pada aplikasi yang lain.

## Referensi

Struktur dan kode dasar bersumber dari repositori dosen pengampu:

- [realtime-client-tier-swing](https://github.com/fachrulpbm/realtime-client-tier-swing)
- [realtime-application-tier-php](https://github.com/fachrulpbm/realtime-application-tier-php)
- [realtime-websocket-server](https://github.com/fachrulpbm/realtime-websocket-server)
- [data-tier-mysql](https://github.com/fachrulpbm/data-tier-mysql)