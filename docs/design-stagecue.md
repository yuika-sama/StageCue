# StageCue — Design Specification (Brainstorming Output)

> **Trạng thái:** Đã xác nhận thiết kế (sẵn sàng chuyển sang bước lập kế hoạch triển khai)  
> **Ngày chốt:** 2026-12-30  
> **Nền tảng:** Kotlin Multiplatform (KMP) + Compose Multiplatform — **Android-first → iOS App Store**

---

## 1. Understanding Summary

- **Sản phẩm:** **StageCue** — trợ lý luyện tập, lưu trữ hợp âm/bài hát, setlist & rig snapshot **offline-first** dành cho nhạc công, guitarist và band nhỏ.
- **Lý do tồn tại:** Tránh các ý tưởng đại trà (todo, note, habit, expense tracker); giải quyết nỗi đau thực tế khi tập/diễn ở **phòng tập cách âm, tầng hầm hoặc sân khấu mất sóng**.
- **Đối tượng người dùng:** Nhạc công cá nhân và band nhỏ (2–10 người ở v2) cần quản lý bài hát, hợp âm nhiều phiên bản, đổi tone/La Mã, thế bấm guitar, setlist, tuner và metronome trong một app gọn nhẹ.
- **Ràng buộc kỹ thuật:**
  - **KMP / Compose Multiplatform**, Android-first rồi đưa lên iOS App Store.
  - **Offline-first** (ghi/đọc tức thì trên máy) + **đồng bộ online \$0 backend** qua Google OAuth (`drive.appdata`).
  - **Notification thông minh cục bộ** (nhắc trước giờ tập/diễn, thay dây, ôn bài).
  - **Hybrid monetization:** ads tinh tế/rewarded + gói Pro (IAP/subscription) gỡ ads và bỏ giới hạn upload cá nhân.
  - **Bản quyền thương mại sạch:** mọi thư viện, font, icon, audio và dữ liệu thế bấm phải cho phép dùng thương mại.
- **Phạm vi v1 vs. v2:**
  - **v1:** Trải nghiệm cá nhân, sync Google Drive cá nhân, xuất thẻ Rig/Setlist Card để chia sẻ tự nhiên, tuner + metronome + chord engine.
  - **v2:** Chia sẻ setlist/rig cho nhóm nhỏ (2–10 người) qua mã mời/link bằng BaaS nhẹ (Supabase/Firebase).
- **Explicit Non-Goals (không làm ở v1):** Không tự vận hành VPS/backend nặng, không xây mạng xã hội/feed công khai, không chat realtime, không nhồi quảng cáo che lời bài hát lúc đang chơi.

---

## 2. Assumptions (Giả định)

- **Hiệu năng:** Mở app & thao tác CRUD offline < 200ms; sync chạy nền không chặn UI.
- **Quy mô:** 1.000–10.000 MAU năm đầu; dữ liệu chủ yếu là text/JSON hợp âm gọn + ảnh rig đã nén phía client.
- **Bảo mật & Quyền riêng tư:** Dữ liệu cá nhân mặc định nằm trên máy và trong thư mục ẩn `appDataFolder` trên Google Drive riêng của người dùng; chia sẻ hoàn toàn do người dùng chủ động.
- **Độ tin cậy:** SQLDelight trên máy là nguồn sự thật tạm thời; sync idempotent + retry nền; xử lý xung đột v1 theo `last-write-wins` theo `updatedAt`.
- **Vận hành:** 1 người hoặc nhóm rất nhỏ bảo trì; chi phí hạ tầng backend = **\$0** (chỉ chịu phí kho ứng dụng Google Play \$25 một lần và Apple Developer \$99/năm khi lên App Store).
- **Tích hợp iOS:** Đăng nhập Google Drive giữ ở chế độ **tùy chọn sao lưu** (app vẫn dùng đầy đủ khi offline mà không bắt login) để giảm rủi ro vướng quy định *Sign in with Apple* bắt buộc; có thể bổ sung iCloud sau.

---

## 3. Decision Log

