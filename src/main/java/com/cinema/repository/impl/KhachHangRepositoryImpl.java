package com.cinema.repository.impl;

import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.KhachHang;
import com.cinema.repository.KhachHangRepository;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangRepositoryImpl implements KhachHangRepository {

    @Override
    public KhachHang save(KhachHang k) {
        String sql = "INSERT INTO khach_hang (ho_ten, so_dien_thoai, email, thanh_vien) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, k.getHoTen());
            ps.setString(2, k.getSoDienThoai());
            ps.setString(3, k.getEmail());
            ps.setInt(4, k.isThanhVien() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) k.setId(rs.getInt(1));
            }
            return k;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi thêm khách hàng", e);
        }
    }

    @Override
    public void update(KhachHang k) throws NotFoundException {
        String sql = "UPDATE khach_hang SET ho_ten=?, so_dien_thoai=?, email=?, thanh_vien=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, k.getHoTen());
            ps.setString(2, k.getSoDienThoai());
            ps.setString(3, k.getEmail());
            ps.setInt(4, k.isThanhVien() ? 1 : 0);
            ps.setInt(5, k.getId());
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy khách hàng id=" + k.getId());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật khách hàng", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws NotFoundException {
        String sql = "DELETE FROM khach_hang WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy khách hàng id=" + id);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi xóa khách hàng (có thể đang có vé liên kết)", e);
        }
    }

    @Override
    public KhachHang findById(Integer id) throws NotFoundException {
        String sql = "SELECT * FROM khach_hang WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                throw new NotFoundException("Không tìm thấy khách hàng id=" + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm khách hàng", e);
        }
    }

    @Override
    public List<KhachHang> findAll() {
        String sql = "SELECT * FROM khach_hang ORDER BY id DESC";
        List<KhachHang> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy danh sách khách hàng", e);
        }
    }

    @Override
    public List<KhachHang> timTheoTen(String tuKhoa) {
        String sql = "SELECT * FROM khach_hang WHERE LOWER(ho_ten) LIKE ? ORDER BY id DESC";
        List<KhachHang> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm kiếm khách hàng", e);
        }
    }

    private KhachHang map(ResultSet rs) throws SQLException {
        return new KhachHang(
                rs.getInt("id"),
                rs.getString("ho_ten"),
                rs.getString("so_dien_thoai"),
                rs.getString("email"),
                rs.getInt("thanh_vien") == 1
        );
    }
}
