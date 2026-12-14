# Dokumentasi Debugging End-to-End & Audit Integrasi API — BAIApp (Android) + FastAPI

Dokumen ini berisi hasil audit kode dan pengujian **end-to-end (E2E)** aplikasi Android **BAIApp** (`/Users/yoganatadisastro/AndroidStudioProjects/BAIApp`) yang dijalankan langsung terhadap backend **FastAPI** (`/Users/yoganatadisastro/dev/Project/BE/FastAPI`) untuk menilai kelengkapan integrasi seluruh endpoint assessment **GAD-7** dan **HADS**.

---

## 1. Ringkasan Eksekutif

Berdasarkan pengujian E2E langsung pada Android Emulator (`Pixel_8_API_34`) yang terhubung ke FastAPI (`127.0.0.1:8000` / `10.0.2.2:8000`) serta audit menyeluruh terhadap source code Android:

- **Status Umum Integrasi:** **Belum Menyeluruh (Baru ~20% berjalan E2E)**.
- Dari **10 endpoint** yang tersedia di FastAPI:
  - **2 endpoint** berjalan secara E2E dengan catatan bug/gap (`POST /auth/login` dan `POST /auth/register`).
  - **2 endpoint** sudah didefinisikan di `ApiService.kt`, namun **gagal digunakan** karena crash navigasi/UI, salah parsing JSON, atau tidak terhubung ke Fragment (`POST /assessment/start`, `GET /bai/questions`).
  - **2 endpoint** memiliki **path endpoint yang salah** di `ApiService.kt` (mengarah ke `/forms/...` yang mengembalikan `HTTP 404` di FastAPI) dan Fragment-nya masih boilerplate (`POST /assessment/submit/gad7`, `POST /assessment/submit/hads`).
  - **4 endpoint** **belum diintegrasikan sama sekali** (`GET /assessment/result/{session_id}`, `GET /assessment/result/user/{user_id}`, `GET /bai/questions?question_type_id={id}`, dan `GET /general/psychologists/patient-counts`).
- **Blocker Utama Saat Ini:** Alur inti assessment (**Patient Info → GAD-7 → HADS → Result**) langsung mengalami **crash (`FATAL EXCEPTION`)** saat tab `form` pada `BaseAdminActivity` ditekan, sehingga tidak ada satu pun alur assessment maupun tampilan hasil yang dapat diselesaikan oleh pengguna di aplikasi Android.

---

## 2. Lingkungan & Skenario Pengujian End-to-End

| Komponen | Detail Konfigurasi / Hasil Verifikasi |
|---|---|
| **Backend FastAPI** | Aktif di `http://127.0.0.1:8000` (`uvicorn`), OpenAPI `/openapi.json` merespons `HTTP 200` |
| **Database** | MariaDB aktif di `127.0.0.1:3307` (`bai_db`), berisi data soal GAD-7 (`id` 1–7, `question_type_id=1`) & HADS (`id` 8–21, `question_type_id=2`) |
| **Android Build** | `./gradlew assembleDebug` sukses (`BUILD SUCCESSFUL`), menghasilkan `app/build/outputs/apk/debug/app-debug.apk` |
| **Android Target / Emulator** | `Pixel_8_API_34` (`emulator-5554`), base URL Android `http://10.0.2.2:8000/` (`ApiClient.kt:17`), `cleartextTrafficPermitted="true"` (`network_security_config.xml:3`) |
| **Merged Manifest (`INTERNET`)** | `app/src/main/AndroidManifest.xml` tidak mendeklarasikan `android.permission.INTERNET` secara eksplisit, tetapi pada merged manifest debug (`app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml:16`) permission `<uses-permission android:name="android.permission.INTERNET" />` otomatis ditambahkan oleh library dependensi sehingga request OkHttp ke `10.0.2.2:8000` tetap berjalan di build debug |

---

## 3. Matriks Integrasi Seluruh Endpoint FastAPI

Referensi kontrak backend: `/Users/yoganatadisastro/dev/Project/BE/FastAPI/API_DOCUMENTATION.md`.

