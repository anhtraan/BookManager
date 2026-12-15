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

    /**
     * Thêm nhanh nhiều bản sao mới vào kho cho một đầu sách (tự sinh mã vạch).
     */
    public String insertBatch(int bookId, int quantity) {
        if (quantity <= 0 || quantity > 100) {
            return "Số lượng bản sao phải từ 1 đến 100.";
        }
        String countSql = "SELECT COUNT(*) FROM BOOK_COPY WHERE BookID = ?";

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int seq = 1;
                try (PreparedStatement psCount = conn.prepareStatement(countSql)) {
                    psCount.setInt(1, bookId);
                    try (ResultSet rs = psCount.executeQuery()) {
                        if (rs.next()) {
                            seq = rs.getInt(1) + 1;
                        }
                    }
                }
                insertBatchInTransaction(conn, bookId, quantity, seq);
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi thêm hàng loạt bản sao: " + e.getMessage();
        }
    }

    /**
     * Tạo sẵn {@code quantity} bản sao AVAILABLE trong transaction hiện tại, tự tránh trùng mã vạch.
     */
    public static void insertBatchInTransaction(Connection conn, int bookId, int quantity, int startSeq)
            throws SQLException {
        if (quantity <= 0) {
            return;
        }
        String checkBarcodeSql = "SELECT 1 FROM BOOK_COPY WHERE Barcode = ?";
        String insertSql = "INSERT INTO BOOK_COPY (BookID, Barcode, Status) VALUES (?, ?, 'AVAILABLE')";
        try (PreparedStatement psCheck = conn.prepareStatement(checkBarcodeSql);
             PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
            int seq = Math.max(1, startSeq);
            for (int i = 0; i < quantity; i++) {
                String barcode;
                while (true) {
                    barcode = String.format("BK%03d-%02d", bookId, seq++);
                    psCheck.setString(1, barcode);
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            break;
                        }
                    }
                }
                psInsert.setInt(1, bookId);
                psInsert.setString(2, barcode);
                psInsert.executeUpdate();
            }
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

