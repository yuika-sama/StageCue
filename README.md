# StageCue

**Trợ lý luyện tập, hợp âm & biểu diễn offline-first cho nhạc công và band nhỏ** — xây dựng bằng **Kotlin + Jetpack Compose** theo kiến trúc **MVI**, sẵn sàng mở rộng lên **Kotlin Multiplatform (iOS App Store)** mà không cần backend nặng.

---

## Tính năng chính (MVP hiện tại)

- **Kho bài hát & hợp âm offline-first (SQLite):**
  - Tìm kiếm theo tên bài hát/nghệ sĩ, lọc `Tất cả` / `Mẫu CC0` / `Cá nhân`.
  - Hỗ trợ nhiều phiên bản hợp âm cho cùng một bài hát (`Cơ bản`, `Ballad (Slash)`, v.v.).
  - Tích hợp sẵn bộ bài mẫu **Public Domain / CC0** (`Amazing Grace`, `House of the Rising Sun`, `Scarborough Fair`, `Auld Lang Syne`).
  - Giới hạn quota bài hát cá nhân cho bản Free (`15 bài`) và mở không giới hạn ở chế độ Pro (demo).
- **Chord Engine thuần Kotlin (`:shared`):**
  - Parse định dạng mở **ChordPro** (`[Am7]Lời bài hát`, `{Verse 1}`).
  - **Transpose** (`-11..+11` bán cung) giữ đúng slash chord (`G/B` → `A/C#`) và ưu tiên `#`/`b` theo giọng.
  - Chuyển đổi tức thì **Chữ cái (`C, Am`) ↔ Hệ La Mã (`I, vi`)** cho cả giọng trưởng và thứ.
  - Chuyển đổi độ phức tạp: **Đơn giản** (`Cmaj7` → `C`), **Chuẩn**, **Mở rộng** (gợi ý biến thể diatonic).
  - **Sơ đồ thế bấm Guitar** tự biên soạn và vẽ trực tiếp bằng **Compose `Canvas`** (chạm vào hợp âm bất kỳ để xem).
- **Guitar Tuner (YIN Pitch Detection):**
  - Phát hiện cao độ bằng thuật toán **YIN / autocorrelation** thuần Kotlin (`A4 = 440Hz`).
  - Hỗ trợ `Standard`, `Drop D`, `Eb Standard` và nút chọn dây mẫu để kiểm thử nhanh trên máy ảo.
- **Metronome độ trễ thấp:**
  - Âm click **tự tổng hợp bằng code** (`AudioTrack` PCM — không dùng file WAV bên thứ ba).
  - BPM `30–300`, nhịp `3/4`, `4/4`, `6/8`, nhấn phách mạnh và **Tap Tempo**.
- **Setlist, Nhắc nhở cục bộ & Sync BYO-Cloud:**
  - Quản lý setlist theo buổi tập/show (Free tối đa `2 setlist`).
  - Đặt thông báo cục bộ bằng `AlarmManager` + `NotificationChannel` (không cần push server).
  - Giao diện sẵn sàng cho đồng bộ **Google Drive `appDataFolder`** qua Google OAuth cá nhân (chi phí backend = `$0`).

---

## Kiến trúc & Cấu trúc dự án

Dự án tuân thủ **MVI (Model–View–Intent)** một chiều (`UiState` bất biến + `UiIntent` + `UiEffect` one-shot qua `Channel`):

```text
.
├── shared/                      # Pure Kotlin domain & engines (KMP-ready)
│   └── src/
│       ├── main/kotlin/com/stagecue/shared/
│       │   ├── data/            # Repository & Sync/Reminder interfaces
│       │   ├── engine/          # ChordEngine, GuitarChordCatalog, YinPitchDetector
│       │   ├── model/           # Domain models & Public Domain sample songs
│       │   └── mvi/             # MviStore, UiState, UiIntent, UiEffect
│       └── test/kotlin/         # Unit tests cho ChordEngine & YinPitchDetector
├── app/                         # Android Jetpack Compose app (dark-stage theme)
│   └── src/main/java/com/stagecue/app/
│       ├── audio/               # MetronomeEngine (AudioTrack), TunerAudioEngine (AudioRecord)
│       ├── data/                # SQLite offline DB, local repos, Drive sync stub, reminders
│       └── ui/
│           ├── library/         # Màn thư viện bài hát (Contract / Store / Screen)
│           ├── songdetail/      # Màn hợp âm + Canvas chord diagram
│           ├── tools/           # Màn Tuner & Metronome
│           ├── setlists/        # Màn Setlist, Sync, Nhắc nhở & Pro demo
│           └── theme/           # Dark-stage Material 3 palette
└── docs/
    └── design-stagecue.md       # Tài liệu thiết kế & Decision Log
```

---

## Yêu cầu môi trường

- **JDK:** 21+ (đã kiểm thử với Android Studio JBR / OpenJDK 25, compile target JVM 21).
- **Android SDK:** `compileSdk 36`, `targetSdk 36`, `minSdk 26`.
- **Gradle:** 9.3.1 (cấu hình trong `gradle/wrapper/gradle-wrapper.properties`).

---

## Chạy Unit Test & Build APK

Thiết lập `JAVA_HOME` trỏ tới JDK của Android Studio (hoặc JDK 21+ trên máy), sau đó chạy:

```powershell
# PowerShell (Windows)
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# Chạy unit test cho module :shared
gradle :shared:test

# Build APK Debug
gradle :app:assembleDebug
```

APK đầu ra nằm tại: `app/build/outputs/apk/debug/app-debug.apk`.

Cài đặt và chạy trên máy ảo Android:

```powershell
adb -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5554 shell am start -n com.stagecue.app/.MainActivity
```

---

## Tài liệu thiết kế & Bản quyền thương mại

- Chi tiết kiến trúc, phân tích rủi ro, Decision Log và roadmap v1/v2: [docs/design-stagecue.md](docs/design-stagecue.md).
- **Cam kết bản quyền thương mại sạch:**
  - Code & thư viện: Kotlin, Jetpack Compose, Coroutines, Serialization (**Apache 2.0**).
  - Icon & font: Material Icons (**Apache 2.0**), hệ thống/Google Fonts (**SIL OFL 1.1**).
  - Dữ liệu thế bấm guitar & âm thanh click metronome: **tự biên soạn / tổng hợp bằng code**.
  - Bài hát mẫu đi kèm: **Public Domain / truyền thống**.

## Lộ trình tiếp theo

- [ ] Gắn Google OAuth `client_id` thật để đồng bộ `appDataFolder` trên Google Drive.
- [ ] Tích hợp Google AdMob (banner tinh tế / rewarded) & Google Play Billing.
- [ ] Chuyển `:shared` sang **Kotlin Multiplatform (`commonMain` + `iosMain`)** để phát hành iOS App Store.
- [ ] Chia sẻ setlist cho nhóm nhỏ (2–10 người) qua mã mời ở v2.
