# LibraryManagement - Hướng dẫn chạy trên MacBook (Docker) & Windows (SQL Server)

## 1. Chạy trên MacBook bằng Docker (khuyên dùng)

### Cách A: Chạy toàn bộ Web + SQL Server bằng Docker
Trong thư mục `LibraryManagement`, chạy:
```bash
docker compose up --build
```
- Lần đầu chạy sẽ tự khởi tạo database `LibraryDB` và dữ liệu mẫu từ `script.sql`.
- Truy cập ứng dụng tại: `http://localhost:8080/LibraryManagement`
- Múi giờ container được đặt mặc định là `Asia/Ho_Chi_Minh` (`UTC+7`) để `GETDATE()` khớp với Windows.
- (Tuỳ chọn) Copy `.env.example` thành `.env` nếu muốn đổi port, mật khẩu `sa`, hoặc dùng `mcr.microsoft.com/azure-sql-edge` trên Apple Silicon.

### Cách B: Chỉ chạy SQL Server bằng Docker + chạy Web bằng NetBeans/Tomcat trên MacBook
```bash
docker compose up -d sqlserver db-init
```
Sau đó mở project trong NetBeans và nhấn **Run** (cấu hình mặc định trong `src/java/db.properties` kết nối sẵn tới `localhost:1433`).

---

## 2. Chạy trên Windows với SQL Server + NetBeans/Tomcat

1. Mở **SQL Server Management Studio (SSMS)** trên Windows và chạy file `script.sql` để tạo database `LibraryDB`.
   - Nếu đã có `LibraryDB` từ phiên bản cũ (6 tựa sách, chưa có ảnh bìa), chạy `script_update_books.sql` để thêm cột ảnh bìa và đủ 48 tựa sách mà không mất dữ liệu mượn/trả.
2. Kiểm tra thông tin kết nối trong `src/java/db.properties`:
   - Mặc định: `DB_SERVER=localhost`, `DB_PORT=1433`, `DB_NAME=LibraryDB`, `DB_USERNAME=sa`, `DB_PASSWORD=Bboytqa1@`.
   - Nếu SQL Server trên Windows dùng mật khẩu khác, port khác, hoặc **SQL Server Express** (`SQLEXPRESS`), tạo file `src/java/db.local.properties` (hoặc sửa `src/java/db.properties`), ví dụ:
     ```properties
     DB_SERVER=localhost
     DB_INSTANCE=SQLEXPRESS
     DB_USERNAME=sa
     DB_PASSWORD=mat_khau_cua_ban
     ```
3. Mở project `LibraryManagement` bằng NetBeans (Tomcat 10.1, JDK 17) và nhấn **Run**.

---

## 3. Thứ tự ưu tiên cấu hình DB (`DBContext`)
1. Biến môi trường (`DB_URL`, `DB_SERVER`, `DB_PORT`, `DB_INSTANCE`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_ENCRYPT`, `DB_TRUST_CERT`)
2. JVM System Properties (`-DDB_SERVER=...`)
3. `src/java/db.local.properties` (tuỳ chọn, cấu hình riêng cho từng máy)
4. `src/java/db.properties` (cấu hình mặc định dùng chung)
