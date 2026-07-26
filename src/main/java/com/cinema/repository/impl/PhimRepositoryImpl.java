package com.cinema.repository.impl;

import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.Phim;
import com.cinema.repository.PhimRepository;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhimRepositoryImpl implements PhimRepository {

    @Override
    public Phim save(Phim p) {
        String sql = "INSERT INTO phim (ten_phim, the_loai, thoi_luong_phut, dao_dien, mo_ta, diem_danh_gia) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTenPhim());
            ps.setString(2, p.getTheLoai());
            ps.setInt(3, p.getThoiLuongPhut());
            ps.setString(4, p.getDaoDien());
            ps.setString(5, p.getMoTa());
            ps.setDouble(6, p.getDiemDanhGia());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
            return p;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi thêm phim", e);
        }
    }

    @Override
    public void update(Phim p) throws NotFoundException {
        String sql = "UPDATE phim SET ten_phim=?, the_loai=?, thoi_luong_phut=?, dao_dien=?, mo_ta=?, diem_danh_gia=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getTenPhim());
            ps.setString(2, p.getTheLoai());
            ps.setInt(3, p.getThoiLuongPhut());
            ps.setString(4, p.getDaoDien());
            ps.setString(5, p.getMoTa());
            ps.setDouble(6, p.getDiemDanhGia());
            ps.setInt(7, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Không tìm thấy phim với id=" + p.getId());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật phim", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws NotFoundException {
        String sql = "DELETE FROM phim WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Không tìm thấy phim với id=" + id);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi xóa phim (có thể phim đang có suất chiếu liên kết)", e);
        }
    }

    @Override
    public Phim findById(Integer id) throws NotFoundException {
        String sql = "SELECT * FROM phim WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                throw new NotFoundException("Không tìm thấy phim với id=" + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm phim", e);
        }
    }

    @Override
    public List<Phim> findAll() {
        String sql = "SELECT * FROM phim ORDER BY id DESC";
        List<Phim> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy danh sách phim", e);
        }
    }

    @Override
    public List<Phim> timTheoTen(String tuKhoa) {
        String sql = "SELECT * FROM phim WHERE LOWER(ten_phim) LIKE ? ORDER BY id DESC";
        List<Phim> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm kiếm phim", e);
        }
    }

    private Phim map(ResultSet rs) throws SQLException {
        return new Phim(
                rs.getInt("id"),
                rs.getString("ten_phim"),
                rs.getString("the_loai"),
                rs.getInt("thoi_luong_phut"),
                rs.getString("dao_dien"),
                rs.getString("mo_ta"),
                rs.getDouble("diem_danh_gia")
        );
    }
}