| No | Method & Endpoint FastAPI | Referensi di Android (`ApiService.kt` / UI) | Status Integrasi | Hasil Uji E2E / Temuan |
|---|---|---|---|---|
| 1 | `POST /auth/register` | `ApiService.postRegister` → `SignUpActivity` → `SignUpViewModel` | **Berjalan Parsial (Terblokir untuk Role Patient)** | E2E `200 OK` untuk `psychiatrist` saat `admin_code` diisi. Registrasi `patient` (tanpa `admin_code`) diblokir validasi client `Helper.validateInput` (`"Khusus Admin"`). |
| 2 | `POST /auth/login` | `ApiService.postLogin` → `LoginActivity` → `LoginViewModel` | **Berjalan Parsial (Bug Label & Token Tidak Disimpan)** | E2E `200 OK` saat input diisi `username` (`roleId=1` ke `BaseAdminActivity`, `roleId=2` ke `BaseUserActivity`). Gagal `401 Unauthorized` jika diisi email sesuai label UI (`Email`). `access_token` tidak disimpan. |
| 3 | `POST /assessment/start` | `ApiService.startSession` → `AssessmentViewModel.patientInfo` → `PatientInfoFragment` | **Gagal / Crash sebelum Request Terkirim** | Saat tab `form` dibuka, app crash (`IllegalArgumentException` pada `AssessmentContainerFragment.kt:51`). Secara kode, `PatientInfoFragment` juga langsung memanggil API di `onViewCreated()`, mengirim objek `RadioGroup.toString()`, salah format `birth_date`, dan salah scope `ViewModel`. |
| 4 | `POST /assessment/submit/gad7` | `ApiService.postGad7` (`@POST("forms/gad7/submit")`) → `Gad7Fragment` | **Belum Terintegrasi (Path Salah & UI Boilerplate)** | Path Retrofit menunjuk ke `/forms/gad7/submit` (verifikasi backend: `HTTP 404 Not Found`). `Gad7Fragment.kt` masih boilerplate kosong tanpa RecyclerView adapter/submit. |
| 5 | `POST /assessment/submit/hads` | `ApiService.postHads` (`@POST("forms/hads/submit")`) → `HadsFragment` | **Belum Terintegrasi (Path Salah & UI Boilerplate)** | Path Retrofit menunjuk ke `/forms/hads/submit` (verifikasi backend: `HTTP 404 Not Found`). `HadsFragment.kt` masih boilerplate kosong tanpa tab Anxiety/Depression maupun submit. |
| 6 | `GET /assessment/result/{session_id}` | *Tidak ada di `ApiService.kt` / Model / UI* | **Belum Terintegrasi** | Endpoint tidak didefinisikan di Retrofit, model `SessionResultResponse` belum ada, dan hasil sesi tidak ditampilkan setelah HADS selesai. |
| 7 | `GET /assessment/result/user/{user_id}` | *Tidak ada di `ApiService.kt` / Model / UI* | **Belum Terintegrasi** | Endpoint tidak didefinisikan di Retrofit; `ResultFragment.kt` hanya berisi `// TODO` dan tidak terhubung ke navigasi mana pun. |
| 8 | `GET /bai/questions` | `ApiService.getQuestionsAll` → `QuestionsViewModel.getQuestions` | **Belum Terpakai di UI & Mismatch JSON Schema** | Backend mengembalikan JSON array `[...]` (`HTTP 200`, 21 item), sedangkan `QuestionsResponse.kt` mengharapkan JSON object `{"QuestionsResponse": [...]}`. Selain itu `QuestionsViewModel` tidak dipanggil di fragment mana pun. |
| 9 | `GET /bai/questions?question_type_id={id}` | *Parameter `@Query("question_type_id")` tidak ada di `ApiService.kt`* | **Belum Terintegrasi** | Tidak ada metode di `ApiService.kt` untuk mengambil pertanyaan terfilter GAD-7 (`1`) atau HADS (`2`). |
| 10 | `GET /general/psychologists/patient-counts` | *Tidak ada di `ApiService.kt` / `HomeFragment.kt`* | **Belum Terintegrasi** | `HomeFragment.kt` tidak memanggil API apa pun; kartu `Total Patients` & `This Week` hanya menampilkan angka statis `"0"`. |

