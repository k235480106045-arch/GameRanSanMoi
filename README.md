# Rắn săn mồi

Ứng dụng Android gốc trò chơi **Rắn săn mồi** được xây dựng bằng **Kotlin** và **Jetpack Compose**, hoạt động hoàn toàn offline.

## Ý tưởng và các chức năng chính

Ý tưởng là tái hiện trò chơi Rắn săn mồi cổ điển với giao diện tiếng Việt, phong cách nền tối dịu mắt (rắn xanh lá với đầu đậm hơn thân, mồi đỏ có lá xanh) và bố cục thích ứng tốt với nhiều kích thước màn hình, tránh vùng tai thỏ và thanh hệ thống.

Các chức năng hiện có trong mã nguồn:
- **Khóa màn hình dọc** và hỗ trợ hiển thị tràn viền (`enableEdgeToEdge`) với xử lý `WindowInsets` an toàn.
- **Màn hình chính**: hiển thị biểu tượng rắn, tên trò chơi, điểm cao nhất của mức độ đang chọn, 3 lựa chọn mức độ (**Dễ**, **Vừa**, **Khó** kèm tốc độ khởi đầu và điểm cao riêng từng mức) và nút **Chơi**.
- **Màn hình chơi**:
  - Thanh trạng thái trên cùng hiển thị **Điểm**, **Điểm cao** và nút **Tạm dừng**.
  - Khung chơi lưới **20 × 20** ô có viền rõ, ô lưới đan xen nhẹ, rắn bắt đầu dài 3 ô ở giữa khung và đi sang phải.
  - Đầu rắn màu xanh lá đậm hơn thân, có mắt hướng theo chiều di chuyển; mồi màu đỏ dễ nhận biết.
  - Thanh thông tin phụ hiển thị mức độ đang chơi, tốc độ hiện tại (ms), số mồi đã ăn và độ dài rắn.
  - Điều khiển linh hoạt bằng **4 nút mũi tên lớn** (D-pad có phản hồi rung nhẹ của hệ thống) hoặc **vuốt trực tiếp trên khung chơi**.
- **Luật chơi chuẩn xác**:
  - Chặn quay ngược 180° cả khi bấm đơn lẻ lẫn khi bấm liên tiếp hai nút rất nhanh trong cùng một nhịp (nhờ hàng đợi hướng đi).
  - **Hệ thống mồi nhỏ & mồi to**: ăn **quả nhỏ** cộng **5 điểm**, rắn dài thêm 1 ô; cứ ăn đủ **5 quả nhỏ** sẽ xuất hiện **1 quả to** viền vàng nổi bật cộng **10 điểm**. Mồi mới xuất hiện ngẫu nhiên ở ô trống không có rắn.
  - Đâm tường hoặc đâm vào thân mình thì thua; lấp đầy toàn bộ 400 ô thì thắng.
  - Tốc độ mỗi bước: **Dễ** `250 ms`, **Vừa** `170 ms`, **Khó** `110 ms`. Cứ sau mỗi `5` mồi thì nhanh thêm `5 ms`, giới hạn nhanh nhất là `70 ms`.
- **Hệ thống mở khóa loại rắn theo mốc điểm trong 1 lần chơi** (không cộng dồn giữa các lượt chơi):
  - **Lục Bảo** (`0 điểm`, mặc định), **Băng Giá** (`100 điểm`), **Hổ Phách** (`200 điểm`), **Thạch Anh** (`300 điểm`), **Ngân Hà** (`400 điểm`) và **Hoàng Kim** (`600 điểm`).
  - Mỗi loại rắn có bảng màu riêng (đầu luôn đậm hơn thân), hoa văn vảy riêng, thanh tiến trình mở khóa và hình xem trước trực tiếp trên màn hình chính.
  - Tự động lưu loại rắn đang chọn bằng DataStore Preferences, kèm thông báo mở khóa ngay trong lúc chơi và trong hộp thoại Kết thúc.
- **Lưu trữ điểm cao offline riêng cho từng mức độ** bằng **Jetpack DataStore Preferences**, không mất dữ liệu khi đóng ứng dụng.
- **Tự động tạm dừng** khi ứng dụng chuyển xuống nền (`ON_PAUSE` / `ON_STOP`) và hiển thị hộp thoại **Đã tạm dừng** với các nút *Tiếp tục*, *Chơi lại*, *Về màn hình chính*.
- **Hộp thoại Kết thúc / Chiến thắng**: hiển thị lý do kết thúc, nhãn *Kỷ lục mới!* khi phá điểm cao, các loại rắn mới mở khóa (nếu có), **Điểm vừa đạt**, **Điểm cao nhất**, nút **Chơi lại** và **Về màn hình chính**.
- **Chạy hoàn toàn offline**: không sử dụng Gemini API, không cần khóa API và không khai báo quyền đặc biệt nào trong `AndroidManifest.xml`.

## Kiến trúc mã nguồn

- `com.example.model.GameModels`: Định nghĩa `Difficulty`, `Direction`, `GridPoint`, `GameStatus`, `GameOverReason`, `HighScores`, `GameUiState`.
- `com.example.game.SnakeGameEngine`: Xử lý thuần Kotlin toàn bộ luật chơi (di chuyển, va chạm, sinh mồi, tăng tốc, kiểm tra chống quay đầu 180°).
- `com.example.data.HighScoreRepository`: Lưu và đọc điểm cao theo từng mức độ bằng DataStore Preferences.
- `com.example.ui.SnakeViewModel`: Quản lý vòng lặp trò chơi bằng Kotlin Coroutines, hàng đợi hướng đi, tự tạm dừng theo vòng đời và cung cấp `StateFlow<GameUiState>` cho giao diện.
- `com.example.ui.screens` & `com.example.ui.components`: Giao diện `HomeScreen`, `GameScreen`, `GameBoard` (Canvas 20 × 20 + cử chỉ vuốt), `DPadControls`, `PauseDialog`, `GameOverDialog`.

## Cách chạy bằng Android Studio

1. Cài đặt **Android Studio** bản ổn định mới nhất (có hỗ trợ JDK 11+ và Android SDK mới nhất).
2. Mở dự án: chọn **File → Open...** và trỏ tới thư mục gốc của dự án này.
3. Chờ Android Studio đồng bộ Gradle (**Sync Project with Gradle Files**) hoàn tất.
4. Chọn thiết bị ảo (**Android Emulator**) hoặc điện thoại Android thật đã bật gỡ lỗi USB (tối thiểu Android 7.0 / API 24).
5. Nhấn nút **Run** (`Shift + F10`) để biên dịch và cài đặt ứng dụng.

*(Tùy chọn) Chạy kiểm thử đơn vị cho logic game:*
```bash
./gradlew :app:testDebugUnitTest
```

## Thông tin tác giả và học phần

- **Tác giả:** Chu Đặng Trung Long
- **Mã sinh viên:** K25480106045
- **Lớp:** 59KTP.K01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android)
- **Mã học phần:** TEE0419
