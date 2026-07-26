package com.cinema.view;

import com.cinema.controller.PhimController;
import com.cinema.controller.PhongChieuController;
import com.cinema.controller.SuatChieuController;
import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.Phim;
import com.cinema.model.PhongChieu;
import com.cinema.model.SuatChieu;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class SuatChieuPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final SuatChieuController controller;
    private final PhimController phimController;
    private final PhongChieuController phongChieuController;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<Phim> cbPhim = new JComboBox<>();
    private final JComboBox<PhongChieu> cbPhong = new JComboBox<>();
    private final JTextField txtThoiGian = new JTextField();
    private final JTextField txtGiaVe = new JTextField();

    private Integer dangSuaId = null;

    /** Callback được gọi ngay khi dữ liệu suất chiếu thay đổi (thêm/sửa/xóa thành công),
     * để các panel khác (như DatVePanel) có thể tự làm mới ngay lập tức, không phụ thuộc
     * vào việc người dùng có chuyển tab hay không. */
    private Runnable onDuLieuThayDoi;

    public void setOnDuLieuThayDoi(Runnable callback) {
        this.onDuLieuThayDoi = callback;
    }

    private void baoDuLieuDaThayDoi() {
        if (onDuLieuThayDoi != null) {
            onDuLieuThayDoi.run();
        }
    }

    public SuatChieuPanel(SuatChieuController controller, PhimController phimController,
                           PhongChieuController phongChieuController) {
        this.controller = controller;
        this.phimController = phimController;
        this.phongChieuController = phongChieuController;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Phim", "Phòng", "Thời gian", "Giá vé gốc"}, 0) {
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

        lamMoiComboBox();
        taiDuLieu();
    }

    public void lamMoiComboBox() {
        cbPhim.removeAllItems();
        for (Phim p : phimController.danhSach()) cbPhim.addItem(p);
        cbPhong.removeAllItems();
        for (PhongChieu p : phongChieuController.danhSach()) cbPhong.addItem(p);
    }

    private JPanel taoFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin suất chiếu"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Phim (*):", cbPhim);
        addRow(form, gbc, 1, "Phòng chiếu (*):", cbPhong);
        addRow(form, gbc, 2, "Thời gian (dd/MM/yyyy HH:mm) (*):", txtThoiGian);
        addRow(form, gbc, 3, "Giá vé gốc (VNĐ) (*):", txtGiaVe);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLamMoiCombo = new JButton("Tải lại Phim/Phòng");
        JButton btnThem = AppTheme.nutChinh("Thêm");
        JButton btnSua = AppTheme.nutSua("Cập nhật");
        JButton btnXoa = AppTheme.nutXoa("Xóa");
        JButton btnClear = new JButton("Xóa trắng form");

        btnLamMoiCombo.addActionListener(e -> lamMoiComboBox());
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnClear.addActionListener(e -> xoaTrangForm());

        buttonPanel.add(btnLamMoiCombo);
        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        form.add(buttonPanel, gbc);

        return form;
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
        List<SuatChieu> list = controller.danhSach();
        for (SuatChieu s : list) {
            tableModel.addRow(new Object[]{s.getId(), s.getTenPhim(), s.getTenPhong(),
                    s.getThoiGianBatDau().format(FMT), s.getGiaVeGoc()});
        }
    }

    private void napVaoForm(int row) {
        dangSuaId = (Integer) tableModel.getValueAt(row, 0);
        for (SuatChieu s : controller.danhSach()) {
            if (s.getId() == dangSuaId) {
                for (int i = 0; i < cbPhim.getItemCount(); i++) {
                    if (cbPhim.getItemAt(i).getId() == s.getPhimId()) cbPhim.setSelectedIndex(i);
                }
                for (int i = 0; i < cbPhong.getItemCount(); i++) {
                    if (cbPhong.getItemAt(i).getId() == s.getPhongId()) cbPhong.setSelectedIndex(i);
                }
                txtThoiGian.setText(s.getThoiGianBatDau().format(FMT));
                txtGiaVe.setText(String.valueOf(s.getGiaVeGoc()));
                break;
            }
        }
    }

    private SuatChieu layTuForm() throws ValidationException {
        Phim phim = (Phim) cbPhim.getSelectedItem();
        PhongChieu phong = (PhongChieu) cbPhong.getSelectedItem();
        if (phim == null || phong == null) {
            throw new ValidationException("Vui lòng chọn phim và phòng chiếu (thêm phim/phòng trước nếu danh sách trống)");
        }
        LocalDateTime thoiGian;
        try {
            thoiGian = LocalDateTime.parse(txtThoiGian.getText().trim(), FMT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Thời gian không đúng định dạng dd/MM/yyyy HH:mm (VD: 25/12/2026 19:30)");
        }
        double giaVe;
        try {
            giaVe = Double.parseDouble(txtGiaVe.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Giá vé phải là số");
        }
        SuatChieu s = new SuatChieu();
        s.setPhimId(phim.getId());
        s.setPhongId(phong.getId());
        s.setThoiGianBatDau(thoiGian);
        s.setGiaVeGoc(giaVe);
        return s;
    }

    private void them() {
        try {
            controller.themSuatChieu(layTuForm());
            JOptionPane.showMessageDialog(this, "Thêm suất chiếu thành công!");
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
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một suất chiếu để sửa");
            return;
        }
        try {
            SuatChieu s = layTuForm();
            s.setId(dangSuaId);
            controller.suaSuatChieu(s);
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
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một suất chiếu để xóa");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa suất chiếu này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            controller.xoaSuatChieu(dangSuaId);
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể xóa suất chiếu này vì đã có vé được đặt cho suất chiếu này.\n" +
                            "Vui lòng hủy các vé liên quan trước (ở tab Đặt vé).",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaTrangForm() {
        dangSuaId = null;
        txtThoiGian.setText("");
        txtGiaVe.setText("");
        table.clearSelection();
    }
}
