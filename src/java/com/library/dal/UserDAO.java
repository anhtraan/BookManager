package com.library.dal;

import com.library.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User login(String phoneNumber, String passwordHash) throws SQLException {
        String sql = "SELECT UserID, FullName, PhoneNumber, PasswordHash, Role, Status, CreatedAt "
                + "FROM USERS WHERE PhoneNumber = ? AND PasswordHash = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phoneNumber.trim());
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT UserID, FullName, PhoneNumber, PasswordHash, Role, Status, CreatedAt "
                + "FROM USERS WHERE UserID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByPhone(String phoneNumber) throws SQLException {
        String sql = "SELECT 1 FROM USERS WHERE PhoneNumber = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phoneNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public String register(String fullName, String phoneNumber, String passwordHash) {
        String sql = "INSERT INTO USERS (FullName, PhoneNumber, PasswordHash, Role, Status) "
                + "VALUES (?, ?, ?, 'USER', 'ACTIVE')";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, fullName.trim());
            ps.setString(2, phoneNumber.trim());
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                return "Số điện thoại đã được đăng ký!";
            }
            return "Lỗi đăng ký tài khoản: " + e.getMessage();
        }
    }

    public List<User> findAllWithBorrowStats() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.UserID, u.FullName, u.PhoneNumber, u.PasswordHash, u.Role, u.Status, u.CreatedAt, "
                + "COUNT(br.BorrowID) AS TotalBorrows, "
                + "ISNULL(SUM(CASE WHEN br.Status IN ('PENDING', 'BORROWING') THEN 1 ELSE 0 END), 0) AS ActiveBorrows "
                + "FROM USERS u "
                + "LEFT JOIN BORROW br ON u.UserID = br.UserID "
                + "GROUP BY u.UserID, u.FullName, u.PhoneNumber, u.PasswordHash, u.Role, u.Status, u.CreatedAt "
                + "ORDER BY u.Role ASC, u.UserID DESC";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = mapRow(rs);
                u.setTotalBorrows(rs.getInt("TotalBorrows"));
                u.setActiveBorrows(rs.getInt("ActiveBorrows"));
                list.add(u);
            }
        }
        return list;
    }

    public String updateStatus(int userId, String status) {
        String sql = "UPDATE USERS SET Status = ? WHERE UserID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy tài khoản!";
        } catch (SQLException e) {
            return "Lỗi cập nhật trạng thái: " + e.getMessage();
        }
    }

    public String deleteUser(int userId) {
        String sql = "DELETE FROM USERS WHERE UserID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy tài khoản!";
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                return "Không thể xóa tài khoản đã có phiếu mượn! Hãy khóa tài khoản thay thế.";
            }
            return "Lỗi xóa tài khoản: " + e.getMessage();
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("UserID"));
        u.setFullName(rs.getNString("FullName"));
        u.setPhoneNumber(rs.getString("PhoneNumber"));
        u.setPasswordHash(rs.getString("PasswordHash"));
        u.setRole(rs.getString("Role"));
        u.setStatus(rs.getString("Status"));
        u.setCreatedAt(rs.getTimestamp("CreatedAt"));
        return u;
    }
}