| # | Quyết định | Phương án đã cân nhắc | Lý do chọn |
|---|---|---|---|
| D1 | Chọn miền **Thực địa / Ngoại tuyến / Sở thích ngách** | Nhóm nhỏ thân thiết, phi-năng-suất cá nhân, tiện ích đồ vật | Khớp nhất với lợi thế offline-first & notification không cần backend nặng. |
| D2 | Mục tiêu **Indie revenue (B) + Retention & Sharing loop (C)** | Chỉ làm portfolio (A) | Đảm bảo sản phẩm có mô hình thương mại và tăng trưởng tự nhiên bền vững. |
| D3 | Stack **KMP / Compose Multiplatform (Android-first → iOS)** | Chỉ iOS (SwiftUI), Flutter, React Native | Đúng yêu cầu Kotlin cross-platform, xuất Android trước và mở rộng iOS sau. |
| D4 | **v1 cá nhân, v2 mở rộng nhóm nhỏ (2–10 người)** | Chỉ cá nhân vĩnh viễn, hoặc làm nhóm ngay từ v1 | Giữ MVP gọn nhẹ nhưng kiến trúc sẵn sàng mở rộng bằng adapter chia sẻ. |
| D5 | **Hybrid Monetization (Ads + Pro IAP)** | Chỉ IAP/subscription | Kết hợp nguồn thu quảng cáo từ nhóm free (không che lời bài hát) và nâng cấp Pro. |
| D6 | **100% Commercial-Safe Licenses** | Dùng tự do thư viện/asset cộng đồng | Tránh GPL/AGPL, CC-BY-NC và rủi ro bản quyền khi phát hành thương mại. |
| D7 | Chọn ý tưởng **StageCue (Âm nhạc)** mở rộng | FermentLab, RollKeeper, FieldCassette, GearLife, DetourPin, SeedVault, ProofLog, MatchPulse | Đúng sở thích âm nhạc, có nhu cầu offline thật (phòng tập/sân khấu), nhiều tiện ích giá trị cao (chord engine, tuner, metronome, rig). |
| D8 | Tách **bài hát nguồn ngoài (free, không ads)** & **personal upload (có quota)** | Gắn ads đồng loạt | Đúng định hướng sản phẩm của chủ dự án; giữ trải nghiệm tra cứu sạch và thu tiền từ lưu trữ/tính năng cá nhân. |
| D9 | Sync v1 bằng **Google Drive `appDataFolder` + Google OAuth** | Firebase/Supabase ngay từ v1, tự dựng VPS | Chi phí server = \$0, bảo trì hạ tầng gần bằng 0, dữ liệu thuộc về người dùng. |
| D10 | Chord engine, guitar shapes & click metronome **tự xây dựng thuần code** | Dùng thư viện/file ảnh/WAV bên thứ ba | 100% sạch bản quyền, không phụ thuộc internet, kiểm soát chính xác thuật toán và UI. |

---

## 4. Rủi ro đã ghi nhận (Key Risks)

1. **Rủi ro bản quyền & duyệt Store (`hopamchuan`):**  
   Dù màn hình xem bài hát từ `hopamchuan` không gắn quảng cáo, việc tự động crawl và phân phối lại lời bài hát/hợp âm khi chưa có sự đồng ý bằng văn bản vẫn có thể vi phạm ToS/bản quyền (DMCA) và bị Google Play / App Store từ chối.  
   → *Giảm thiểu trong kiến trúc:* Tách module `SongSource` dạng interface; không nhúng server crawl vào backend; hỗ trợ import chuẩn mở **ChordPro / copy-paste cá nhân** và bộ bài mẫu **Public Domain / CC0**. Trước khi phát hành bản chính thức có nguồn `hopamchuan`, cần xác minh quyền/API hoặc dùng luồng do người dùng chủ động mở/import.
2. **Mở rộng phạm vi MVP (Scope Creep):**  
   StageCue có cả chord engine, guitar shapes, nhiều phiên bản, tuner, metronome, rig/setlist và Google Drive sync.  
   → *Giảm thiểu:* Triển khai theo từng chặng dọc (vertical slices), tách rõ lõi offline/chord engine trước, sau đó mới gắn tuner/metronome, sync Drive và ads/billing.
3. **Chính sách iOS App Store với Google OAuth:**  
   Giữ Google Drive là tùy chọn sao lưu (không bắt buộc đăng nhập để dùng app) và cân nhắc thêm iCloud/Sign in with Apple khi lên iOS.

---

## 5. Final Design

### 5.1. Kiến trúc tổng thể
```mermaid
flowchart LR
    UI["Compose Multiplatform UI\n(Android first -> iOS)"] --> VM["Shared Domain & Engines\n(Chord/Transpose, Tuner, Metronome)"]
    VM --> DB["SQLDelight Local DB\n(Offline-first Truth)"]
    DB --> Sync["SyncManager\n(Queue + Retry nền)"]
    Sync --> GDrive["Google Drive appDataFolder\n(OAuth cá nhân - v1)"]
    Sync -.->|"v2: chia sẻ band"| Share["BaaS nhẹ\n(Supabase / Firebase)"]
    VM --> Notif["ReminderScheduler\n(WorkManager / UNUserNotification)"]
    UI --> Src["SongSource Interface\n(Personal / Sample / External Ref)"]
```

### 5.2. Mô hình dữ liệu cốt lõi (SQLDelight)
- `songs`: `id`, `title`, `artist`, `original_key`, `bpm`, `tuning`, `source_type` (`PERSONAL` | `SAMPLE` | `EXTERNAL_REF`), `updated_at`, `deleted_at`.
- `song_versions`: `id`, `song_id`, `label` (vd: `Đơn giản`, `Acoustic`, `Bản của tôi`), `content_chordpro`, `is_default`, `updated_at`.
- `setlists` & `setlist_items`: danh sách bài theo show/buổi tập, thứ tự bài, ghi chú chuyển đoạn.
- `rig_snapshots`: ảnh mặt pedal/amp/mixer (nén client), tên preset, ghi chú nút vặn, liên kết bài hát/setlist.
- `reminders`: lịch nhắc cục bộ (trước show, thay dây đàn, ôn lại bài lâu chưa chơi).
- `sync_queue`: hàng đợi thay đổi chờ đồng bộ khi có mạng.