### Endpoint Legacy / Tidak Valid di `ApiService.kt`

Selain 10 endpoint resmi di atas, `ApiService.kt` masih menyimpan 2 endpoint lama yang **sudah tidak ada di FastAPI** (keduanya diverifikasi mengembalikan `HTTP 404 Not Found`):

1. `@POST("forms/bai/submit")` (`postSubmit`, memakai `FormRequest` & `FormResponse`) — tidak digunakan oleh Repository/ViewModel.
2. `@GET("forms/bai/result/all")` (`getResultAll`, memakai `ResultResponse`) — masih dipanggil oleh `MainRepository.getResultAll()` dan `ResultViewModel.getResultBai()`, dengan struktur JSON lama (`form_info.patinet_name`, `age`, `category`, `answers`) yang tidak kompatibel dengan response FastAPI saat ini.

---

## 4. Hasil Debugging End-to-End & Daftar Bug

### A. Critical / Blocker (Crash & Kegagalan Alur Inti)

1. **Crash saat membuka tab `Form` (`AssessmentContainerFragment`)**
   - **Bukti E2E (Logcat):**
     ```text
     FATAL EXCEPTION: main
     Process: com.project.bai_app, PID: 4116
     java.lang.IllegalArgumentException: No view found for id 0x7f0a00e3 (com.project.bai_app:id/fragment_container) for fragment PatientInfoFragment{...}
         at androidx.fragment.app.FragmentStateManager.createView(FragmentStateManager.java:567)
         ...
     ```
   - **Penyebab:** `AssessmentContainerFragment.kt:51` melakukan `childFragmentManager.beginTransaction().replace(R.id.fragment_container, targetFragment)`, padahal layout `res/layout/fragment_assessment_container.xml:149-153` menggunakan `<androidx.viewpager2.widget.ViewPager2 android:id="@+id/assessment_viewpager" .../>` dan tidak memiliki container view dengan ID `fragment_container` di dalam layout fragment tersebut.

2. **Path Submit GAD-7 dan HADS Tidak Sesuai Backend (`HTTP 404`)**
   - **Lokasi:** `app/src/main/java/com/project/bai_app/di/api/ApiService.kt:42-46`
   - **Detail:** Android memanggil `forms/gad7/submit` dan `forms/hads/submit`, sementara FastAPI menyediakan `assessment/submit/gad7` dan `assessment/submit/hads`. Uji langsung ke `http://127.0.0.1:8000/forms/gad7/submit` dan `/forms/hads/submit` mengembalikan `HTTP 404` (`{"detail":"Not Found"}`).

3. **Ketidakcocokan Struktur JSON `QuestionsResponse`**
   - **Lokasi:** `app/src/main/java/com/project/bai_app/di/model/questions/QuestionsResponse.kt:5-9`
   - **Detail:** `GET /bai/questions` dari FastAPI mengembalikan JSON Array langsung di root:
     ```json
     [{"id":1,"question":"Feeling nervous, anxious, or on edge","sub_category":"Anxiety","order_number":1,"question_type_id":1}, ...]
     ```
     Namun `ApiService.getQuestionsAll()` mengharapkan wrapper object `QuestionsResponse(val questionsResponse: List<QuestionsResponseItem>?)`. Saat dipanggil, Gson akan gagal melakukan deserialisasi (`BEGIN_OBJECT` vs `BEGIN_ARRAY`).

---

### B. High (Bug Logika & Kontrak Data pada Form Assessment & Auth)

4. **Multiple Bug pada `PatientInfoFragment.kt` dan `fragment_assessment_container.xml`**
   - `PatientInfoFragment.kt:41`: `processInputsAndStartSession()` dipanggil langsung di `onViewCreated()` sebelum pengguna mengisi data atau menekan tombol.
   - `PatientInfoFragment.kt:46`: `val gender = bind.radioGender.toString().trim()` mengambil representasi string widget `RadioGroup`, bukan nilai `"male"` atau `"female"` dari radio button yang dipilih.
   - `PatientInfoFragment.kt:47`: Mengambil field `inputAge` (`hint="@string/age"`) dan mengirimkannya ke `birth_date` yang divalidasi Pydantic sebagai tipe `date` (`YYYY-MM-DD`).
   - `PatientInfoFragment.kt:25-27`: `sharedViewModel` dideklarasikan dengan `by viewModels` (terikat ke `PatientInfoFragment` saja), bukan parent/activity scope (`requireParentFragment()` atau `activityViewModels`), sehingga `currentSessionId` yang disimpan di `AssessmentViewModel` tidak akan terbaca oleh `Gad7Fragment` maupun `HadsFragment`.
   - `fragment_assessment_container.xml:181-191`: Tombol `Next` belum memiliki `android:id` dan belum ada listener di `AssessmentContainerFragment.kt`.

