# ⚔️ TuTienPlugin v7.7.5 — FREE (Free Perpetual)

> **Plugin RPG Tu Tiên cho Minecraft Paper 1.21.1+ (Java 21+)**  
> Bản mã nguồn mở miễn phí vĩnh viễn — Tích hợp đầy đủ Cảnh Giới, Linh Căn, Tư Chất, Pháp Bảo, Linh Thảo, Linh Sủng, Tông Môn, Bách Nghệ và Cơ Duyên.

---

## 📜 Giấy Phép Sử Dụng (License)

Dự án được phát hành theo giấy phép **Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)**:

* ✅ **ĐƯỢC PHÉP:** Tải xuống mã nguồn, biên dịch, sử dụng và tự do chỉnh sửa (custom) cho máy chủ cá nhân/cộng đồng phi thương mại.
* ❌ **KHÔNG ĐƯỢC PHÉP (NON-COMMERCIAL):** Nghiêm cấm mua bán lại mã nguồn/file JAR hoặc phân phối nhằm mục đích thương mại.
* 📌 **Ghi nhận tác giả:** Hanita - Phạm Ngọc Tài Anh (`TuTienPlugin`).

Xem chi tiết tại [LICENSE](LICENSE) và thay đổi mới nhất tại [CHANGELOG.md](CHANGELOG.md).

---

## 🌟 Tính Năng Nổi Bật & Cập Nhật v7.7.5

* **Menu Tu Tiên Tổng Hợp (`/tutien`, `/tutien menu`) & Admin Dashboard (`/ttadmin`, `/ttadmin gui`):** Thao tác hầu hết tính năng, quản lý người chơi, phát vật phẩm, ép đột phá chỉ bằng click chuột; lệnh chat `/ttadmin set|give` hỗ trợ thứ tự tham số linh hoạt + TabComplete đầy đủ.
* **Cân Bằng Tu Luyện Theo Tư Chất & Linh Căn:** Giảm tốc độ tu luyện mặc định để tăng chiều sâu cày cuốc, kết hợp chỉ số Tư Chất (`1–100`), Linh Căn, Tộc, Tông Môn, Động Phủ, Công Pháp và Bản Mệnh Châu.
* **Tông Môn 2.0 + Viền Lãnh Địa + PlaceholderAPI (`/tongmon`, `/tongmon gui`):** Claim đất kèm cột/viền hạt particle trực quan (`/tongmon dat chiem`, `/tongmon dat vien`), ActionBar vào/ra lãnh địa và bộ placeholder `%tutien_tongmon_*%`, `%tutien_tongmon_top_<1..10>_*%`.
* **Pháp Bảo Phân Bậc Thực Chất & Drop Chuẩn MythicMobs:** Tắt rơi từ mob vanilla (`allow-vanilla-mobs: false`), chỉ rơi từ MythicMobs được cấu hình; từng phẩm giai (`DIA_PHAM` → `TIEN_PHAM`) trực tiếp nhân sức mạnh, thời lượng, bán kính kỹ năng và yêu cầu cảnh giới.
* **Linh Thảo Hologram Màu & Thu Hoạch Nhanh:** `TextDisplay` hologram màu sắc theo chủng loại trên cây dã ngoại/cây trồng, hiển thị % sinh trưởng/hồi chiêu, chuột phải hái cây chín và dọn hologram tự động khi tắt server.
* **Linh Sủng AI Chiến Đấu Mới (`/trieuthu [cong|thu|nghi]`):** Loại bỏ hoàn toàn mob `ENDER_DRAGON`, chủ động bám mục tiêu khi được ra lệnh hoặc khi chủ nhân giao chiến và tự tung chiêu thức có sẵn ngay cả khi không cài MythicMobs.
* **Hệ Thống Độ Kiếp Điện Ảnh, Tâm Ma, Dị Hỏa/Thần Lôi, Động Phủ, Bách Nghệ & Bảo Vệ Dữ Liệu:** Đồng bộ dữ liệu `.bak`, auto-migration và túi trữ vật 54 ô (`/tuitutien`).

---

## 🛠️ Hướng Dẫn Biên Dịch & Cài Đặt

### Yêu Cầu Môi Trường
* **Java Development Kit (JDK):** Java **21** trở lên.
* **Apache Maven:** 3.8.0+.
* **Minecraft Server:** Paper / Purpur **1.21.1+**.

### Các Bước Biên Dịch
```bash
git clone https://github.com/taianh20102011/Tutien-source-free.git
cd Tutien-source-free
mvn clean package -DskipTests
```

File JAR sau khi build nằm tại: `target/TuTienPlugin-free-7.7.5.jar`

---

## 🎮 Danh Sách Lệnh Chính

| Lệnh | Mô tả |
| :--- | :--- |
| `/tutien` (`/tt`) `[menu\|chon\|dao\|info]` | Mở Menu Tu Tiên Tổng Hợp hoặc xem thông tin / chọn phái / chọn đạo |
| `/tuitutien` (`/ttbag`) | Mở Túi Đồ Trữ Vật 54 ô (kèm tiến độ Nhiệm Vụ Đột Phá) |
| `/tongmon` `[gui\|tao\|dat\|kho\|lienminh]` | Giao diện & quản lý Tông Môn, claim lãnh địa, bật tắt viền |
| `/trieuthu` `[cong\|thu\|nghi]` | Triệu hồi & ra lệnh chiến đấu cho Linh Sủng |
| `/dotpha` / `/vuottamma` | Bắt đầu Thiên Kiếp Lôi Đình / Khiêu chiến Tâm Ma |
| `/thiendinh` / `/dongphu` | Thiền định nạp khí / Vào Động Phủ & Dược Viên |
| `/uyap` / `/dihoa` / `/thanloi` | Phóng thích Uy Áp / Điều khiển Dị Hỏa & Thần Lôi |
| `/luyen` / `/renduc` / `/cuonghoa` | Luyện đan dược / Rèn đúc & Cường hóa Pháp Bảo |
| `/bachnghe` / `/coduyen` / `/congphap` | Hệ thống Bách Nghệ, Cơ Duyên và Công Pháp |
| `/ttadmin` `[gui\|set\|give\|dotpha\|...]` | Bảng điều khiển & lệnh quản trị Admin |
