package com.library.dal;

import com.library.model.BookCopy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookCopyDAO {

    public List<BookCopy> findByBookId(int bookId) throws SQLException {
        List<BookCopy> list = new ArrayList<>();
        String sql = "SELECT CopyID, BookID, Barcode, Status FROM BOOK_COPY WHERE BookID = ? ORDER BY CopyID";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookCopy bc = new BookCopy();
                    bc.setCopyId(rs.getInt("CopyID"));
                    bc.setBookId(rs.getInt("BookID"));
                    bc.setBarcode(rs.getString("Barcode"));
                    bc.setStatus(rs.getString("Status"));
                    list.add(bc);
                }
            }
        }
        return list;
    }

    public String insert(int bookId, String barcode) {
        String sql = "INSERT INTO BOOK_COPY (BookID, Barcode, Status) VALUES (?, ?, 'AVAILABLE')";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.setString(2, barcode.trim());
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                return "Mã vạch đã tồn tại!";
            }
            return "Lỗi thêm bản sao: " + e.getMessage();
        }
    }

    public String delete(int copyId) {
        String sql = "DELETE FROM BOOK_COPY WHERE CopyID = ? AND Status = 'AVAILABLE'";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Chỉ có thể xóa cuốn đang ở trạng thái rảnh (AVAILABLE)!";
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                return "Không thể xóa cuốn này vì đã có lịch sử phiếu mượn!";
            }
            return "Lỗi xóa bản sao: " + e.getMessage();
        }
    }
}