5. **Registrasi Role `patient` Diblokir Validasi Client**
   - **Lokasi:** `app/src/main/java/com/project/bai_app/utils/Helper.kt:16`
   - **Bukti E2E:** Saat form `SignUpActivity` diisi `username`, `email`, dan `password` dengan `adminCode` kosong, tidak ada request HTTP yang keluar dari OkHttp karena `Helper.validateInput` mengembalikan error `"Khusus Admin"`. Padahal di FastAPI (`schemas/auth.py:14`), `admin_code` bersifat opsional (`Optional[str] = None`) agar user biasa bisa mendaftar sebagai `patient`.
   - Saat `adminCode` diisi kode akses admin yang valid, `POST http://10.0.2.2:8000/auth/register` berjalan sukses (`HTTP 200`, `role_name: "psychiatrist"`).

6. **Inkonsistensi Input Login (`Email` vs `username`)**
   - **Lokasi:** `res/layout/activity_login.xml:89-95` dan `LoginActivity.kt:40`
   - **Bukti E2E:** Field login berlabel `"Email"` (`inputType="textEmailAddress"`), tetapi `LoginActivity` mengirim isinya ke field `username`. Saat diuji login menggunakan `debug_psych_e2e@example.com`, OkHttp mencatat:
     ```text
     --> POST http://10.0.2.2:8000/auth/login
     {"password":"secret123","username":"debug_psych_e2e@example.com"}
     <-- 401 Unauthorized ({"detail":"Incorrect username or password"})
     ```
     Login hanya berhasil (`200 OK`) jika pengguna memasukkan `username` (mis. `debug_psych_e2e`).

---

### C. Medium / Low (UI Kosong, Duplikasi, & Manajemen Sesi)

7. **Token JWT Tidak Disimpan & `SessionManager` Masih Kosong**
   - `LoginActivity.kt:62-70` hanya menyimpan `userId` dan `roleId` ke `SharedPreferences("UserSession")` dan mengabaikan `response.accessToken`.
   - `SessionManager.kt:5-13` hanya berisi konstanta companion object tanpa metode save/get/clear token.
   - `ApiClient.kt` belum memiliki interceptor `Authorization: Bearer <token>` (saat ini masih tertolong karena FastAPI belum men-enforce JWT Bearer di route assessment/questions/general).

8. **Halaman Role `patient` (`BaseUserActivity`) Kosong Total**
   - **Bukti E2E:** Login dengan user role `patient` (`id=37`, `role.id=2`) berhasil mengarahkan aplikasi ke `BaseUserActivity`, namun `activity_base_user.xml` dan `BaseUserActivity.kt` kosong tanpa UI maupun integrasi API apa pun.

9. **Navigasi & Komponen UI Belum Lengkap**
   - `BaseAdminActivity.kt:52-66`: Menu bottom navigation `info` dan `profile` jatuh ke `else -> false` (terverifikasi E2E saat diklik tidak melakukan navigasi apa pun).
   - `SignUpActivity.kt`: TextView `loginBtn` (`"Login!"`) tidak memiliki `setOnClickListener` (pada UI dump terbaca `clickable="false"`).
   - `HomeFragment.kt`: Tidak memiliki ViewModel/observer dan tidak memanggil API (pada UI dump menampilkan `Total Patients: 0`, `This Week: 0`, serta dua `RecyclerView` kosong).
   - `Gad7Fragment.kt` & `HadsFragment.kt`: Masih boilerplate `Fragment` bawaan Android Studio.
   - `item_gad7_question.xml:44,63,82,101`: `android:textSize="1sp"` pada opsi jawaban GAD-7 sehingga teks opsi hampir tidak terbaca.
   - `SubmitViewModel.kt` & `SubmitViewModelFactory.kt`: Menduplikasi fungsi `AssessmentViewModel` dan tidak digunakan di mana pun.
   - `AndroidManifest.xml` (source): Belum mencantumkan `<uses-permission android:name="android.permission.INTERNET" />` secara eksplisit (berisiko gagal jika dependensi yang menyuntikkannya berubah/dihapus).

