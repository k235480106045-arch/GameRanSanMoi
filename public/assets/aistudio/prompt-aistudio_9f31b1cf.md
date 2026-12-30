# Prompt dùng cho Google AI Studio

Hãy tạo một ứng dụng Android gốc bằng Kotlin và Jetpack Compose: game "Rắn săn mồi".

## Giao diện (tiếng Việt, khóa màn hình dọc)
1. Màn hình chính: tên game, điểm cao nhất, chọn mức độ (Dễ, Vừa, Khó), nút "Chơi".
2. Màn hình chơi: thanh trên hiển thị điểm, điểm cao và nút "Tạm dừng"; khung chơi là lưới 20 x 20 ô, có viền rõ; bên dưới là 4 nút mũi tên lớn.
3. Hộp thoại "Kết thúc": điểm vừa đạt, điểm cao nhất, nút "Chơi lại" và "Về màn hình chính".

Phong cách: nền tối, rắn màu xanh lá (đầu đậm hơn thân), mồi màu đỏ. Bố cục vừa nhiều cỡ màn hình, không bị tai thỏ hay thanh hệ thống che.

## Luật chơi
- Rắn bắt đầu dài 3 ô, ở giữa khung, đi sang phải.
- Điều khiển bằng nút mũi tên hoặc vuốt trên khung chơi.
- Không được quay ngược 180 độ, kể cả khi bấm hai nút rất nhanh trong cùng một nhịp.
- Ăn mồi: dài thêm 1 ô, cộng 10 điểm. Mồi mới xuất hiện ngẫu nhiên ở ô không có rắn.
- Đâm vào tường hoặc thân mình thì thua. Lấp đầy khung thì thắng.
- Thời gian mỗi bước: Dễ 250 ms, Vừa 170 ms, Khó 110 ms. Cứ 5 mồi thì nhanh thêm 5 ms, tối thiểu 70 ms.

## Yêu cầu kỹ thuật
- Tách logic game (ViewModel và trạng thái) khỏi phần giao diện.
- Lưu điểm cao nhất riêng cho từng mức độ, không mất khi đóng ứng dụng.
- Tự tạm dừng khi ứng dụng chuyển xuống nền.
- Chạy hoàn toàn offline, không dùng Gemini API, không cần khóa API hay quyền đặc biệt.
- Dự án phải mở và build được bằng Android Studio bản ổn định mới nhất.

## File README.md
Viết bằng tiếng Việt, gồm:
- Tên ứng dụng: Rắn săn mồi
- Ý tưởng và các chức năng chính (chỉ ghi chức năng thực sự có trong mã nguồn)
- Cách chạy bằng Android Studio
- Tác giả: Chu Đặng Trung Long, mã sinh viên K25480106045, lớp 59KMT
- Học phần: Phát triển ứng dụng trên thiết bị di động (Android), mã TEE0419
