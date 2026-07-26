package com.cinema.repository.impl;

import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.model.LoaiVe;
import com.cinema.model.Ve;
import com.cinema.model.VeFactory;
import com.cinema.repository.VeRepository;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VeRepositoryImpl implements VeRepository {

    private static final String SELECT_JOIN =
            "SELECT v.id, v.suat_chieu_id, v.khach_hang_id, k.ho_ten, v.ma_ghe, v.loai_ve, v.thoi_gian_dat, v.gia_ve_goc " +
                    "FROM ve v JOIN khach_hang k ON v.khach_hang_id = k.id ";

    @Override
    public Ve save(Ve v) {
        String sql = "INSERT INTO ve (suat_chieu_id, khach_hang_id, ma_ghe, loai_ve, thoi_gian_dat, gia_ve_goc) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getSuatChieuId());
            ps.setInt(2, v.getKhachHangId());
            ps.setString(3, v.getMaGhe());
            ps.setString(4, VeFactory.xacDinhLoai(v).name());
            ps.setString(5, v.getThoiGianDat().toString());
            ps.setDouble(6, v.getGiaVeGoc());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) v.setId(rs.getInt(1));
            }
            return v;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi thêm vé (ghế có thể đã được đặt)", e);
        }
    }

    @Override
    public void update(Ve v) throws NotFoundException {
        String sql = "UPDATE ve SET ma_ghe=?, loai_ve=? WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getMaGhe());
            ps.setString(2, VeFactory.xacDinhLoai(v).name());
            ps.setInt(3, v.getId());
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy vé id=" + v.getId());
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi cập nhật vé", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws NotFoundException {
        String sql = "DELETE FROM ve WHERE id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new NotFoundException("Không tìm thấy vé id=" + id);
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi hủy vé", e);
        }
    }

    @Override
    public Ve findById(Integer id) throws NotFoundException {
        String sql = SELECT_JOIN + "WHERE v.id=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                throw new NotFoundException("Không tìm thấy vé id=" + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tìm vé", e);
        }
    }

    @Override
    public List<Ve> findAll() {
        String sql = SELECT_JOIN + "ORDER BY v.id DESC";
        List<Ve> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy danh sách vé", e);
        }
    }

    @Override
    public List<Ve> findBySuatChieuId(int suatChieuId) {
        String sql = SELECT_JOIN + "WHERE v.suat_chieu_id=? ORDER BY v.ma_ghe";
        List<Ve> list = new ArrayList<>();
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, suatChieuId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi lấy vé theo suất chiếu", e);
        }
    }

    @Override
    public boolean daDatGhe(int suatChieuId, String maGhe) {
        String sql = "SELECT 1 FROM ve WHERE suat_chieu_id=? AND ma_ghe=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, suatChieuId);
            ps.setString(2, maGhe);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi kiểm tra ghế", e);
        }
    }

    @Override
    public double tongDoanhThu() {
        // Doanh thu thực = giá gốc * hệ số theo loại vé, tính lại qua đối tượng Ve để đảm bảo đúng đa hình
        double tong = 0;
        for (Ve v : findAll()) {
            tong += v.tinhGiaVe();
        }
        return tong;
    }

    @Override
    public double doanhThuTheoPhim(int phimId) {
        String sql = SELECT_JOIN + "JOIN suat_chieu sc ON v.suat_chieu_id = sc.id WHERE sc.phim_id=?";
        double tong = 0;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, phimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tong += map(rs).tinhGiaVe();
                }
            }
            return tong;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tính doanh thu theo phim", e);
        }
    }

    @Override
    public double doanhThuTheoPhimTrongKhoang(int phimId, LocalDate tuNgay, LocalDate denNgay) {
        // thoi_gian_bat_dau lưu dạng ISO-8601 (yyyy-MM-ddTHH:mm:ss...) nên so sánh chuỗi
        // với "yyyy-MM-dd" vẫn cho đúng thứ tự thời gian (tính chất của định dạng ISO).
        String sql = SELECT_JOIN + "JOIN suat_chieu sc ON v.suat_chieu_id = sc.id " +
                "WHERE sc.phim_id=? AND date(sc.thoi_gian_bat_dau) BETWEEN ? AND ?";
        double tong = 0;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, phimId);
            ps.setString(2, tuNgay.toString());
            ps.setString(3, denNgay.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tong += map(rs).tinhGiaVe();
                }
            }
            return tong;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tính doanh thu theo phim trong khoảng ngày", e);
        }
    }

    @Override
    public double tongDoanhThuTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        String sql = SELECT_JOIN + "JOIN suat_chieu sc ON v.suat_chieu_id = sc.id " +
                "WHERE date(sc.thoi_gian_bat_dau) BETWEEN ? AND ?";
        double tong = 0;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, tuNgay.toString());
            ps.setString(2, denNgay.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tong += map(rs).tinhGiaVe();
                }
            }
            return tong;
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi tính tổng doanh thu trong khoảng ngày", e);
        }
    }

    @Override
    public int demVeTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        String sql = "SELECT COUNT(*) FROM ve v JOIN suat_chieu sc ON v.suat_chieu_id = sc.id " +
                "WHERE date(sc.thoi_gian_bat_dau) BETWEEN ? AND ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, tuNgay.toString());
            ps.setString(2, denNgay.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
                return 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi khi đếm vé trong khoảng ngày", e);
        }
    }

    private Ve map(ResultSet rs) throws SQLException {
        LoaiVe loai = LoaiVe.valueOf(rs.getString("loai_ve"));
        return VeFactory.taoVe(
                loai,
                rs.getInt("id"),
                rs.getInt("suat_chieu_id"),
                rs.getInt("khach_hang_id"),
                rs.getString("ho_ten"),
                rs.getString("ma_ghe"),
                LocalDateTime.parse(rs.getString("thoi_gian_dat")),
                rs.getDouble("gia_ve_goc")
        );
    }
}