---

## 5. Daftar Fitur & Endpoint FastAPI yang Belum Terintegrasi

Berikut adalah daftar lengkap fitur dan endpoint FastAPI yang **belum terintegrasi** atau **belum selesai diimplementasikan** di aplikasi Android `BAIApp`:

### A. Endpoint FastAPI yang Belum Terintegrasi / Belum Berfungsi

1. **`POST /assessment/start`**
   - Status: Terdaftar di `ApiService`, tetapi gagal dipakai karena crash di `AssessmentContainerFragment` dan kesalahan logika trigger/payload di `PatientInfoFragment`.
2. **`GET /bai/questions`**
   - Status: Terdaftar di `ApiService`, tetapi `QuestionsResponse` salah format (object vs array) dan `QuestionsViewModel` belum dihubungkan ke UI.
3. **`GET /bai/questions?question_type_id={id}`**
   - Status: **Belum ada di `ApiService.kt`**. Diperlukan untuk memuat daftar 7 pertanyaan GAD-7 (`question_type_id=1`) di `Gad7Fragment` dan 14 pertanyaan HADS (`question_type_id=2`) di `HadsFragment`.
4. **`POST /assessment/submit/gad7`**
   - Status: **Path salah di `ApiService.kt`** (`forms/gad7/submit` → `404`), dan belum ada implementasi pengumpulan 7 jawaban (`0–3`) serta submit di `Gad7Fragment`.
5. **`POST /assessment/submit/hads`**
   - Status: **Path salah di `ApiService.kt`** (`forms/hads/submit` → `404`), dan belum ada implementasi pengumpulan 14 jawaban (`0–3`) serta submit di `HadsFragment`.
6. **`GET /assessment/result/{session_id}`**
   - Status: **Belum ada di `ApiService.kt`, Model, Repository, maupun UI**. Diperlukan untuk menampilkan ringkasan skor & interpretasi GAD-7 + HADS setelah satu sesi assessment selesai.
7. **`GET /assessment/result/user/{user_id}`**
   - Status: **Belum ada di `ApiService.kt`, Model, Repository, maupun UI**. Diperlukan untuk menampilkan riwayat seluruh hasil assessment milik user pada `ResultFragment` / `HomeFragment`.
8. **`GET /general/psychologists/patient-counts`**
   - Status: **Belum ada di `ApiService.kt`, Model, Repository, maupun UI**. Diperlukan untuk mengisi metrik jumlah pasien per psikolog/psikiater pada dashboard `HomeFragment`.

### B. Fitur Aplikasi Android yang Belum Diimplementasikan / Belum Terhubung

1. **Alur Stepper Assessment (`AssessmentContainerFragment`):**
   - Menghubungkan `ViewPager2` (`assessment_viewpager`) atau memperbaiki container fragment, sinkronisasi indikator langkah (Step 1: Patient Info, Step 2: GAD-7, Step 3: HADS), dan aksi tombol `Previous` / `Next`.
2. **Input Data Pasien (`PatientInfoFragment`):**
   - Validasi input `name`, `birth_date` (date picker format `YYYY-MM-DD`), `gender` (`male`/`female`), dan `contact` saat tombol `Next` ditekan, dengan `AssessmentViewModel` berscope bersama (`parentFragment` / `activity`).
3. **Form GAD-7 (`Gad7Fragment` & Adapter):**
   - Mengambil 7 soal via `GET /bai/questions?question_type_id=1`, menampilkan skor `0–3` (dan memperbaiki `textSize="1sp"` di `item_gad7_question.xml`), validasi seluruh 7 item terjawab, lalu submit ke `POST /assessment/submit/gad7`.
