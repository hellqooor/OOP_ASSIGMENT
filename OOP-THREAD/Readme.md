# Pokemon Manager — Java Swing, Thread & MariaDB

Aplikasi desktop berbasis Java Swing untuk mengelola data Pokémon dan statistiknya secara *real-time* menggunakan **MariaDB (JDBC)** dengan penerapan **CRUD**, **Transaction (`commit`/`rollback`)**, dan **Multithreading** agar tampilan GUI tetap responsif.

## Struktur Proyek

```
OOP-THREAD/
├── lib/
│   └── mariadb-java-client-4.0.0.jar
├── screenshots/
│   ├── Ready.png
│   ├── Add.png
│   ├── Updated.png
│   └── Deleted.png
├── sql/
│   └── schema.sql
├── src/
│   ├── Connector.java
│   ├── Pokemon.java
│   ├── PokemonDAO.java
│   ├── PokemonFrame.java
│   └── Main.java
└── README.md
```

> **Catatan:** Jika Anda mengganti nama file `PokemonDAO.java` (misalnya menjadi `PokemonCRUD.java`), sesuaikan nama file pada struktur di atas.

## Fitur & Konsep yang Diterapkan

1. **Koneksi Database (`Connector.java`)**

   * Menghubungkan aplikasi Java ke server MariaDB lokal (`jdbc:mariadb://127.0.0.1:3306/pokemon`) menggunakan driver `mariadb-java-client-4.0.0.jar`.

2. **Model Data (`Pokemon.java`)**

   * Merepresentasikan satu baris data hasil `JOIN` antara tabel `pokemon` dan `statistik`.

3. **Data Access Object / DAO (`PokemonDAO.java`)**

   * Memisahkan logika SQL dari tampilan GUI.
   * Menggunakan **`PreparedStatement`** untuk seluruh query CRUD (`INSERT`, `SELECT`, `UPDATE`, `DELETE`) agar aman dari error karakter dan *SQL injection*.
   * Membaca hasil query menggunakan **`ResultSet`**.
   * Menggunakan **Database Transaction** (`setAutoCommit(false)`, `commit()`, dan `rollback()`) pada setiap perubahan data yang melibatkan tabel `pokemon` dan `statistik`.

4. **GUI Swing & Multithreading (`PokemonFrame.java`)**

   * Mengikuti alur: **klik tombol → nonaktifkan tombol & ubah label status (`Saving...`/`Updating...`/`Deleting...`) → jalankan query di background thread (`new Thread(...)`) → perbarui tabel & aktifkan tombol kembali lewat `SwingUtilities.invokeLater(...)`**.
   * Dilengkapi validasi input form serta jeda singkat `Thread.sleep(1000)` agar status proses *thread* terlihat jelas saat dijalankan.

## Persiapan Database MariaDB

1. Pastikan layanan MariaDB sudah berjalan.
2. Impor skema dan data awal dari `sql/schema.sql`:

   ```bash
   mariadb < sql/schema.sql
   ```

3. Buat user database sesuai konfigurasi di `src/Connector.java`:

   ```bash
   mariadb -e "CREATE USER IF NOT EXISTS 'oop_user'@'localhost' IDENTIFIED BY 'password123'; GRANT ALL PRIVILEGES ON pokemon.* TO 'oop_user'@'localhost'; CREATE USER IF NOT EXISTS 'oop_user'@'127.0.0.1' IDENTIFIED BY 'password123'; GRANT ALL PRIVILEGES ON pokemon.* TO 'oop_user'@'127.0.0.1'; FLUSH PRIVILEGES;"
   ```

## Cara Menjalankan di VS Code

1. Buka folder `OOP-THREAD` di VS Code (pastikan **Extension Pack for Java** sudah terpasang).
2. Pastikan `lib/mariadb-java-client-4.0.0.jar` sudah terdaftar di panel **Java Projects → Referenced Libraries**.
3. Buka `src/Main.java`, lalu klik tombol **Run** di atas method `main`.

## Screenshot Hasil Pengujian

### 1. Tampilan Awal (`Ready`)
![Tampilan Awal](screenshots/Ready.png)

### 2. Create (`Add` / `Saved!`)
![Create Data](screenshots/Add.png)

### 3. Update (`Updated!`)
![Update Data](screenshots/Updated.png)

### 4. Delete (`Deleted!`)
![Delete Data](screenshots/Deleted.png)

### Pengujian Transaction Rollback (Opsional)

Untuk menguji `rollback()`, masukkan nilai **Level** di luar rentang `1–100` (misalnya `150`) lalu klik **Save**. Database akan menolak karena melanggar constraint `CHECK`, transaksi dibatalkan otomatis, dan label status akan menampilkan pesan `Error: ...` tanpa memasukkan data setengah jadi ke tabel.