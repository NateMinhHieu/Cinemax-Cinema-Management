package com.cinema.repository.impl;

import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.PhongChieu;
import com.cinema.repository.PhongChieuRepository;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongChieuRepositoryImpl implements PhongChieuRepository {

    @Override
    public PhongChieu save(PhongChieu p) {
        String sql = "INSERT INTO phong_chieu (ten_phong, so_hang, so_cot, so_hang_thuong, so_hang_vip, so_hang_doi) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getTenPhong());
            ps.setInt(2, p.getSoHang());
            ps.setInt(3, p.getSoCot());
            ps.setInt(4, p.getSoHangThuong());
            ps.setInt(5, p.getSoHangVip());
            ps.setInt(6, p.getSoHangDoi());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
            return p;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi thêm phòng chiếu", e);
        }
    }

    @Override
    public void update(PhongChieu p) throws NotFoundException {
        String sql = "UPDATE phong_chieu SET ten_phong=?, so_hang=?, so_cot=?, so_hang_thuong=?, so_hang_vip=?, so_hang_doi=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getTenPhong());
            ps.setInt(2, p.getSoHang());
            ps.setInt(3, p.getSoCot());
            ps.setInt(4, p.getSoHangThuong());
            ps.setInt(5, p.getSoHangVip());
            ps.setInt(6, p.getSoHangDoi());
            ps.setInt(7, p.getId());
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy phòng chiếu id=" + p.getId());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật phòng chiếu", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws NotFoundException {
        String sql = "DELETE FROM phong_chieu WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy phòng chiếu id=" + id);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi xóa phòng chiếu (có thể đang có suất chiếu liên kết)", e);
        }
    }

    @Override
    public PhongChieu findById(Integer id) throws NotFoundException {
        String sql = "SELECT * FROM phong_chieu WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                throw new NotFoundException("Không tìm thấy phòng chiếu id=" + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm phòng chiếu", e);
        }
    }

    @Override
    public List<PhongChieu> findAll() {
        String sql = "SELECT * FROM phong_chieu ORDER BY id";
        List<PhongChieu> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy danh sách phòng chiếu", e);
        }
    }

    private PhongChieu map(ResultSet rs) throws SQLException {
        return new PhongChieu(rs.getInt("id"), rs.getString("ten_phong"), rs.getInt("so_hang"), rs.getInt("so_cot"),
                rs.getInt("so_hang_thuong"), rs.getInt("so_hang_vip"), rs.getInt("so_hang_doi"));
    }
}
