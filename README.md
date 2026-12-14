# BAIApp — Aplikasi Android Assessment Kesehatan Mental (GAD-7 & HADS)

**BAIApp** adalah aplikasi Android (Kotlin) yang terintegrasi secara menyeluruh dengan backend **FastAPI Mental Health Assessment** untuk mendukung proses registrasi, autentikasi berbasis peran (`psychiatrist` dan `patient`), pelaksanaan assessment **GAD-7** dan **HADS** secara bertahap, peninjauan hasil per sesi maupun riwayat per pengguna, serta pemantauan jumlah pasien per psikolog/psikiater.

---

## Fitur Utama

1. **Autentikasi & Manajemen Sesi (`SignUpActivity`, `LoginActivity`, `SessionManager`)**
   - Registrasi akun baru untuk peran `patient` (tanpa `admin_code`) maupun `psychiatrist` (dengan `admin_code`).
   - Login dengan `username` & `password`, menyimpan JWT `access_token`, `user_id`, `role_id`, `username`, dan `role_name` ke `SharedPreferences`.
   - Interceptor OkHttp otomatis menyisipkan header `Authorization: Bearer <token>` pada setiap request API.
   - Routing otomatis berdasarkan role:
     - `psychiatrist` (`role_id = 1`) → `BaseAdminActivity`
     - `patient` (`role_id = 2`) → `BaseUserActivity`

2. **Alur Assessment Step-by-Step (`AssessmentContainerFragment`)**
   - **Step 1 — Patient Info (`PatientInfoFragment`)**: Input nama pasien, tanggal lahir (`YYYY-MM-DD` dengan dukungan `DatePickerDialog`), jenis kelamin (`male`/`female`), dan nomor kontak untuk memulai sesi (`session_id`).
   - **Step 2 — GAD-7 (`Gad7Fragment` & `Gad7Adapter`)**: Memuat 7 pertanyaan GAD-7 dari backend, validasi kelengkapan seluruh 7 jawaban (`0–3`), dan submit skor GAD-7.
   - **Step 3 — HADS (`HadsFragment` & `HadsAdapter`)**: Memuat 14 pertanyaan HADS dari backend yang dipisahkan ke dalam tab **Anxiety (7 item)** dan **Depression (7 item)** dengan penyimpanan jawaban lintas tab serta indikator progres real-time (`X/14`), lalu submit skor HADS.
   - **Step 4 — Session Result (`SessionResultFragment`)**: Menampilkan ringkasan skor & interpretasi GAD-7 serta HADS (total, anxiety, depression) langsung dari backend setelah sesi selesai, dengan tombol `"Mulai Sesi Baru"`.

3. **Dashboard Psikolog & Riwayat Hasil (`HomeFragment`, `ResultFragment`, `BaseAdminActivity`)**
   - **Home (`HomeFragment`)**: Menampilkan total pasien untuk psikolog yang login, total sesi assessment, daftar hasil sesi terbaru (`Latest Patient Results`), dan daftar seluruh psikolog/psikiater beserta jumlah pasiennya (`Psychologists & Patient Counts`).
   - **Info / History (`ResultFragment`)**: Menampilkan daftar seluruh hasil sesi milik user (atau *empty state* jika belum ada riwayat).
   - **Profile (`BaseAdminActivity`)**: Menampilkan informasi akun aktif (`username`, `user_id`, `role`) dan tombol `Logout`.

---

## Integrasi Endpoint FastAPI (10/10 Terintegrasi)

Base URL emulator Android: `http://10.0.2.2:8000/` (terhubung ke `http://127.0.0.1:8000` di host).

| No | Method | Endpoint | Integrasi Android |
|---|---|---|---|
| 1 | `POST` | `/auth/register` | `ApiService.postRegister` → `SignUpActivity` |
| 2 | `POST` | `/auth/login` | `ApiService.postLogin` → `LoginActivity` |
| 3 | `POST` | `/assessment/start` | `ApiService.startSession` → `PatientInfoFragment` |
| 4 | `GET` | `/bai/questions` | `ApiService.getQuestions(questionTypeId = null)` → `QuestionsViewModel` |
| 5 | `GET` | `/bai/questions?question_type_id=1` | `ApiService.getQuestions(1)` → `Gad7Fragment` |
| 6 | `GET` | `/bai/questions?question_type_id=2` | `ApiService.getQuestions(2)` → `HadsFragment` |
| 7 | `POST` | `/assessment/submit/gad7` | `ApiService.postGad7` → `Gad7Fragment` |
| 8 | `POST` | `/assessment/submit/hads` | `ApiService.postHads` → `HadsFragment` |
| 9 | `GET` | `/assessment/result/{session_id}` | `ApiService.getSessionResult` → `SessionResultFragment` |
| 10 | `GET` | `/assessment/result/user/{user_id}` | `ApiService.getUserResults` → `HomeFragment` & `ResultFragment` |
| 11 | `GET` | `/general/psychologists/patient-counts` | `ApiService.getPsychologistPatientCounts` → `HomeFragment` |

> **Catatan:** Endpoint `/bai/questions` digunakan baik tanpa parameter maupun dengan query `question_type_id` (`1` untuk GAD-7, `2` untuk HADS), sehingga mencakup seluruh 10 endpoint pada dokumentasi FastAPI.

