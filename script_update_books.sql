-- ============================================================
-- Cập nhật database LibraryDB ĐÃ TỒN TẠI (không xóa dữ liệu mượn/trả):
--   1. Thêm cột BOOK.ImageUrl (ảnh bìa)
--   2. Gắn ảnh bìa cho các tựa sách mẫu có sẵn
--   3. Thêm các tựa sách mẫu còn thiếu (tổng 48 tựa) + 2 bản sao/tựa
-- Có thể chạy lại nhiều lần an toàn.
-- Cài mới từ đầu thì chỉ cần chạy script.sql.
-- ============================================================

USE LibraryDB;
GO

IF COL_LENGTH('dbo.BOOK', 'ImageUrl') IS NULL
    ALTER TABLE dbo.BOOK ADD ImageUrl NVARCHAR(500) NULL;
GO

MERGE dbo.BOOK AS t
USING (VALUES
(1, N'Clean Code - Mã sạch', N'Robert C. Martin', N'Hướng dẫn viết mã nguồn rõ ràng, dễ bảo trì và chuyên nghiệp.', 'images/books/book-01.jpg'),
(1, N'Lập trình Java Web với Jakarta EE', N'Nguyễn Tiến Dũng', N'Tài liệu thực hành Servlet, JSP và JSTL cho ứng dụng web.', NULL),
(2, N'Nhà Giả Kim', N'Paulo Coelho', N'Hành trình đi tìm vận mệnh và lắng nghe trái tim mình.', 'images/books/book-03.jpg'),
(2, N'Dế Mèn Phiêu Lưu Ký', N'Tô Hoài', N'Tác phẩm văn học thiếu nhi kinh điển Việt Nam.', 'images/books/book-04.jpg'),
(3, N'Tư duy nhanh và chậm', N'Daniel Kahneman', N'Khám phá hai hệ thống tư duy chi phối quyết định con người.', 'images/books/book-05.jpg'),
(4, N'Đắc Nhân Tâm', N'Dale Carnegie', N'Nghệ thuật thu phục lòng người và giao tiếp hiệu quả.', 'images/books/book-06.jpg'),
(1, N'Lập trình viên thực dụng (The Pragmatic Programmer)', N'Andrew Hunt, David Thomas', N'Những nguyên tắc và thói quen giúp trở thành lập trình viên chuyên nghiệp.', 'images/books/book-07.jpg'),
(1, N'Design Patterns - Các mẫu thiết kế hướng đối tượng', N'Erich Gamma và cộng sự', N'23 mẫu thiết kế kinh điển trong lập trình hướng đối tượng.', 'images/books/book-08.jpg'),
(1, N'Refactoring - Cải tiến mã nguồn', N'Martin Fowler', N'Kỹ thuật tái cấu trúc mã nguồn mà không làm thay đổi hành vi.', 'images/books/book-09.jpg'),
(1, N'Introduction to Algorithms - Nhập môn thuật toán', N'Thomas H. Cormen', N'Giáo trình kinh điển về cấu trúc dữ liệu và giải thuật.', 'images/books/book-10.jpg'),
(1, N'Head First Java', N'Kathy Sierra, Bert Bates', N'Học Java trực quan, dễ hiểu dành cho người mới bắt đầu.', 'images/books/book-11.jpg'),
(1, N'Effective Java', N'Joshua Bloch', N'Các thực hành tốt nhất khi lập trình với ngôn ngữ Java.', 'images/books/book-12.jpg'),
(1, N'Code Complete', N'Steve McConnell', N'Cẩm nang toàn diện về kỹ thuật xây dựng phần mềm.', 'images/books/book-13.jpg'),
(1, N'Clean Architecture - Kiến trúc sạch', N'Robert C. Martin', N'Nguyên tắc thiết kế kiến trúc phần mềm bền vững.', 'images/books/book-14.jpg'),
(1, N'Cracking the Coding Interview', N'Gayle Laakmann McDowell', N'189 câu hỏi và lời giải giúp chinh phục phỏng vấn lập trình.', 'images/books/book-15.jpg'),
(1, N'Thần thoại tháng người (The Mythical Man-Month)', N'Frederick P. Brooks', N'Những bài học kinh điển về quản lý dự án phần mềm.', 'images/books/book-16.jpg'),
(2, N'Tôi thấy hoa vàng trên cỏ xanh', N'Nguyễn Nhật Ánh', N'Câu chuyện tuổi thơ trong trẻo ở một làng quê nghèo miền Trung.', 'images/books/book-17.jpg'),
(2, N'Mắt biếc', N'Nguyễn Nhật Ánh', N'Mối tình đơn phương day dứt của Ngạn dành cho Hà Lan.', 'images/books/book-18.jpg'),
(2, N'Truyện Kiều', N'Nguyễn Du', N'Kiệt tác thơ lục bát về cuộc đời truân chuyên của Thúy Kiều.', 'images/books/book-20.jpg'),
(2, N'Rừng Na Uy', N'Haruki Murakami', N'Câu chuyện về tuổi trẻ, tình yêu và mất mát ở Tokyo thập niên 60.', 'images/books/book-21.jpg'),
(2, N'Ông già và biển cả', N'Ernest Hemingway', N'Cuộc chiến bền bỉ của ông lão đánh cá với con cá kiếm khổng lồ.', 'images/books/book-22.jpg'),
(2, N'Hoàng tử bé', N'Antoine de Saint-Exupéry', N'Câu chuyện triết lý nhẹ nhàng về tình bạn và tình yêu thương.', 'images/books/book-23.jpg'),
(2, N'Trăm năm cô đơn', N'Gabriel García Márquez', N'Bảy thế hệ dòng họ Buendía ở ngôi làng Macondo huyền thoại.', 'images/books/book-24.jpg'),
(2, N'Giết con chim nhại', N'Harper Lee', N'Câu chuyện về công lý và lòng trắc ẩn qua đôi mắt trẻ thơ.', 'images/books/book-25.jpg'),
(2, N'1984', N'George Orwell', N'Tiểu thuyết phản địa đàng về một xã hội bị giám sát toàn diện.', 'images/books/book-26.jpg'),
(2, N'Những người khốn khổ', N'Victor Hugo', N'Bản anh hùng ca về số phận con người và lòng nhân ái.', 'images/books/book-27.jpg'),
(3, N'Cha giàu cha nghèo', N'Robert T. Kiyosaki', N'Những bài học về tiền bạc và tư duy tài chính cá nhân.', 'images/books/book-28.jpg'),
(3, N'Nhà đầu tư thông minh', N'Benjamin Graham', N'Kinh thánh của đầu tư giá trị trên thị trường chứng khoán.', 'images/books/book-29.jpg'),
(3, N'Từ tốt đến vĩ đại', N'Jim Collins', N'Vì sao một số công ty bứt phá còn số khác thì không.', 'images/books/book-30.jpg'),
(3, N'Khởi nghiệp tinh gọn', N'Eric Ries', N'Phương pháp xây dựng doanh nghiệp khởi nghiệp hiệu quả.', 'images/books/book-31.jpg'),
(3, N'Từ 0 đến 1 (Zero to One)', N'Peter Thiel', N'Ghi chép về khởi nghiệp và cách xây dựng tương lai.', 'images/books/book-32.jpg'),
(3, N'Kinh tế học hài hước (Freakonomics)', N'Steven D. Levitt, Stephen J. Dubner', N'Góc nhìn kinh tế học thú vị về những hiện tượng đời thường.', 'images/books/book-33.jpg'),
(3, N'Chiến lược đại dương xanh', N'W. Chan Kim, Renée Mauborgne', N'Tạo ra khoảng trống thị trường thay vì cạnh tranh trực diện.', 'images/books/book-34.jpg'),
(3, N'Bí mật tư duy triệu phú', N'T. Harv Eker', N'Thay đổi tư duy về tiền bạc để đạt tự do tài chính.', 'images/books/book-35.jpg'),
(3, N'Người giàu có nhất thành Babylon', N'George S. Clason', N'Những nguyên tắc quản lý tài chính vượt thời gian.', 'images/books/book-36.jpg'),
(4, N'7 thói quen hiệu quả', N'Stephen R. Covey', N'Bảy thói quen giúp phát triển bản thân và thành công bền vững.', 'images/books/book-37.jpg'),
(4, N'Thay đổi tí hon, hiệu quả bất ngờ (Atomic Habits)', N'James Clear', N'Cách xây dựng thói quen tốt và loại bỏ thói quen xấu.', 'images/books/book-38.jpg'),
(4, N'Đời ngắn đừng ngủ dài', N'Robin Sharma', N'Những lời khuyên giản dị để sống một cuộc đời ý nghĩa.', 'images/books/book-39.jpg'),
(4, N'Nghĩ giàu và làm giàu', N'Napoleon Hill', N'13 nguyên tắc dẫn đến thành công và giàu có.', 'images/books/book-40.jpg'),
(4, N'Sức mạnh của thói quen', N'Charles Duhigg', N'Khoa học đằng sau cách thói quen hình thành và thay đổi.', 'images/books/book-41.jpg'),
(4, N'Quẳng gánh lo đi và vui sống', N'Dale Carnegie', N'Phương pháp vượt qua lo âu để sống vui vẻ hơn.', 'images/books/book-42.jpg'),
(4, N'Sức mạnh của hiện tại', N'Eckhart Tolle', N'Hướng dẫn sống trọn vẹn trong khoảnh khắc hiện tại.', 'images/books/book-44.jpg'),
(5, N'Lược sử thời gian', N'Stephen Hawking', N'Từ Vụ Nổ Lớn đến lỗ đen, giải thích vũ trụ cho mọi người.', 'images/books/book-45.jpg'),
(5, N'Sapiens: Lược sử loài người', N'Yuval Noah Harari', N'Hành trình tiến hóa của loài người từ thời đồ đá đến hiện đại.', 'images/books/book-46.jpg'),
(5, N'Vũ trụ (Cosmos)', N'Carl Sagan', N'Khám phá vũ trụ và vị trí của con người trong đó.', 'images/books/book-47.jpg'),
(5, N'Gen vị kỷ', N'Richard Dawkins', N'Góc nhìn tiến hóa lấy gen làm trung tâm.', 'images/books/book-48.jpg'),
(5, N'Súng, vi trùng và thép', N'Jared Diamond', N'Vì sao các nền văn minh phát triển không đồng đều.', 'images/books/book-49.jpg'),
(5, N'Nguồn gốc các loài', N'Charles Darwin', N'Tác phẩm đặt nền móng cho thuyết tiến hóa bằng chọn lọc tự nhiên.', 'images/books/book-50.jpg')
) AS s (CategoryID, Title, Author, Description, ImageUrl)
ON t.Title = s.Title
WHEN MATCHED AND t.ImageUrl IS NULL AND s.ImageUrl IS NOT NULL THEN
    UPDATE SET ImageUrl = s.ImageUrl
WHEN NOT MATCHED BY TARGET THEN
    INSERT (CategoryID, Title, Author, Description, ImageUrl)
    VALUES (s.CategoryID, s.Title, s.Author, s.Description, s.ImageUrl);
GO

-- Tựa sách chưa có bản sao nào: tạo 2 bản sao rảnh
INSERT INTO BOOK_COPY (BookID, Barcode, Status)
SELECT b.BookID, CONCAT('BK', FORMAT(b.BookID, '000'), '-0', n.n), 'AVAILABLE'
FROM BOOK b CROSS JOIN (VALUES (1), (2)) AS n(n)
WHERE NOT EXISTS (SELECT 1 FROM BOOK_COPY c WHERE c.BookID = b.BookID)
  AND NOT EXISTS (SELECT 1 FROM BOOK_COPY c2 WHERE c2.Barcode = CONCAT('BK', FORMAT(b.BookID, '000'), '-0', n.n));
GO