4. **Form HADS (`HadsFragment` & Adapter):**
   - Mengambil 14 soal via `GET /bai/questions?question_type_id=2`, memisahkan tampilan tab `Anxiety` (7 item) dan `Depression` (7 item) sesuai `sub_category`, validasi seluruh 14 item terjawab, lalu submit ke `POST /assessment/submit/hads`.
5. **Halaman Hasil & Riwayat Assessment (`ResultFragment`):**
   - Mengintegrasikan `GET /assessment/result/{session_id}` dan `GET /assessment/result/user/{user_id}` dengan model respons yang sesuai skema FastAPI (`SessionResultResponse` & `UserSessionResultsResponse`), serta menautkannya ke `nav_graph.xml` / navigasi setelah submit HADS.
6. **Dashboard Psikolog (`HomeFragment`):**
   - Menampilkan `Total Patients` (dari `GET /general/psychologists/patient-counts`), daftar `Latest Patient Results` (dari `GET /assessment/result/user/{user_id}`), serta menyambungkan data `This Week` dan `Current Issues in Psychology` (saat ini belum ada endpoint backend untuk `Current Issues`).
7. **Fitur User / Patient (`BaseUserActivity`):**
   - Implementasi tampilan dan alur untuk user dengan role `patient` (`roleId == 2`), serta membuka kunci registrasi `patient` di `Helper.validateInput` (`adminCode` opsional).
8. **Manajemen Token JWT & Logout (`SessionManager` & `BaseAdminActivity`):**
   - Menyimpan `access_token` saat login di `SessionManager`, menambahkan interceptor `Authorization: Bearer` di `ApiClient.kt`, serta mengimplementasikan tab `info` dan `profile` (termasuk logout / clear session).

---

## 6. Rekomendasi Urutan Perbaikan

1. **Prioritas 0 (Blocker & Kontrak API):**
   - Tambahkan `<uses-permission android:name="android.permission.INTERNET" />` secara eksplisit di `app/src/main/AndroidManifest.xml`.
   - Perbaiki `ApiService.kt`: ubah `forms/gad7/submit` → `assessment/submit/gad7`, `forms/hads/submit` → `assessment/submit/hads`, ubah `getQuestionsAll()` agar menerima `@Query("question_type_id") questionTypeId: Int? = null` dengan return type `List<QuestionsResponseItem>`, dan tambahkan endpoint `assessment/result/{session_id}`, `assessment/result/user/{user_id}`, serta `general/psychologists/patient-counts`. Hapus endpoint legacy `forms/bai/*`.
   - Perbaiki `AssessmentContainerFragment.kt` agar memakai `ViewPager2` (`assessment_viewpager`) atau `FrameLayout` yang sesuai, serta gunakan shared `AssessmentViewModel`.
2. **Prioritas 1 (Alur Core Assessment):**
   - Perbaiki `PatientInfoFragment.kt` (trigger submit pada tombol `Next`, ambil value `RadioButton` gender, format `birth_date` `YYYY-MM-DD`).
   - Implementasikan `Gad7Fragment.kt` + RecyclerView Adapter + perbaikan `textSize` di `item_gad7_question.xml`.
   - Implementasikan `HadsFragment.kt` + RecyclerView Adapter + filter tab `Anxiety` / `Depression`.
   - Implementasikan `ResultFragment.kt` dengan model `SessionResultResponse` & `UserSessionResultsResponse`.
3. **Prioritas 2 (Auth, Dashboard, & Patient Role):**
   - Perbaiki `Helper.validateInput` agar `adminCode` opsional (mendukung registrasi `patient`), perbaiki label/input `username` vs `email` pada `LoginActivity`, dan pasang listener pada `loginBtn` di `SignUpActivity`.
   - Implementasikan `SessionManager` untuk menyimpan `access_token` dan siapkan OkHttp `AuthInterceptor`.
   - Hubungkan `HomeFragment` ke `GET /general/psychologists/patient-counts` dan `GET /assessment/result/user/{user_id}`, serta lengkapi tab `info`, `profile`, dan alur `BaseUserActivity`.
