package com.cinema.view;

import com.cinema.controller.PhongChieuController;
import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.PhongChieu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PhongChieuPanel extends JPanel {

    private final PhongChieuController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtTen = new JTextField();
    private final JTextField txtSoHang = new JTextField();
    private final JTextField txtSoCot = new JTextField();
    private final JTextField txtSoHangThuong = new JTextField();
    private final JTextField txtSoHangVip = new JTextField();
    private final JTextField txtSoHangDoi = new JTextField();

    private Integer dangSuaId = null;

    /** Callback khi dữ liệu phòng chiếu thay đổi, để các panel khác tự làm mới ngay. */
    private Runnable onDuLieuThayDoi;

    public void setOnDuLieuThayDoi(Runnable callback) {
        this.onDuLieuThayDoi = callback;
    }

    private void baoDuLieuDaThayDoi() {
        if (onDuLieuThayDoi != null) {
            onDuLieuThayDoi.run();
        }
    }

    public PhongChieuPanel(PhongChieuController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(AppTheme.MAU_NEN_NHE);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Tên phòng", "Số hàng", "Số cột",
                "Hàng Thường", "Hàng VIP", "Hàng Đôi", "Tổng số ghế"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        AppTheme.apDungStyleBang(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) napVaoForm(table.getSelectedRow());
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(taoFormPanel(), BorderLayout.SOUTH);

        taiDuLieu();
    }

    private JPanel taoFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin phòng chiếu"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Tên phòng (*):", txtTen);
        addRow(form, gbc, 1, "Số hàng (A-Z, *):", txtSoHang);
        addRow(form, gbc, 2, "Số cột (*):", txtSoCot);

        JLabel lblGhiChu = new JLabel("<html><i>Phân loại ghế theo hàng (tính từ hàng A trở xuống, tổng 3 ô phải bằng Số hàng):</i></html>");
        lblGhiChu.setFont(AppTheme.FONT_THUONG);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        form.add(lblGhiChu, gbc);
        gbc.gridwidth = 1;

        addRow(form, gbc, 4, "Số hàng Thường (*):", txtSoHangThuong);
        addRow(form, gbc, 5, "Số hàng VIP (*):", txtSoHangVip);
        addRow(form, gbc, 6, "Số hàng Đôi (*):", txtSoHangDoi);

        JButton btnTuDongChia = AppTheme.nutPhu("⚙ Tự động chia hợp lý");
        btnTuDongChia.setToolTipText("Tự động phân bổ: 60% hàng đầu là Thường, 30% tiếp theo là VIP, phần còn lại là Đôi");
        btnTuDongChia.addActionListener(e -> tuDongChiaHang());
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 3;
        form.add(btnTuDongChia, gbc);
        gbc.gridwidth = 1;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnThem = AppTheme.nutChinh("Thêm");
        JButton btnSua = AppTheme.nutSua("Cập nhật");
        JButton btnXoa = AppTheme.nutXoa("Xóa");
        JButton btnLamMoi = AppTheme.nutPhu("Xóa trắng form");

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> xoaTrangForm());

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnLamMoi);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 3;
        form.add(buttonPanel, gbc);

        return form;
    }

    /** Tự động chia số hàng theo tỉ lệ hợp lý: 60% Thường, 30% VIP, phần còn lại Đôi. */
    private void tuDongChiaHang() {
        try {
            int soHang = Integer.parseInt(txtSoHang.getText().trim());
            if (soHang <= 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Số hàng hợp lệ trước khi tự động chia");
                return;
            }
            int hangThuong = Math.max(1, (int) Math.round(soHang * 0.6));
            int hangVip = Math.max(0, (int) Math.round(soHang * 0.3));
            int hangDoi = soHang - hangThuong - hangVip;
            if (hangDoi < 0) {
                hangDoi = 0;
                hangVip = soHang - hangThuong;
            }
            txtSoHangThuong.setText(String.valueOf(hangThuong));
            txtSoHangVip.setText(String.valueOf(hangVip));
            txtSoHangDoi.setText(String.valueOf(hangDoi));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Số hàng là số nguyên hợp lệ trước", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.gridwidth = 2;
        form.add(field, gbc);
        gbc.gridwidth = 1;
    }

    private void taiDuLieu() {
        tableModel.setRowCount(0);
        List<PhongChieu> list = controller.danhSach();
        for (PhongChieu p : list) {
            tableModel.addRow(new Object[]{p.getId(), p.getTenPhong(), p.getSoHang(), p.getSoCot(),
                    p.getSoHangThuong(), p.getSoHangVip(), p.getSoHangDoi(), p.getTongSoGhe()});
        }
    }

    private void napVaoForm(int row) {
        dangSuaId = (Integer) tableModel.getValueAt(row, 0);
        txtTen.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtSoHang.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtSoCot.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        txtSoHangThuong.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        txtSoHangVip.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        txtSoHangDoi.setText(String.valueOf(tableModel.getValueAt(row, 6)));
    }

    private PhongChieu layTuForm() throws ValidationException {
        int soHang, soCot, soHangThuong, soHangVip, soHangDoi;
        try {
            soHang = Integer.parseInt(txtSoHang.getText().trim());
            soCot = Integer.parseInt(txtSoCot.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Số hàng và số cột phải là số nguyên");
        }
        try {
            soHangThuong = txtSoHangThuong.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtSoHangThuong.getText().trim());
            soHangVip = txtSoHangVip.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtSoHangVip.getText().trim());
            soHangDoi = txtSoHangDoi.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtSoHangDoi.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Số hàng Thường/VIP/Đôi phải là số nguyên");
        }
        PhongChieu p = new PhongChieu();
        p.setTenPhong(txtTen.getText().trim());
        p.setSoHang(soHang);
        p.setSoCot(soCot);
        p.setSoHangThuong(soHangThuong);
        p.setSoHangVip(soHangVip);
        p.setSoHangDoi(soHangDoi);
        return p;
    }

    private void them() {
        try {
            controller.themPhong(layTuForm());
            JOptionPane.showMessageDialog(this, "Thêm phòng chiếu thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sua() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng chiếu để sửa");
            return;
        }
        try {
            PhongChieu p = layTuForm();
            p.setId(dangSuaId);
            controller.suaPhong(p);
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoa() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phòng chiếu để xóa");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa phòng chiếu này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            controller.xoaPhong(dangSuaId);
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể xóa phòng chiếu này vì đang có suất chiếu sử dụng phòng này.\n" +
                            "Vui lòng xóa các suất chiếu liên quan trước.",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaTrangForm() {
        dangSuaId = null;
        txtTen.setText("");
        txtSoHang.setText("");
        txtSoCot.setText("");
        txtSoHangThuong.setText("");
        txtSoHangVip.setText("");
        txtSoHangDoi.setText("");
        table.clearSelection();
    }
}
