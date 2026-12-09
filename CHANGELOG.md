# ⚔️ TuTienPlugin v7.7.5 — Changelog

## 1. Cân Bằng Tốc Độ Tu Luyện & Hệ Thống Tư Chất
- **Giảm tốc độ tu luyện tổng thể** (`config.yml`):
  - `cultivation.global-lk-rate-multiplier`: `0.40`
  - `cultivation.stage-lk-rate-nerf`: `0.94` (cảnh giới càng cao tốc độ hấp thu càng chậm dần)
  - `cultivation.linh-khi-per-mob`: `35`
  - `cultivation.meditation.base-percent`: `0.0012` (cáp tối đa `0.0040`, Động Phủ x1.8)
- **Thêm chỉ số Tư Chất (`1 – 100`)**:
  - Lưu trữ bền vững trong dữ liệu người chơi (`PlayerData` / `PlayerDataManager`), nhân tốc độ tu luyện từ `0.55x` đến `2.10x`.
  - Hiển thị trong `/tutien info`, thông báo giám định ban đầu, hồ sơ GUI và Admin GUI.
- **Tối ưu hệ số Linh Căn** (`LinhCanGrade`):
  - Thiên Linh Căn `2.20x` · Nhị Linh Căn `1.55x` · Chân Linh Căn `1.15x` · Tứ/Tam Linh Căn `0.80x` · Ngụy Linh Căn `0.45x`.
- Kết hợp đồng bộ với hệ số **Tộc**, **Tông Môn**, **Công Pháp**, **Bản Mệnh Châu** và **Season**.

## 2. Nâng Cấp Tông Môn (PlaceholderAPI + Claim Viền + GUI)
- **PlaceholderAPI Tông Môn & Tu Luyện** (`TuTienPlaceholderExpansion`):
  - Hỗ trợ bộ `%tutien_tongmon_*%`, bảng xếp hạng `%tutien_tongmon_top_<1..10>_*%`, cùng `%tutien_tuchat*` và `%tutien_lk_speed%`.
- **Đánh dấu phạm vi lãnh địa Tông Môn** (`TongMonLandManager`):
  - Hiển thị cột góc & đường viền hạt particle quanh phạm vi lãnh địa, kèm ActionBar thông báo khi bước vào/rời lãnh địa.
  - Thêm lệnh `/tongmon dat chiem [bán_kính]` và `/tongmon dat vien` để bật/tắt viền trực quan.
- **Giao diện Tông Môn** (`TongMonGUI`):
  - Gõ `/tongmon` hoặc `/tongmon gui` để mở menu xem tông môn chiêu mộ, xin gia nhập, quản lý kho linh thạch, địa bàn, viền lãnh địa và liên minh.

## 3. Sửa Cơ Chế Rơi Pháp Bảo (Tắt Drop Quái Vanilla)
- Tắt hoàn toàn rơi Pháp Bảo từ mob vanilla (`phabao.drops.allow-vanilla-mobs: false`).
- Chỉ cho phép rơi Pháp Bảo từ các **MythicMobs được chỉ định** trong mục `phabao.drops.mythic-mobs` của `config.yml` (kèm giới hạn min/max phẩm giai cho từng boss/mob).

## 4. Phân Bậc Thực Chất Cho Pháp Bảo
- **Phân tầng sức mạnh thật** (`PhaBaoTier` & `PhaBaoManager`):
  - Mỗi bậc (`DIA_PHAM` → `TIEN_PHAM`) trực tiếp nhân hệ số uy lực kỹ năng (`abilityPowerMult`), thời lượng hiệu ứng (`durationMult`), hiệu dụng giáp/phản đòn/hồi máu (`utilityMult`), bán kính (`radiusBonus`) và yêu cầu cảnh giới (`minStage`).
- **Giới hạn phẩm giai tối thiểu theo loại Pháp Bảo** (`PhaBaoType.minTier`):
  - Các Pháp Bảo cấp cao (như Đế Phẩm / Tiên Phẩm / Thượng Phẩm) không còn rơi ra ở bậc Địa Phẩm hay Hạ Phẩm gây lệch tên và sức mạnh.

## 5. Tối Ưu Hệ Thống Linh Thảo (Hologram Màu & Thu Hoạch Nhanh)
- **Hologram `TextDisplay` trên đầu cây** (`HerbManager`):
  - Hiển thị tên cây, màu sắc tượng trưng theo từng loại thảo dược, cấp độ yêu cầu, phần trăm sinh trưởng hoặc thời gian hồi chiêu, kèm hiệu ứng `Particle.DUST`.
- **Thu hoạch mượt hơn**:
  - Chuột phải trực tiếp vào cây trồng đã chín để thu hoạch ngay; giữ Shift để thu hoạch nhanh phạm vi ngắn; vật phẩm rơi phát sáng rõ tên.
  - Tự động dọn sạch hologram khi tắt/reload server.

## 6. Sửa & Nâng Cấp Linh Sủng (Pets)
- **Loại bỏ toàn bộ pet `ENDER_DRAGON`** trong `config.yml`, `TT_Pets.yml` và `TuTienPetGUI`:
  - Thay bằng các mob bay gọn và ổn định hơn (`PHANTOM`, `VEX`, `BLAZE`, `BREEZE`).
- **Tối ưu AI chiến đấu** (`PetSummon`):
  - Khi ra lệnh tấn công (`/trieuthu cong|thu|nghi`) hoặc khi chủ nhân tấn công/bị tấn công ở chế độ chiến đấu, linh sủng chủ động truy đuổi mục tiêu, đánh thường và tự động tung chiêu thức có sẵn (hoạt động cả khi server không cài MythicMobs) thay vì đứng yên.

## 7. Tối Ưu Lệnh Admin (`/ttadmin`)
- **Bảng Điều Khiển Admin GUI** (`AdminGUI`):
  - Gõ `/ttadmin` hoặc `/ttadmin gui` để mở giao diện quản lý server và từng người chơi bằng chuột (Max LK, ép đột phá, nâng cảnh giới, phát Đột Phá Lệnh, Đá Bảo Hộ, Pháp Bảo theo bậc, Tư Chất, Linh Căn, Tộc, hạt giống...).
- **Lệnh chat linh hoạt & TabComplete thông minh** (`AdminCommand`):
  - Hỗ trợ cả hai thứ tự tham số cho `/ttadmin set` và `/ttadmin give` (`<player> <loại>` hoặc `<loại> <player>`).
  - Thêm `/ttadmin set tuchat`, `/ttadmin give dabaoho`, `/ttadmin give token`, dùng `addRawLinhKhi` khi admin cộng LK, và bổ sung gợi ý Tab đầy đủ cho các lệnh phụ (`gui`, `vuon`, `thao`, `dotpha_token`, `bidong_sach`, `worldboss`, `bloodmoon`...).

## 8. Menu Tu Tiên Tổng Hợp Trong Game
- **Menu trung tâm** (`TuTienMainMenuGUI`):
  - Gõ `/tutien` hoặc `/tutien menu` để mở giao diện tổng hợp truy cập nhanh tu luyện, đột phá, chọn Môn Phái (`/tutien chon`), chọn Đạo Hướng (`/tutien dao`), Tông Môn, Linh Sủng, Túi Tu Tiên, Pháp Bảo... mà không cần nhớ nhiều câu lệnh.

---
- **Build Artifact**: `target/TuTienPlugin-free-7.7.5.jar`