### 5.3. Chord Engine, Guitar Shapes, Tuner & Metronome
- **Chord Engine (`commonMain`, pure Kotlin):**
  - Chuẩn hóa lưu trữ dạng **ChordPro** (vd: `[Am7]Mưa rơi ngoài hiên`).
  - **Transpose:** dịch cả `root` và `bass` của slash chord (`-11..+11`), ưu tiên `#`/`b` đúng giọng.
  - **Letter ↔ Roman Numeral:** ánh xạ theo `currentKey` trưởng/thứ (`I, ii, iii, IV, V, vi, vii°` / `i, ii°, III, iv, v, VI, VII`), giữ nguyên hậu tố (`7`, `maj7`, `sus4`).
  - **Simplify ↔ Expand:** tước extension (`Cmaj7`/`Cadd9` → `C`, `Am9` → `Am`) hoặc gợi ý biến thể diatonic đúng bậc (`I` → `maj7`, `V` → `7`/`sus4`).
- **Guitar Chord Shapes:**
  - File JSON tự biên soạn (1–3 voicing/hợp âm, mảng 6 dây dạng `[-1, 3, 2, 0, 1, 0]`).
  - Vẽ trực tiếp bằng **Compose `Canvas`** (0 asset ảnh bên thứ ba).
- **Tuner (`expect` / `actual`):**
  - Thu mẫu micro → phát hiện cao độ bằng thuật toán **YIN / autocorrelation** → lệch cents quanh `A4 = 440Hz` (Standard, Drop D, Half-step down).
- **Metronome (`expect` / `actual`):**
  - Phát click độ trễ thấp (`AudioTrack` trên Android, `AVAudioEngine` trên iOS); BPM 30–300, nhịp 3/4, 4/4, 6/8, nhấn phách 1, Tap Tempo.
  - Âm click tự tổng hợp bằng code (không dùng WAV bên thứ ba).

### 5.4. Monetization & Quota
- **Xem nguồn bài hát ngoài:** Miễn phí, **không ads**.
- **Personal Upload & Công cụ nâng cao:**
  - **Free:** giới hạn quota (gợi ý khởi đầu: 15 bài `PERSONAL`, 2 setlist, 1 bộ rig). Banner nhỏ ở màn danh sách/cài đặt (không che lời bài hát). **Rewarded Ad** để xuất Rig/Setlist Card HD không watermark hoặc mở thêm slot upload.
  - **Pro (IAP / gói năm nhỏ):** gỡ quảng cáo, không giới hạn bài/rig/setlist, sync Drive không giới hạn.
- **Offline:** Ads tự ẩn gọn gàng (graceful degrade).

### 5.5. Error Handling & Edge Cases
- **Xung đột sync Drive:** `last-write-wins` theo `updated_at`; giữ 1 bản sao dự phòng cục bộ (`conflict_backup`) nếu sửa trên 2 máy lúc offline.
- **OAuth hết hạn / bị thu hồi:** Hạ về chế độ offline, dữ liệu an toàn trên máy, hiện nút kết nối lại nhẹ nhàng.
- **Hợp âm lạ không có shape:** Vẫn transpose/hiển thị chữ bình thường, hiện *"Chưa có sơ đồ thế bấm"*.
- **Từ chối quyền Micro / Notification:** Hiện hướng dẫn bật lại trong Settings; các phần còn lại hoạt động bình thường.

### 5.6. Chiến lược kiểm thử (Testing Strategy)
- **Unit test (`commonTest`):** Kiểm thử kỹ Chord Engine (transpose, slash chord, `#`/`b`, La Mã trưởng/thứ, simplify/expand, parse ChordPro lỗi) và YIN pitch detection (sóng sin chuẩn).
- **Integration test:** SQLDelight CRUD + migration, sync queue retry khi mất/có mạng, kiểm tra quota Free/Pro.

### 5.7. Danh mục bản quyền thương mại sạch (Commercial-Safe)
- **SDK & Thư viện:** Kotlin, Compose Multiplatform, SQLDelight, Ktor, Koin, `kotlinx.serialization`, `kotlinx.datetime` (**Apache 2.0**).
- **Fonts:** Google Fonts (**SIL OFL 1.1**, vd `Inter`, `JetBrains Mono`).
- **Icons:** Material Symbols / Lucide (**Apache 2.0 / MIT**).
- **Chord shapes & audio click:** Tự biên soạn / tổng hợp bằng code.
- **Quảng cáo & IAP:** Google AdMob, Google Play Billing (Android), StoreKit (iOS).
