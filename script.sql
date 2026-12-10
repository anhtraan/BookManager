-- ============================================================
-- Hệ Thống Quản Lý Thư Viện (LibraryManagement) - SQL Server
-- 5 bảng: CATEGORY, USERS, BOOK, BOOK_COPY, BORROW
-- Không xóa dây chuyền (NO ACTION trên tất cả khóa ngoại)
-- ============================================================

IF DB_ID(N'LibraryDB') IS NULL
BEGIN
    CREATE DATABASE LibraryDB;
END
GO

USE LibraryDB;
GO

-- Xóa bảng theo thứ tự ngược lại nếu chạy lại script
IF OBJECT_ID('dbo.BORROW', 'U') IS NOT NULL DROP TABLE dbo.BORROW;
IF OBJECT_ID('dbo.BOOK_COPY', 'U') IS NOT NULL DROP TABLE dbo.BOOK_COPY;
IF OBJECT_ID('dbo.BOOK', 'U') IS NOT NULL DROP TABLE dbo.BOOK;
IF OBJECT_ID('dbo.USERS', 'U') IS NOT NULL DROP TABLE dbo.USERS;
IF OBJECT_ID('dbo.CATEGORY', 'U') IS NOT NULL DROP TABLE dbo.CATEGORY;
GO

-- 1. Bảng CATEGORY
CREATE TABLE CATEGORY (
    CategoryID   INT IDENTITY(1,1) PRIMARY KEY,
    CategoryName NVARCHAR(100) NOT NULL UNIQUE
);
GO

