package com.cinema.repository.impl;

import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.SuatChieu;
import com.cinema.repository.SuatChieuRepository;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SuatChieuRepositoryImpl implements SuatChieuRepository {

    private static final String SELECT_JOIN =
            "SELECT sc.id, sc.phim_id, p.ten_phim, sc.phong_id, ph.ten_phong, sc.thoi_gian_bat_dau, sc.gia_ve_goc " +
                    "FROM suat_chieu sc " +
                    "JOIN phim p ON sc.phim_id = p.id " +
                    "JOIN phong_chieu ph ON sc.phong_id = ph.id ";

    @Override
    public SuatChieu save(SuatChieu s) {
        String sql = "INSERT INTO suat_chieu (phim_id, phong_id, thoi_gian_bat_dau, gia_ve_goc) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getPhimId());
            ps.setInt(2, s.getPhongId());
            ps.setString(3, s.getThoiGianBatDau().toString());
            ps.setDouble(4, s.getGiaVeGoc());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
            return s;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi thêm suất chiếu", e);
        }
    }

    @Override
    public void update(SuatChieu s) throws NotFoundException {
        String sql = "UPDATE suat_chieu SET phim_id=?, phong_id=?, thoi_gian_bat_dau=?, gia_ve_goc=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, s.getPhimId());
            ps.setInt(2, s.getPhongId());
            ps.setString(3, s.getThoiGianBatDau().toString());
            ps.setDouble(4, s.getGiaVeGoc());
            ps.setInt(5, s.getId());
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy suất chiếu id=" + s.getId());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật suất chiếu", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws NotFoundException {
        String sql = "DELETE FROM suat_chieu WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy suất chiếu id=" + id);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi xóa suất chiếu (có thể đang có vé liên kết)", e);
        }
    }

    @Override
    public SuatChieu findById(Integer id) throws NotFoundException {
        String sql = SELECT_JOIN + "WHERE sc.id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                throw new NotFoundException("Không tìm thấy suất chiếu id=" + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm suất chiếu", e);
        }
    }

    @Override
    public List<SuatChieu> findAll() {
        String sql = SELECT_JOIN + "ORDER BY sc.thoi_gian_bat_dau";
        List<SuatChieu> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy danh sách suất chiếu", e);
        }
    }

    @Override
    public List<SuatChieu> findByPhimId(int phimId) {
        String sql = SELECT_JOIN + "WHERE sc.phim_id=? ORDER BY sc.thoi_gian_bat_dau";
        List<SuatChieu> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, phimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy suất chiếu theo phim", e);
        }
    }

    private SuatChieu map(ResultSet rs) throws SQLException {
        return new SuatChieu(
                rs.getInt("id"),
                rs.getInt("phim_id"),
                rs.getString("ten_phim"),
                rs.getInt("phong_id"),
                rs.getString("ten_phong"),
                LocalDateTime.parse(rs.getString("thoi_gian_bat_dau")),
                rs.getDouble("gia_ve_goc")
        );
    }
}