---

## Tech Stack

- **Bahasa & SDK**: Kotlin (`2.3.0`), Android Gradle Plugin (`9.5.3`), `minSdk 26`, `targetSdk 36`, `compileSdk 36`
- **Arsitektur UI**: ViewBinding, MVVM (`ViewModel` + `LiveData`), AndroidX Navigation (`NavHostFragment`), `NestedScrollView`, `RecyclerView`, `TabLayout`, Material Components (`1.13.0`)
- **Networking**: Retrofit (`3.0.0`), Gson Converter (`3.0.0`), OkHttp (`5.3.2`) + `HttpLoggingInterceptor`
- **Penyimpanan Lokal**: `SharedPreferences` via `SessionManager`

---

## Struktur Direktori Utama

```text
app/src/main/java/com/project/bai_app/
├── di/
│   ├── api/
│   │   ├── ApiClient.kt            # Konfigurasi Retrofit, Base URL (10.0.2.2:8000), & Bearer Interceptor
│   │   └── ApiService.kt           # Definisi seluruh endpoint FastAPI
│   ├── injection/
│   │   └── Injection.kt            # Provider MainRepository
│   └── model/
│       ├── gad7/                   # GadRequest, GadResponse
│       ├── general/                # PsychologistPatientCount
│       ├── hads/                   # HadsRequest, HadsResponse
│       ├── login/                  # LoginRequest, LoginResponse
│       ├── questions/              # QuestionsResponseItem
│       ├── repo/                   # MainRepository
│       ├── result/                 # SessionResultResponse, UserSessionResultsResponse
│       ├── session/                # SessionRequest, SessionResponse, Patient
│       └── signup/                 # SignupRequest, SignupResponse
├── ui/
│   ├── adminPage/
│   │   ├── BaseAdminActivity.kt    # Host navigasi bottom bar & dialog profil/logout
│   │   └── home/                   # HomeFragment, HomeViewModel, PsychologistCountAdapter
│   ├── form/                       # AssessmentContainerFragment, AssessmentViewModel
│   ├── gad7/                       # Gad7Fragment, Gad7Adapter
│   ├── hads/                       # HadsFragment, HadsAdapter
│   ├── login/                      # LoginActivity, LoginViewModel
│   ├── patient/                    # PatientInfoFragment
│   ├── result/                     # SessionResultFragment, ResultFragment, SessionResultAdapter, ResultViewModel
│   ├── signup/                     # SignUpActivity, SignUpViewModel
│   └── userPage/                   # BaseUserActivity (portal role patient)
└── utils/
    ├── Helper.kt                   # Validasi input & parsing error JSON FastAPI
    └── SessionManager.kt           # Penyimpanan token & profil sesi login
```

---

## Alur Menjalankan Aplikasi (End-to-End)

### 1. Jalankan Backend FastAPI & Database
Pastikan MariaDB berjalan (port `3307`) dan server FastAPI aktif pada `127.0.0.1:8000`:

```bash
cd /Users/yoganatadisastro/dev/Project/BE/FastAPI
./venv/bin/uvicorn main:app --host 127.0.0.1 --port 8000
```

Verifikasi OpenAPI tersedia di `http://127.0.0.1:8000/openapi.json`.

### 2. Build & Jalankan Aplikasi Android
Gunakan Android Emulator (karena `ApiClient.kt` mengarah ke `http://10.0.2.2:8000/`):

```bash
cd /Users/yoganatadisastro/AndroidStudioProjects/BAIApp
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.project.bai_app/.ui.login.LoginActivity
```

> **Catatan Perangkat Fisik:** Jika dijalankan di perangkat Android fisik (bukan emulator), sesuaikan `.baseUrl(...)` pada `ApiClient.kt` ke alamat IP LAN mesin host yang menjalankan FastAPI.

---

## Alur Assessment Lengkap

```text
[1] SignUpActivity        (POST /auth/register)
        ↓
[2] LoginActivity         (POST /auth/login)
        ↓ role == psychiatrist
[3] HomeFragment          (GET /general/psychologists/patient-counts & GET /assessment/result/user/{user_id})
        ↓ tab "form"
[4] PatientInfoFragment   (POST /assessment/start → session_id)
        ↓
[5] Gad7Fragment          (GET /bai/questions?question_type_id=1 → POST /assessment/submit/gad7)
        ↓
[6] HadsFragment          (GET /bai/questions?question_type_id=2 [Anxiety + Depression] → POST /assessment/submit/hads)
        ↓
[7] SessionResultFragment (GET /assessment/result/{session_id})
        ↓ tab "info"
[8] ResultFragment        (GET /assessment/result/user/{user_id})
```

---

## Rencana Pengembangan Selanjutnya

- Penerapan desain UI/UX final berdasarkan desain **Figma**.
- Pengembangan fitur lanjutan untuk portal pasien (`BaseUserActivity`) agar pasien dapat melihat riwayat dan detail hasil assessment miliknya.
- Enkripsi penyimpanan token pada `SessionManager` menggunakan `EncryptedSharedPreferences`.