-- 2. Bảng USERS
CREATE TABLE USERS (
    UserID       INT IDENTITY(1,1) PRIMARY KEY,
    FullName     NVARCHAR(100) NOT NULL,
    PhoneNumber  VARCHAR(15) NOT NULL UNIQUE,
    PasswordHash VARCHAR(255) NOT NULL,
    Role         VARCHAR(10) NOT NULL DEFAULT 'USER' CHECK (Role IN ('USER', 'ADMIN')),
    Status       VARCHAR(10) NOT NULL DEFAULT 'ACTIVE' CHECK (Status IN ('ACTIVE', 'LOCKED')),
    CreatedAt    DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- 3. Bảng BOOK
CREATE TABLE BOOK (
    BookID      INT IDENTITY(1,1) PRIMARY KEY,
    CategoryID  INT NOT NULL,
    Title       NVARCHAR(200) NOT NULL,
    Author      NVARCHAR(100) NOT NULL,
    Description NVARCHAR(1000) NULL,
    CONSTRAINT FK_BOOK_CATEGORY FOREIGN KEY (CategoryID) REFERENCES CATEGORY(CategoryID)
);
GO

-- 4. Bảng BOOK_COPY
CREATE TABLE BOOK_COPY (
    CopyID  INT IDENTITY(1,1) PRIMARY KEY,
    BookID  INT NOT NULL,
    Barcode VARCHAR(50) NOT NULL UNIQUE,
    Status  VARCHAR(10) NOT NULL DEFAULT 'AVAILABLE' CHECK (Status IN ('AVAILABLE', 'BORROWED', 'LOST')),
    CONSTRAINT FK_BOOKCOPY_BOOK FOREIGN KEY (BookID) REFERENCES BOOK(BookID)
);
GO

-- 5. Bảng BORROW
CREATE TABLE BORROW (
    BorrowID    INT IDENTITY(1,1) PRIMARY KEY,
    UserID      INT NOT NULL,
    BookID      INT NOT NULL,
    CopyID      INT NULL,
    RequestDate DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    BorrowDate  DATE NULL,
    DueDate     DATE NULL,
    ReturnDate  DATE NULL,
    RenewCount  INT NOT NULL DEFAULT 0,
    Status      VARCHAR(12) NOT NULL DEFAULT 'PENDING'
                CHECK (Status IN ('PENDING', 'BORROWING', 'RETURNED', 'REJECTED', 'CANCELLED', 'LOST')),
    CONSTRAINT FK_BORROW_USER FOREIGN KEY (UserID) REFERENCES USERS(UserID),
    CONSTRAINT FK_BORROW_BOOK FOREIGN KEY (BookID) REFERENCES BOOK(BookID),
    CONSTRAINT FK_BORROW_COPY FOREIGN KEY (CopyID) REFERENCES BOOK_COPY(CopyID)
);
GO

-- ============================================================
-- DỮ LIỆU MẪU
-- Mật khẩu cho tất cả tài khoản mẫu: 123456
-- SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
-- ============================================================

INSERT INTO CATEGORY (CategoryName) VALUES
(N'Công nghệ thông tin'),
(N'Văn học'),
(N'Kinh tế'),
(N'Kỹ năng sống'),
(N'Khoa học');
GO

INSERT INTO USERS (FullName, PhoneNumber, PasswordHash, Role, Status) VALUES
(N'Nguyễn Văn Thủ Thư', '0900000001', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'ADMIN', 'ACTIVE'),
(N'Trần Minh Anh',       '0911111111', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'USER',  'ACTIVE'),
(N'Lê Hoàng Nam',        '0922222222', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'USER',  'ACTIVE'),
(N'Phạm Quốc Bảo',       '0933333333', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'USER',  'LOCKED'),
(N'Vũ Thu Hà',           '0944444444', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'USER',  'ACTIVE');
GO

INSERT INTO BOOK (CategoryID, Title, Author, Description) VALUES
(1, N'Clean Code - Mã sạch', N'Robert C. Martin', N'Hướng dẫn viết mã nguồn rõ ràng, dễ bảo trì và chuyên nghiệp.'),
(1, N'Lập trình Java Web với Jakarta EE', N'Nguyễn Tiến Dũng', N'Tài liệu thực hành Servlet, JSP và JSTL cho ứng dụng web.'),
(2, N'Nhà Giả Kim', N'Paulo Coelho', N'Hành trình đi tìm vận mệnh và lắng nghe trái tim mình.'),
(2, N'Dế Mèn Phiêu Lưu Ký', N'Tô Hoài', N'Tác phẩm văn học thiếu nhi kinh điển Việt Nam.'),
(3, N'Tư duy nhanh và chậm', N'Daniel Kahneman', N'Khám phá hai hệ thống tư duy chi phối quyết định con người.'),
(4, N'Đắc Nhân Tâm', N'Dale Carnegie', N'Nghệ thuật thu phục lòng người và giao tiếp hiệu quả.');
GO

INSERT INTO BOOK_COPY (BookID, Barcode, Status) VALUES
-- Book 1: 3 cuốn (1 đang mượn, 2 rảnh)
(1, 'BK001-01', 'BORROWED'),
(1, 'BK001-02', 'AVAILABLE'),
(1, 'BK001-03', 'AVAILABLE'),
-- Book 2: 2 cuốn (1 đang mượn, 1 rảnh)
(2, 'BK002-01', 'BORROWED'),
(2, 'BK002-02', 'AVAILABLE'),
-- Book 3: 3 cuốn (1 đang mượn, 2 rảnh)
(3, 'BK003-01', 'BORROWED'),
(3, 'BK003-02', 'AVAILABLE'),
(3, 'BK003-03', 'AVAILABLE'),
-- Book 4: 2 cuốn rảnh
(4, 'BK004-01', 'AVAILABLE'),
(4, 'BK004-02', 'AVAILABLE'),
-- Book 5: 2 cuốn rảnh
(5, 'BK005-01', 'AVAILABLE'),
(5, 'BK005-02', 'AVAILABLE'),
-- Book 6: 2 cuốn rảnh
(6, 'BK006-01', 'AVAILABLE'),
(6, 'BK006-02', 'AVAILABLE');
GO

-- Phiếu mượn mẫu để kiểm thử đủ các trạng thái:
-- UserID = 2 (0911111111) có:
--   1 phiếu BORROWING hạn cuối HÔM NAY (được phép gia hạn)
--   1 phiếu BORROWING sắp đến hạn (còn 1 ngày)
--   1 phiếu BORROWING đã quá hạn 2 ngày
--   1 phiếu PENDING đang chờ duyệt
-- UserID = 3 (0922222222) có:
--   1 phiếu RETURNED (lịch sử đã trả)
INSERT INTO BORROW (UserID, BookID, CopyID, RequestDate, BorrowDate, DueDate, ReturnDate, RenewCount, Status) VALUES
(2, 1, 1,    DATEADD(DAY, -7, CAST(GETDATE() AS DATE)), DATEADD(DAY, -7, CAST(GETDATE() AS DATE)), CAST(GETDATE() AS DATE),                 NULL, 0, 'BORROWING'),
(2, 2, 4,    DATEADD(DAY, -6, CAST(GETDATE() AS DATE)), DATEADD(DAY, -6, CAST(GETDATE() AS DATE)), DATEADD(DAY, 1, CAST(GETDATE() AS DATE)),  NULL, 0, 'BORROWING'),
(2, 3, 6,    DATEADD(DAY, -9, CAST(GETDATE() AS DATE)), DATEADD(DAY, -9, CAST(GETDATE() AS DATE)), DATEADD(DAY, -2, CAST(GETDATE() AS DATE)), NULL, 0, 'BORROWING'),
(2, 4, NULL, CAST(GETDATE() AS DATE),                   NULL,                                      NULL,                                      NULL, 0, 'PENDING'),
(3, 5, 11,   DATEADD(DAY, -10, CAST(GETDATE() AS DATE)),DATEADD(DAY, -10, CAST(GETDATE() AS DATE)),DATEADD(DAY, -3, CAST(GETDATE() AS DATE)), DATEADD(DAY, -4, CAST(GETDATE() AS DATE)), 0, 'RETURNED');
GO

