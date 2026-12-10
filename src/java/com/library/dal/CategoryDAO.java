package com.library.dal;

import com.library.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT c.CategoryID, c.CategoryName, COUNT(b.BookID) AS BookCount "
                + "FROM CATEGORY c "
                + "LEFT JOIN BOOK b ON c.CategoryID = b.CategoryID "
                + "GROUP BY c.CategoryID, c.CategoryName "
                + "ORDER BY c.CategoryName";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setCategoryId(rs.getInt("CategoryID"));
                c.setCategoryName(rs.getNString("CategoryName"));
                c.setBookCount(rs.getInt("BookCount"));
                list.add(c);
            }
        }
        return list;
    }

    public Category findById(int categoryId) throws SQLException {
        String sql = "SELECT CategoryID, CategoryName FROM CATEGORY WHERE CategoryID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Category(rs.getInt("CategoryID"), rs.getNString("CategoryName"));
                }
            }
        }
        return null;
    }

    public String insert(String categoryName) {
        String sql = "INSERT INTO CATEGORY (CategoryName) VALUES (?)";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, categoryName.trim());
            ps.executeUpdate();
            return null;
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                return "Tên thể loại đã tồn tại!";
            }
            return "Lỗi thêm thể loại: " + e.getMessage();
        }
    }

    public String update(int categoryId, String categoryName) {
        String sql = "UPDATE CATEGORY SET CategoryName = ? WHERE CategoryID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, categoryName.trim());
            ps.setInt(2, categoryId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy thể loại!";
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                return "Tên thể loại đã tồn tại!";
            }
            return "Lỗi cập nhật thể loại: " + e.getMessage();
        }
    }

    public String delete(int categoryId) {
        String sql = "DELETE FROM CATEGORY WHERE CategoryID = ?";
        try (Connection conn = DBContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Không tìm thấy thể loại!";
        } catch (SQLException e) {
            if (e.getErrorCode() == 547) {
                return "Không thể xóa thể loại vì vẫn còn đầu sách thuộc thể loại này!";
            }
            return "Lỗi xóa thể loại: " + e.getMessage();
        }
    }
}

