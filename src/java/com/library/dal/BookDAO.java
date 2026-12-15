package com.library.dal;

import com.library.model.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookDAO {

    public List<Book> searchBooks(String keyword, Integer categoryId, boolean includeAllLost) throws SQLException {
        List<Book> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, b.ImageUrl, "
                + "ISNULL(SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS TotalCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'AVAILABLE' THEN 1 ELSE 0 END), 0) AS AvailableCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'LOST' THEN 1 ELSE 0 END), 0) AS LostCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'BORROWED' THEN 1 ELSE 0 END), 0) AS BorrowedCopies, "
                + "ISNULL(MAX(pb.PendingCount), 0) AS PendingCopies "
                + "FROM BOOK b "
                + "JOIN CATEGORY c ON b.CategoryID = c.CategoryID "
                + "LEFT JOIN BOOK_COPY bc ON b.BookID = bc.BookID "
                + "LEFT JOIN (SELECT BookID, COUNT(*) AS PendingCount FROM BORROW WHERE Status = 'PENDING' GROUP BY BookID) pb "
                + "ON b.BookID = pb.BookID "
                + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (b.Title LIKE ? OR b.Author LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND b.CategoryID = ? ");
            params.add(categoryId);
        }

        sql.append("GROUP BY b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, b.ImageUrl ");
        if (!includeAllLost) {
            // Loại bỏ tựa sách khỏi danh mục nếu tất cả bản sao đều đã mất
            sql.append("HAVING COUNT(bc.CopyID) = 0 OR SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END) > 0 ");
        }
        sql.append("ORDER BY b.BookID DESC");

        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof String) {
                    ps.setNString(i + 1, (String) p);
                } else {
                    ps.setInt(i + 1, (Integer) p);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Book findById(int bookId) throws SQLException {
        String sql = "SELECT b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, b.ImageUrl, "
                + "ISNULL(SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS TotalCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'AVAILABLE' THEN 1 ELSE 0 END), 0) AS AvailableCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'LOST' THEN 1 ELSE 0 END), 0) AS LostCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'BORROWED' THEN 1 ELSE 0 END), 0) AS BorrowedCopies, "
                + "ISNULL(MAX(pb.PendingCount), 0) AS PendingCopies "
                + "FROM BOOK b "
                + "JOIN CATEGORY c ON b.CategoryID = c.CategoryID "
                + "LEFT JOIN BOOK_COPY bc ON b.BookID = bc.BookID "
                + "LEFT JOIN (SELECT BookID, COUNT(*) AS PendingCount FROM BORROW WHERE Status = 'PENDING' GROUP BY BookID) pb "
                + "ON b.BookID = pb.BookID "
                + "WHERE b.BookID = ? "
                + "GROUP BY b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, b.ImageUrl";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public String insert(Book book) {
        return insertBooksWithCopies(Collections.singletonList(book), Collections.singletonList(0));
    }

    /**
     * Thêm một hoặc nhiều đầu sách mới kèm số lượng bản sao ban đầu vào kho (chặn trùng Tên + Tác giả).
     */
    public String insertBooksWithCopies(List<Book> books, List<Integer> copyCounts) {
        if (books == null || books.isEmpty()) {
            return "Vui lòng nhập ít nhất 1 đầu sách.";
        }
        String checkSql = "SELECT COUNT(*) FROM BOOK WHERE Title = ? AND Author = ?";
        String insertBookSql = "INSERT INTO BOOK (CategoryID, Title, Author, Description, ImageUrl) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement chk = conn.prepareStatement(checkSql);
                 PreparedStatement psBook = conn.prepareStatement(insertBookSql, Statement.RETURN_GENERATED_KEYS)) {
                for (int idx = 0; idx < books.size(); idx++) {
                    Book book = books.get(idx);
                    int qty = (copyCounts != null && idx < copyCounts.size()) ? Math.max(0, copyCounts.get(idx)) : 0;
                    String title = book.getTitle().trim();
                    String author = book.getAuthor().trim();

                    chk.setNString(1, title);
                    chk.setNString(2, author);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return "Đầu sách \"" + title + "\" của tác giả \"" + author + "\" đã tồn tại!";
                        }
                    }

                    psBook.setInt(1, book.getCategoryId());
                    psBook.setNString(2, title);
                    psBook.setNString(3, author);
                    setNullableNString(psBook, 4, book.getDescription());
                    setNullableNString(psBook, 5, book.getImageUrl());
                    psBook.executeUpdate();

                    int newBookId;
                    try (ResultSet keys = psBook.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không lấy được BookID vừa tạo.");
                        }
                        newBookId = keys.getInt(1);
                    }

                    BookCopyDAO.insertBatchInTransaction(conn, newBookId, qty, 1);
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi thêm đầu sách: " + e.getMessage();
        }
    }

    public String update(Book book) {
        String sql = "UPDATE BOOK SET CategoryID = ?, Title = ?, Author = ?, Description = ?, ImageUrl = ? WHERE BookID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, book.getCategoryId());
            ps.setNString(2, book.getTitle().trim());
            ps.setNString(3, book.getAuthor().trim());
            setNullableNString(ps, 4, book.getDescription());
            setNullableNString(ps, 5, book.getImageUrl());
            ps.setInt(6, book.getBookId());
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy tựa sách!";
        } catch (SQLException e) {
            return "Lỗi cập nhật tựa sách: " + e.getMessage();
        }
    }

    /**
     * Cập nhật thông tin đầu sách và điều chỉnh số lượng bản sao (không tính bản đã mất) về {@code newTotal}.
     * Tăng: tự thêm bản sao AVAILABLE. Giảm: chỉ xóa bản AVAILABLE chưa có lịch sử mượn.
     */
    public String updateWithQuantity(Book book, int newTotal) {
        if (newTotal < 0 || newTotal > 500) {
            return "Tổng số cuốn phải từ 0 đến 500.";
        }
        String updateSql = "UPDATE BOOK SET CategoryID = ?, Title = ?, Author = ?, Description = ?, ImageUrl = ? WHERE BookID = ?";
        String countSql = "SELECT COUNT(*) AS AllCopies, "
                + "ISNULL(SUM(CASE WHEN Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS ActiveCopies "
                + "FROM BOOK_COPY WHERE BookID = ?";
        String deleteSql = "DELETE FROM BOOK_COPY WHERE CopyID IN ("
                + "SELECT TOP (?) bc.CopyID FROM BOOK_COPY bc "
                + "WHERE bc.BookID = ? AND bc.Status = 'AVAILABLE' "
                + "AND NOT EXISTS (SELECT 1 FROM BORROW br WHERE br.CopyID = bc.CopyID) "
                + "ORDER BY bc.CopyID DESC)";

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, book.getCategoryId());
                    ps.setNString(2, book.getTitle().trim());
                    ps.setNString(3, book.getAuthor().trim());
                    setNullableNString(ps, 4, book.getDescription());
                    setNullableNString(ps, 5, book.getImageUrl());
                    ps.setInt(6, book.getBookId());
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return "Không tìm thấy tựa sách!";
                    }
                }

                int allCopies = 0;
                int activeCopies = 0;
                try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                    ps.setInt(1, book.getBookId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            allCopies = rs.getInt("AllCopies");
                            activeCopies = rs.getInt("ActiveCopies");
                        }
                    }
                }

                int diff = newTotal - activeCopies;
                if (diff > 0) {
                    BookCopyDAO.insertBatchInTransaction(conn, book.getBookId(), diff, allCopies + 1);
                } else if (diff < 0) {
                    int toRemove = -diff;
                    int removed;
                    try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                        ps.setInt(1, toRemove);
                        ps.setInt(2, book.getBookId());
                        removed = ps.executeUpdate();
                    }
                    if (removed < toRemove) {
                        conn.rollback();
                        return "Không thể giảm xuống " + newTotal + " cuốn: chỉ còn " + removed
                                + " cuốn đang trong kho và chưa từng được mượn để xóa.";
                    }
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi cập nhật tựa sách: " + e.getMessage();
        }
    }

    public String delete(int bookId) {
        String sql = "DELETE FROM BOOK WHERE BookID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy tựa sách!";
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                return "Không thể xóa tựa sách vì đã có bản sao hoặc phiếu mượn liên quan!";
            }
            return "Lỗi xóa tựa sách: " + e.getMessage();
        }
    }

    private static void setNullableNString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value != null && !value.trim().isEmpty()) {
            ps.setNString(index, value.trim());
        } else {
            ps.setNull(index, java.sql.Types.NVARCHAR);
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getInt("BookID"));
        b.setCategoryId(rs.getInt("CategoryID"));
        b.setCategoryName(rs.getNString("CategoryName"));
        b.setTitle(rs.getNString("Title"));
        b.setAuthor(rs.getNString("Author"));
        b.setDescription(rs.getNString("Description"));
        b.setImageUrl(rs.getNString("ImageUrl"));
        b.setTotalCopies(rs.getInt("TotalCopies"));
        b.setAvailableCopies(rs.getInt("AvailableCopies"));
        b.setLostCopies(rs.getInt("LostCopies"));
        b.setBorrowedCopies(rs.getInt("BorrowedCopies"));
        b.setPendingCopies(rs.getInt("PendingCopies"));
        return b;
    }
}

