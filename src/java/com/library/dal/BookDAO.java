package com.library.dal;

import com.library.model.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> searchBooks(String keyword, Integer categoryId, boolean includeAllLost) throws SQLException {
        List<Book> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, "
                + "ISNULL(SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS TotalCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'AVAILABLE' THEN 1 ELSE 0 END), 0) AS AvailableCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'LOST' THEN 1 ELSE 0 END), 0) AS LostCopies "
                + "FROM BOOK b "
                + "JOIN CATEGORY c ON b.CategoryID = c.CategoryID "
                + "LEFT JOIN BOOK_COPY bc ON b.BookID = bc.BookID "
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

        sql.append("GROUP BY b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description ");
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
        String sql = "SELECT b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description, "
                + "ISNULL(SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS TotalCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'AVAILABLE' THEN 1 ELSE 0 END), 0) AS AvailableCopies, "
                + "ISNULL(SUM(CASE WHEN bc.Status = 'LOST' THEN 1 ELSE 0 END), 0) AS LostCopies "
                + "FROM BOOK b "
                + "JOIN CATEGORY c ON b.CategoryID = c.CategoryID "
                + "LEFT JOIN BOOK_COPY bc ON b.BookID = bc.BookID "
                + "WHERE b.BookID = ? "
                + "GROUP BY b.BookID, b.CategoryID, c.CategoryName, b.Title, b.Author, b.Description";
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
    String checkSql = "SELECT COUNT(*) FROM BOOK WHERE Title = ? AND Author = ?";
    String sql = "INSERT INTO BOOK (CategoryID, Title, Author, Description) VALUES (?, ?, ?, ?)";
    try (Connection conn = DBContext.getConnection()) {
        try (PreparedStatement chk = conn.prepareStatement(checkSql)) {
            chk.setNString(1, book.getTitle().trim());
            chk.setNString(2, book.getAuthor().trim());
            try (ResultSet rs = chk.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return "Đầu sách này đã tồn tại!";
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, book.getCategoryId());
            ps.setNString(2, book.getTitle().trim());
            ps.setNString(3, book.getAuthor().trim());
            if (book.getDescription() != null && !book.getDescription().trim().isEmpty()) {
                ps.setNString(4, book.getDescription().trim());
            } else {
                ps.setNull(4, java.sql.Types.NVARCHAR);
            }
            ps.executeUpdate();
            return null;
        }
    } catch (SQLException e) {
        return "Lỗi thêm tựa sách: " + e.getMessage();
    }
}

    public String update(Book book) {
        String sql = "UPDATE BOOK SET CategoryID = ?, Title = ?, Author = ?, Description = ? WHERE BookID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, book.getCategoryId());
            ps.setNString(2, book.getTitle().trim());
            ps.setNString(3, book.getAuthor().trim());
            if (book.getDescription() != null && !book.getDescription().trim().isEmpty()) {
                ps.setNString(4, book.getDescription().trim());
            } else {
                ps.setNull(4, java.sql.Types.NVARCHAR);
            }
            ps.setInt(5, book.getBookId());
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy tựa sách!";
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

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getInt("BookID"));
        b.setCategoryId(rs.getInt("CategoryID"));
        b.setCategoryName(rs.getNString("CategoryName"));
        b.setTitle(rs.getNString("Title"));
        b.setAuthor(rs.getNString("Author"));
        b.setDescription(rs.getNString("Description"));
        b.setTotalCopies(rs.getInt("TotalCopies"));
        b.setAvailableCopies(rs.getInt("AvailableCopies"));
        b.setLostCopies(rs.getInt("LostCopies"));
        return b;
    }
}

