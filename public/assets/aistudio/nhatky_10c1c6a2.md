# Nhật ký thực hiện: Game Rắn săn mồi

- Họ tên: Chu Đặng Trung Long
- Mã sinh viên: K235480106045
- Lớp: 59KMT

## 1. Ý tưởng và yêu cầu

Em làm game Rắn săn mồi cho Android: điều khiển rắn ăn mồi để tăng điểm, đâm vào tường hoặc thân thì thua. Yêu cầu: 3 mức độ, lưu điểm cao, điều khiển bằng nút hoặc vuốt, chơi offline.

## 2. Xây dựng prompt

Em đưa đề bài cho Claude, chọn ý tưởng rắn săn mồi trong các gợi ý, sau đó Claude soạn prompt dưới đây để dùng trong AI Studio.

<details>
<summary>Prompt dùng trong AI Studio</summary>

````text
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
- Tác giả: Chu Đặng Trung Long, mã sinh viên K235480106045, lớp 59KMT
- Học phần: Phát triển ứng dụng trên thiết bị di động (Android), mã TEE0419
````

</details>

## 3. Chuẩn bị công cụ

Em tải Android Studio, Git và các thành phần SDK.

<<img width="1878" height="925" alt="00-tai-android-studio" src="https://github.com/user-attachments/assets/2b4aba3b-7e01-4b32-9402-ff8ace044156" />
>

<<img width="1876" height="915" alt="00-tai-git" src="https://github.com/user-attachments/assets/0714f672-2437-49b5-8275-ddbbbec0e085" />
>

<<img width="897" height="672" alt="00-cai-dat-sdk" src="https://github.com/user-attachments/assets/5bceb2cb-4dfa-47f6-9b71-b0e6231c7af3" />
>

## 4. Sinh mã nguồn bằng Google AI Studio

Em chọn "Build an Android app", đính kèm file prompt và cho AI Studio sinh mã.

<<img width="1873" height="922" alt="02-aistudio-sinh-code" src="https://github.com/user-attachments/assets/363f4976-e93e-43e9-8ca6-683ba22b8697" />
>

Sau đó em yêu cầu chỉnh sửa thêm. AI Studio bổ sung 6 loại rắn mở khóa theo điểm cao. Em tiếp tục yêu cầu: điểm mở khóa chỉ tính trong một lần chơi, cứ ăn 5 quả nhỏ thì có 1 quả to (quả nhỏ 5 điểm, quả to 10 điểm), đổi mốc nhận rắn mới thành 100, 200.

<<img width="1877" height="912" alt="02-aistudio-chinh-sua" src="https://github.com/user-attachments/assets/c32489a0-914d-45a9-940a-5cd605fb8263" />
>

## 5. Đưa mã nguồn lên GitHub

Em dùng chức năng GitHub sync của AI Studio, repo `k235480106045-arch/GameRanSanMoi`.

<<img width="1879" height="918" alt="03-push-github" src="https://github.com/user-attachments/assets/bf2c761a-cfdc-4934-86e9-9f0924a11562" />
>

## 6. Clone và biên dịch bằng Android Studio

Em clone repo về Android Studio và chờ Gradle đồng bộ.

<<img width="1385" height="979" alt="04-clone-android-studio" src="https://github.com/user-attachments/assets/1296a313-a3a2-4001-bcfc-0d4cf0ba4619" />
>

Build APK thành công (Gradle build xong sau khoảng 2 phút).

<<img width="1919" height="1079" alt="04-android-studio-build" src="https://github.com/user-attachments/assets/1d805e9e-72a4-4f69-bd42-d5deb85c766e" />
>

## 7. Chạy thử ứng dụng

Máy ảo của Android Studio (Medium Phone API 37.0) không khởi động được vì ổ C: không đủ dung lượng:

<<img width="1919" height="1079" alt="04-loi-may-ao" src="https://github.com/user-attachments/assets/6e9ff09b-be29-431a-8b98-5049c7052c67" />
>

Vì vậy em chạy thử trên máy ảo trong trình duyệt của Google AI Studio. Ảnh dưới là màn hình kết thúc khi rắn đâm vào tường.

<<img width="335" height="727" alt="image" src="https://github.com/user-attachments/assets/987e4905-6eea-45f0-91e0-3c6fe1dcdfbd" />
>
