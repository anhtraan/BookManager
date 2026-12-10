package com.library.dal;

import com.library.model.Borrow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {

    public static final int MAX_ACTIVE_BORROWS = 5;

    public int countActiveQuota(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM BORROW WHERE UserID = ? AND Status IN ('PENDING', 'BORROWING')";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * U2: User gửi yêu cầu mượn sách (tối đa 5 phiếu PENDING + BORROWING).
     */
    public String requestBorrow(int userId, int bookId) {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String quotaSql = "SELECT COUNT(*) FROM BORROW WITH (UPDLOCK, HOLDLOCK) "
                        + "WHERE UserID = ? AND Status IN ('PENDING', 'BORROWING')";
                try (PreparedStatement ps = conn.prepareStatement(quotaSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) >= MAX_ACTIVE_BORROWS) {
                            conn.rollback();
                            return "Bạn đã đạt giới hạn tối đa 5 cuốn (tính cả phiếu chờ duyệt và đang mượn)!";
                        }
                    }
                }
                String dupSql = "SELECT COUNT(*) FROM BORROW WHERE UserID = ? AND BookID = ? AND Status IN ('PENDING', 'BORROWING')";
                try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            conn.rollback();
                            return "Bạn đã có phiếu chờ duyệt hoặc đang mượn cuốn sách này!";
                        }
                    }
                }

                // Kiểm tra tựa sách tồn tại và không bị mất hết toàn bộ bản sao
                String bookSql = "SELECT COUNT(bc.CopyID) AS TotalAll, "
                        + "ISNULL(SUM(CASE WHEN bc.Status <> 'LOST' THEN 1 ELSE 0 END), 0) AS NotLost "
                        + "FROM BOOK b LEFT JOIN BOOK_COPY bc ON b.BookID = bc.BookID "
                        + "WHERE b.BookID = ? GROUP BY b.BookID";
                try (PreparedStatement ps = conn.prepareStatement(bookSql)) {
                    ps.setInt(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Tựa sách không tồn tại!";
                        }
                        int totalAll = rs.getInt("TotalAll");
                        int notLost = rs.getInt("NotLost");
                        if (totalAll > 0 && notLost == 0) {
                            conn.rollback();
                            return "Tựa sách này đã bị loại khỏi danh mục vì toàn bộ bản sao đã mất!";
                        }
                    }
                }

                String insertSql = "INSERT INTO BORROW (UserID, BookID, RequestDate, RenewCount, Status) "
                        + "VALUES (?, ?, CAST(GETDATE() AS DATE), 0, 'PENDING')";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, bookId);
                    ps.executeUpdate();
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi gửi yêu cầu mượn: " + e.getMessage();
        }
    }

    /**
     * U3: User hủy yêu cầu đang chờ duyệt (PENDING -> CANCELLED).
     */
    public String cancelRequest(int borrowId, int userId) {
        String sql = "UPDATE BORROW SET Status = 'CANCELLED' "
                + "WHERE BorrowID = ? AND UserID = ? AND Status = 'PENDING'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, borrowId);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Chỉ có thể hủy yêu cầu đang ở trạng thái Chờ duyệt!";
        } catch (SQLException e) {
            return "Lỗi hủy yêu cầu: " + e.getMessage();
        }
    }

    /**
     * U6: Gia hạn sách thêm 7 ngày, CHỈ thực hiện được vào đúng ngày DueDate và
     * khi đang BORROWING.
     */
    public String renewBorrow(int borrowId, int userId) {
        String sql = "UPDATE BORROW SET DueDate = DATEADD(DAY, 7, DueDate), RenewCount = RenewCount + 1 "
                + "WHERE BorrowID = ? AND UserID = ? AND Status = 'BORROWING' "
                + "AND DueDate = CAST(GETDATE() AS DATE)";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, borrowId);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                return null;
            }
            return "Chỉ có thể gia hạn vào đúng ngày cuối của hạn trả hiện tại (không gia hạn sớm hoặc khi đã quá hạn)!";
        } catch (SQLException e) {
            return "Lỗi gia hạn: " + e.getMessage();
        }
    }

    public List<Borrow> findByUserId(int userId) throws SQLException {
        List<Borrow> list = new ArrayList<>();
        String sql = "SELECT br.BorrowID, br.UserID, br.BookID, br.CopyID, "
                + "br.RequestDate, br.BorrowDate, br.DueDate, br.ReturnDate, br.RenewCount, br.Status, "
                + "b.Title AS BookTitle, b.Author AS BookAuthor, bc.Barcode "
                + "FROM BORROW br "
                + "JOIN BOOK b ON br.BookID = b.BookID "
                + "LEFT JOIN BOOK_COPY bc ON br.CopyID = bc.CopyID "
                + "WHERE br.UserID = ? "
                + "ORDER BY CASE br.Status WHEN 'BORROWING' THEN 1 WHEN 'PENDING' THEN 2 ELSE 3 END, "
                + "br.DueDate ASC, br.BorrowID DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Borrow br = mapBase(rs);
                    br.setBookTitle(rs.getNString("BookTitle"));
                    br.setBookAuthor(rs.getNString("BookAuthor"));
                    br.setBarcode(rs.getString("Barcode"));
                    list.add(br);
                }
            }
        }
        return list;
    }

    /**
     * A3: Danh sách yêu cầu đang chờ duyệt (PENDING).
     */
    public List<Borrow> findPendingForAdmin() throws SQLException {
        List<Borrow> list = new ArrayList<>();
        String sql = "SELECT br.BorrowID, br.UserID, br.BookID, br.CopyID, "
                + "br.RequestDate, br.BorrowDate, br.DueDate, br.ReturnDate, br.RenewCount, br.Status, "
                + "u.FullName AS UserFullName, u.PhoneNumber AS UserPhone, "
                + "b.Title AS BookTitle, b.Author AS BookAuthor, "
                + "(SELECT COUNT(*) FROM BOOK_COPY c WHERE c.BookID = br.BookID AND c.Status = 'AVAILABLE') AS AvailableCopies "
                + "FROM BORROW br "
                + "JOIN USERS u ON br.UserID = u.UserID "
                + "JOIN BOOK b ON br.BookID = b.BookID "
                + "WHERE br.Status = 'PENDING' "
                + "ORDER BY br.RequestDate ASC, br.BorrowID ASC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Borrow br = mapBase(rs);
                br.setUserFullName(rs.getNString("UserFullName"));
                br.setUserPhone(rs.getString("UserPhone"));
                br.setBookTitle(rs.getNString("BookTitle"));
                br.setBookAuthor(rs.getNString("BookAuthor"));
                br.setBookAvailableCopies(rs.getInt("AvailableCopies"));
                list.add(br);
            }
        }
        return list;
    }

    /**
     * A4, A5, A6: Danh sách đang mượn, lọc theo all / due_soon / overdue.
     */
    public List<Borrow> findBorrowingForAdmin(String filter) throws SQLException {
        List<Borrow> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT br.BorrowID, br.UserID, br.BookID, br.CopyID, "
                + "br.RequestDate, br.BorrowDate, br.DueDate, br.ReturnDate, br.RenewCount, br.Status, "
                + "u.FullName AS UserFullName, u.PhoneNumber AS UserPhone, "
                + "b.Title AS BookTitle, b.Author AS BookAuthor, bc.Barcode "
                + "FROM BORROW br "
                + "JOIN USERS u ON br.UserID = u.UserID "
                + "JOIN BOOK b ON br.BookID = b.BookID "
                + "LEFT JOIN BOOK_COPY bc ON br.CopyID = bc.CopyID "
                + "WHERE br.Status = 'BORROWING' "
        );
        if ("due_soon".equals(filter)) {
            sql.append("AND br.DueDate >= CAST(GETDATE() AS DATE) "
                    + "AND DATEDIFF(DAY, CAST(GETDATE() AS DATE), br.DueDate) <= 2 ");
        } else if ("overdue".equals(filter)) {
            sql.append("AND br.DueDate < CAST(GETDATE() AS DATE) ");
        }
        sql.append("ORDER BY br.DueDate ASC, br.BorrowID ASC");

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString()); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Borrow br = mapBase(rs);
                br.setUserFullName(rs.getNString("UserFullName"));
                br.setUserPhone(rs.getString("UserPhone"));
                br.setBookTitle(rs.getNString("BookTitle"));
                br.setBookAuthor(rs.getNString("BookAuthor"));
                br.setBarcode(rs.getString("Barcode"));
                list.add(br);
            }
        }
        return list;
    }

    public List<Borrow> findHistoryForAdmin() throws SQLException {
        List<Borrow> list = new ArrayList<>();
        String sql = "SELECT TOP 50 br.BorrowID, br.UserID, br.BookID, br.CopyID, "
                + "br.RequestDate, br.BorrowDate, br.DueDate, br.ReturnDate, br.RenewCount, br.Status, "
                + "u.FullName AS UserFullName, u.PhoneNumber AS UserPhone, "
                + "b.Title AS BookTitle, b.Author AS BookAuthor, bc.Barcode "
                + "FROM BORROW br "
                + "JOIN USERS u ON br.UserID = u.UserID "
                + "JOIN BOOK b ON br.BookID = b.BookID "
                + "LEFT JOIN BOOK_COPY bc ON br.CopyID = bc.CopyID "
                + "WHERE br.Status IN ('RETURNED', 'REJECTED', 'CANCELLED', 'LOST') "
                + "ORDER BY br.BorrowID DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Borrow br = mapBase(rs);
                br.setUserFullName(rs.getNString("UserFullName"));
                br.setUserPhone(rs.getString("UserPhone"));
                br.setBookTitle(rs.getNString("BookTitle"));
                br.setBookAuthor(rs.getNString("BookAuthor"));
                br.setBarcode(rs.getString("Barcode"));
                list.add(br);
            }
        }
        return list;
    }

    /**
     * A3: Duyệt yêu cầu mượn: gán 1 cuốn AVAILABLE -> BORROWED, hạn = hôm nay +
     * 7 ngày.
     */
    public String approveBorrow(int borrowId) {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int bookId;
                int userId;
                String checkBorrow = "SELECT BookID, UserID, Status FROM BORROW WITH (UPDLOCK, ROWLOCK) WHERE BorrowID = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkBorrow)) {
                    ps.setInt(1, borrowId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Không tìm thấy phiếu mượn!";
                        }
                        if (!"PENDING".equals(rs.getString("Status"))) {
                            conn.rollback();
                            return "Phiếu mượn không ở trạng thái Chờ duyệt!";
                        }
                        bookId = rs.getInt("BookID");
                        userId = rs.getInt("UserID");
                    }
                }

                // Kiểm tra lại hạn mức user (<= 5 gồm phiếu PENDING hiện tại)
                String checkQuota = "SELECT COUNT(*) FROM BORROW WHERE UserID = ? AND Status IN ('PENDING', 'BORROWING')";
                try (PreparedStatement ps = conn.prepareStatement(checkQuota)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > MAX_ACTIVE_BORROWS) {
                            conn.rollback();
                            return "Người dùng đã vượt quá hạn mức 5 cuốn!";
                        }
                    }
                }

                // Tìm 1 cuốn đang AVAILABLE
                Integer copyId = null;
                String findCopy = "SELECT TOP 1 CopyID FROM BOOK_COPY WITH (UPDLOCK, ROWLOCK) "
                        + "WHERE BookID = ? AND Status = 'AVAILABLE' ORDER BY CopyID ASC";
                try (PreparedStatement ps = conn.prepareStatement(findCopy)) {
                    ps.setInt(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            copyId = rs.getInt("CopyID");
                        }
                    }
                }

                if (copyId == null) {
                    conn.rollback();
                    return "Không thể duyệt: tựa sách này đã hết cuốn rảnh!";
                }

                String updateCopy = "UPDATE BOOK_COPY SET Status = 'BORROWED' WHERE CopyID = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateCopy)) {
                    ps.setInt(1, copyId);
                    ps.executeUpdate();
                }

                String updateBorrow = "UPDATE BORROW "
                        + "SET CopyID = ?, BorrowDate = CAST(GETDATE() AS DATE), "
                        + "DueDate = DATEADD(DAY, 7, CAST(GETDATE() AS DATE)), Status = 'BORROWING' "
                        + "WHERE BorrowID = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateBorrow)) {
                    ps.setInt(1, copyId);
                    ps.setInt(2, borrowId);
                    ps.executeUpdate();
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi duyệt phiếu mượn: " + e.getMessage();
        }
    }

    /**
     * A3: Từ chối yêu cầu mượn.
     */
    public String rejectBorrow(int borrowId) {
        String sql = "UPDATE BORROW SET Status = 'REJECTED' WHERE BorrowID = ? AND Status = 'PENDING'";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, borrowId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Phiếu mượn không ở trạng thái Chờ duyệt!";
        } catch (SQLException e) {
            return "Lỗi từ chối phiếu: " + e.getMessage();
        }
    }

    /**
     * A4: Ghi nhận trả sách -> phiếu RETURNED, bản sao AVAILABLE.
     */
    public String markReturned(int borrowId) {
        return closeBorrowAndUpdateCopy(borrowId, "RETURNED", "AVAILABLE");
    }

    /**
     * A5: Ghi nhận mất sách -> phiếu LOST, bản sao LOST.
     */
    public String markLost(int borrowId) {
        return closeBorrowAndUpdateCopy(borrowId, "LOST", "LOST");
    }

    private String closeBorrowAndUpdateCopy(int borrowId, String newBorrowStatus, String newCopyStatus) {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Integer copyId = null;
                String selectSql = "SELECT CopyID, Status FROM BORROW WITH (UPDLOCK, ROWLOCK) WHERE BorrowID = ?";
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, borrowId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Không tìm thấy phiếu mượn!";
                        }
                        if (!"BORROWING".equals(rs.getString("Status"))) {
                            conn.rollback();
                            return "Phiếu mượn không ở trạng thái Đang mượn!";
                        }
                        int cid = rs.getInt("CopyID");
                        if (!rs.wasNull()) {
                            copyId = cid;
                        }
                    }
                }

                String updateBorrow = "UPDATE BORROW SET Status = ?, ReturnDate = CAST(GETDATE() AS DATE) WHERE BorrowID = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateBorrow)) {
                    ps.setString(1, newBorrowStatus);
                    ps.setInt(2, borrowId);
                    ps.executeUpdate();
                }

                if (copyId != null) {
                    String updateCopy = "UPDATE BOOK_COPY SET Status = ? WHERE CopyID = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateCopy)) {
                        ps.setString(1, newCopyStatus);
                        ps.setInt(2, copyId);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return "Lỗi cập nhật phiếu mượn: " + e.getMessage();
        }
    }

    private Borrow mapBase(ResultSet rs) throws SQLException {
        Borrow br = new Borrow();
        br.setBorrowId(rs.getInt("BorrowID"));
        br.setUserId(rs.getInt("UserID"));
        br.setBookId(rs.getInt("BookID"));
        int copyId = rs.getInt("CopyID");
        br.setCopyId(rs.wasNull() ? null : copyId);
        br.setRequestDate(rs.getDate("RequestDate"));
        br.setBorrowDate(rs.getDate("BorrowDate"));
        br.setDueDate(rs.getDate("DueDate"));
        br.setReturnDate(rs.getDate("ReturnDate"));
        br.setRenewCount(rs.getInt("RenewCount"));
        br.setStatus(rs.getString("Status"));
        return br;
    }
}
