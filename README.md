# GerakYuk

Aplikasi Android untuk menyusun dan memantau jadwal olahraga mahasiswa.

GerakYuk membantu pengguna menyusun jadwal latihan, memasang pengingat, menandai latihan yang sudah selesai, dan memantau progres mingguan terhadap rekomendasi WHO, yaitu **150 menit aktivitas fisik per minggu**.

> Dibuat sebagai Tugas 1 mata kuliah Pemrograman Android (materi sesi 1–5).

---

## Daftar Isi

- [Fitur](#fitur)
- [Tech Stack](#tech-stack)
- [Persyaratan](#persyaratan)
- [Instalasi dan Menjalankan](#instalasi-dan-menjalankan)
- [Struktur Project](#struktur-project)
- [Alur Layar](#alur-layar)
- [Aturan Bisnis](#aturan-bisnis)
- [Integrasi dengan Aplikasi Lain](#integrasi-dengan-aplikasi-lain)
- [Deep Link](#deep-link)
- [Pengujian](#pengujian)
- [Penerapan Materi Kuliah](#penerapan-materi-kuliah)
- [Keterbatasan](#keterbatasan)
- [Referensi](#referensi)

---

## Fitur

**Jadwal latihan**
- Buat, ubah, dan hapus jadwal dari 8 jenis latihan: lari, jalan kaki, bersepeda, renang, gym, yoga, futsal, dan badminton.
- Atur tanggal, jam, durasi (15–120 menit), intensitas (ringan, sedang, berat), hari pengulangan, lokasi, dan catatan.
- Jadwal rutin otomatis dibuatkan jadwal berikutnya setelah ditandai selesai.

**Pemantauan**
- Progres mingguan berupa total menit latihan yang selesai, dibandingkan dengan target 150 menit.
- Estimasi kalori: `MET × faktor intensitas × berat badan (kg) × durasi (jam)`.
- Daftar jadwal dibagi ke tab **Akan datang**, **Selesai**, dan **Semua**.

**Pengingat dan berbagi**
- Pasang alarm di aplikasi Jam.
- Tambahkan acara ke Kalender.
- Cari lokasi latihan di aplikasi peta.
- Bagikan jadwal ke aplikasi lain.

**Interaksi**
- Ketuk dua kali ikon latihan di halaman detail untuk menandai selesai.
- Tekan lama item untuk memunculkan menu aksi (Selesai, Bagikan, Hapus).
- Tombol titik tiga di setiap item membuka popup menu.
- Isian form tetap ada saat layar diputar.

---

## Tech Stack

| Komponen | Versi |
|---|---|
| Bahasa | Java 11 |
| Android Gradle Plugin | 8.13.2 |
| Gradle | 8.13 (Kotlin DSL + version catalog) |
| compileSdk / targetSdk / minSdk | 36 / 34 / 26 |
| AndroidX AppCompat | 1.7.0 |
| Material Components | 1.12.0 (tema Material 3) |
| ConstraintLayout | 2.2.0 |
| RecyclerView | 1.3.2 |
| ViewPager2 | 1.1.0 |
| Pengujian | JUnit 4.13.2 |

---

## Persyaratan

- Android Studio (versi terbaru yang mendukung AGP 8.13)
- JDK 11 atau lebih baru (JDK bawaan Android Studio sudah cukup)
- Emulator atau perangkat Android 8.0 (API 26) ke atas

---

## Instalasi dan Menjalankan

1. Clone repository:
   ```bash
   git clone https://github.com/alan-nugraha/GerakYuk.git
   ```
2. Buka folder project di Android Studio, lalu tunggu Gradle Sync selesai.
3. Pilih emulator atau perangkat, lalu klik **Run ▶**.

Lewat command line:
```bash
./gradlew assembleDebug      # build APK debug
./gradlew installDebug       # pasang ke perangkat yang terhubung
```

---

## Struktur Project

```
app/src/main/
├── java/com/example/gerakyuk/
│   ├── Exercise.java                # Katalog 8 jenis latihan beserta nilai MET
│   ├── Schedule.java                # Model jadwal: kalori, jadwal berikutnya, format teks
│   ├── ScheduleRepository.java      # Penyimpanan jadwal, filter, dan progres mingguan
│   ├── MainActivity.java            # Halaman utama: drawer, tab, FAB, options menu
│   ├── ScheduleListFragment.java    # Daftar jadwal per tab, popup menu, contextual action bar
│   ├── ScheduleAdapter.java         # Adapter RecyclerView untuk item jadwal
│   ├── EditScheduleActivity.java    # Form tambah/ubah jadwal, date/time picker, deep link
│   ├── ExercisePickerActivity.java  # Katalog latihan, mengirim hasil pilihan ke form
│   ├── DetailActivity.java          # Detail jadwal, gesture, context menu
│   ├── AboutActivity.java           # Informasi aplikasi
│   ├── Intents.java                 # Implicit intent ke aplikasi lain
│   └── ScheduleActions.java         # Aksi bersama: selesai, bagikan, hapus
├── res/
│   ├── layout/                      # Tata letak layar dan item
│   ├── menu/                        # Options, context, popup, action mode, drawer
│   ├── drawable/                    # Ikon Material (vector) dan background
│   └── values/                      # strings, colors, dimens, styles, themes
└── AndroidManifest.xml

app/src/test/java/com/example/gerakyuk/
├── ExerciseTest.java
├── ScheduleTest.java
└── ScheduleRepositoryTest.java
```

---

## Alur Layar

```
MainActivity (drawer + tab + progres mingguan + FAB)
 ├─ FAB / drawer "Jadwal baru" ──► EditScheduleActivity ──► ExercisePickerActivity
 ├─ ketuk item ──► DetailActivity ──(Edit)──► EditScheduleActivity
 ├─ drawer ──► aplikasi peta, situs WHO, AboutActivity
 └─ options menu ──► dialog berat badan, hapus riwayat, Tentang

Link luar: gerakyuk://latihan/{id} ──► EditScheduleActivity (latihan langsung terpilih)
```

---

## Aturan Bisnis

| Aturan | Nilai |
|---|---|
| Field wajib | Latihan, tanggal, dan jam |
| Waktu jadwal baru | Tidak boleh di waktu yang sudah lewat |
| Durasi | 15–120 menit, kelipatan 5 |
| Berat badan | 30–200 kg, default 60 kg |
| Faktor intensitas | Ringan 0,8 · Sedang 1,0 · Berat 1,2 |
| Target mingguan | 150 menit dari jadwal yang **selesai**, dihitung Senin–Minggu |
| Jadwal rutin | Setelah ditandai selesai, dibuatkan satu jadwal berikutnya (tidak dobel walau ditandai ulang) |
| Alarm | Dipasang ulang hanya jika jadwal baru atau waktunya berubah |

---

## Integrasi dengan Aplikasi Lain

GerakYuk memakai implicit intent untuk membuka aplikasi lain. Sebelum membuka, aplikasi mengecek apakah ada aplikasi yang bisa menangani intent tersebut. Jika tidak ada, muncul pesan, bukan crash.

| Fitur | Intent |
|---|---|
| Pasang alarm | `AlarmClock.ACTION_SET_ALARM` (butuh izin `SET_ALARM`) |
| Tambah ke kalender | `Intent.ACTION_INSERT` + `CalendarContract.Events` |
| Cari lokasi | `Intent.ACTION_VIEW` dengan URI `geo:0,0?q=...` |
| Buka situs WHO | `Intent.ACTION_VIEW` dengan URL `https://` |
| Bagikan jadwal | `Intent.ACTION_SEND` + chooser |

Aplikasi tujuan dideklarasikan di `<queries>` pada `AndroidManifest.xml` agar terdeteksi di Android 11 ke atas.

---

## Deep Link

Form jadwal baru bisa dibuka dari luar aplikasi dengan latihan langsung terpilih:

```
gerakyuk://latihan/{id}
```

Nilai `id` yang tersedia: `lari`, `jalan`, `sepeda`, `renang`, `gym`, `yoga`, `futsal`, `badminton`.

Uji lewat ADB:
```bash
adb shell am start -a android.intent.action.VIEW -d "gerakyuk://latihan/renang"
```

---

## Pengujian

Logika utama (perhitungan kalori, jadwal berikutnya, repository, dan progres mingguan) diuji dengan unit test JUnit 4.

```bash
./gradlew testDebugUnitTest
```

Atau di Android Studio: klik kanan folder `app/src/test/java` → **Run Tests**.

| File test | Cakupan |
|---|---|
| `ScheduleTest` | Kalori per intensitas, jam selesai, jadwal berikutnya, teks hari ulang, konversi hari untuk alarm |
| `ScheduleRepositoryTest` | Simpan, ubah, hapus, filter, tandai selesai, progres mingguan, validasi berat badan |
| `ExerciseTest` | Katalog dan pencarian latihan |

---

## Penerapan Materi Kuliah

| Sesi | Materi | Penerapan |
|---|---|---|
| 1 | Arsitektur dan komponen aplikasi | 5 Activity + 1 Fragment, `AndroidManifest.xml`, resource terpisah dari kode |
| 2 | Android Studio, Gradle, Logcat | Project wizard *Empty Views Activity*, version catalog, `Log.d` di setiap Activity |
| 2 | Layout dan View | LinearLayout, ConstraintLayout (`item_schedule.xml`), ScrollView, View dibuat lewat kode Java (CheckBox hari) |
| 2 | Resource | strings, colors, dimens, styles, string-array, integer-array |
| 2 | Event klik | `android:onClick` di tombol Simpan, `setOnClickListener` di tombol lain |
| 3 | Activity dan Intent | Explicit intent + extras, `startActivityForResult`, implicit intent, intent-filter (deep link) |
| 3 | Navigasi | Back stack, Back vs Up (`parentActivityName`, `OnBackPressedCallback`) |
| 3 | Lifecycle dan state | Callback lifecycle dicatat di Logcat, `onSaveInstanceState` / `onRestoreInstanceState` |
| 4 | Testing dan debugging | Unit test JUnit 4, breakpoint, Log |
| 4 | Support library | AndroidX AppCompat, Material, RecyclerView, ViewPager2, `GestureDetectorCompat` |
| 5 | Input control | EditText, RadioGroup, CheckBox, Spinner, Switch, SeekBar, Date/Time picker |
| 5 | Menu dan dialog | Options menu, floating context menu, contextual action bar, popup menu, AlertDialog |
| 5 | Navigasi UI | Navigation drawer, Tab + ViewPager2, FAB |
| 5 | Gesture dan daftar | GestureDetector (ketuk dua kali), RecyclerView |

---

## Keterbatasan

- Data disimpan di memori dan hilang saat aplikasi ditutup, karena penyimpanan data (database) belum dibahas di sesi 1–5.
- `targetSdk` diset ke 34 agar tampilan tidak dipaksa *edge-to-edge* oleh Android 15.
- Fitur alarm, kalender, dan peta membutuhkan aplikasi terkait terpasang di perangkat.

**Rencana pengembangan:** penyimpanan permanen dengan Room/SQLite dan notifikasi pengingat internal.

---

## Referensi

- WHO – Physical Activity Fact Sheet (rekomendasi 150 menit per minggu)
- Compendium of Physical Activities (nilai MET)
- Dokumentasi resmi Android Developers
