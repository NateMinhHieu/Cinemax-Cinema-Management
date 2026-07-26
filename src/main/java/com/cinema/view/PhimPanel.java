package com.cinema.view;

import com.cinema.controller.PhimController;
import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.Phim;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PhimPanel extends JPanel {

    private final PhimController controller;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtTen = new JTextField();
    private final JTextField txtTheLoai = new JTextField();
    private final JTextField txtThoiLuong = new JTextField();
    private final JTextField txtDaoDien = new JTextField();
    private final JTextField txtDiem = new JTextField();
    private final JTextArea txtMoTa = new JTextArea(3, 20);
    private final JTextField txtTimKiem = new JTextField(15);

    private Integer dangSuaId = null;

    /** Callback được gọi khi dữ liệu phim thay đổi (thêm/sửa/xóa thành công), để các
     * panel khác (SuatChieuPanel, DatVePanel) tự làm mới ngay, không cần đợi chuyển tab. */
    private Runnable onDuLieuThayDoi;

    public void setOnDuLieuThayDoi(Runnable callback) {
        this.onDuLieuThayDoi = callback;
    }

    private void baoDuLieuDaThayDoi() {
        if (onDuLieuThayDoi != null) {
            onDuLieuThayDoi.run();
        }
    }

    public PhimPanel(PhimController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(AppTheme.MAU_NEN_NHE);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Tên phim", "Thể loại", "Thời lượng (phút)", "Đạo diễn", "Điểm"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        AppTheme.apDungStyleBang(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                napDuLieuVaoForm(table.getSelectedRow());
            }
        });

        add(taoTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(taoFormPanel(), BorderLayout.SOUTH);

        taiDuLieu();
    }

    private JPanel taoTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Tìm theo tên:"));
        panel.add(txtTimKiem);
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");
        btnTim.addActionListener(e -> taiDuLieu());
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            taiDuLieu();
        });
        panel.add(btnTim);
        panel.add(btnLamMoi);
        return panel;
    }

    private JPanel taoFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin phim"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, gbc, row++, "Tên phim (*):", txtTen);
        addRow(form, gbc, row++, "Thể loại:", txtTheLoai);
        addRow(form, gbc, row++, "Thời lượng (phút, *):", txtThoiLuong);
        addRow(form, gbc, row++, "Đạo diễn:", txtDaoDien);
        addRow(form, gbc, row++, "Điểm đánh giá (0-10):", txtDiem);

        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        form.add(new JScrollPane(txtMoTa), gbc);
        gbc.gridwidth = 1;
        row++;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnThem = AppTheme.nutChinh("Thêm");
        JButton btnSua = AppTheme.nutSua("Cập nhật");
        JButton btnXoa = AppTheme.nutXoa("Xóa");
        JButton btnXoaForm = new JButton("Xóa trắng form");

        btnThem.addActionListener(e -> themPhim());
        btnSua.addActionListener(e -> suaPhim());
        btnXoa.addActionListener(e -> xoaPhim());
        btnXoaForm.addActionListener(e -> xoaTrangForm());

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnXoaForm);

        gbc.gridx = 0;
        gbc.gridy = row;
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
        List<Phim> list = controller.tim(txtTimKiem.getText());
        for (Phim p : list) {
            tableModel.addRow(new Object[]{p.getId(), p.getTenPhim(), p.getTheLoai(),
                    p.getThoiLuongPhut(), p.getDaoDien(), p.getDiemDanhGia()});
        }
    }

    private void napDuLieuVaoForm(int row) {
        dangSuaId = (Integer) tableModel.getValueAt(row, 0);
        txtTen.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtTheLoai.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtThoiLuong.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        txtDaoDien.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        txtDiem.setText(String.valueOf(tableModel.getValueAt(row, 5)));
        // mô tả không hiển thị trên bảng -> tìm lại từ danh sách đầy đủ
        for (Phim p : controller.danhSach()) {
            if (p.getId() == dangSuaId) {
                txtMoTa.setText(p.getMoTa());
                break;
            }
        }
    }

    private Phim layDuLieuTuForm() throws ValidationException {
        int thoiLuong;
        double diem;
        try {
            thoiLuong = Integer.parseInt(txtThoiLuong.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Thời lượng phải là số nguyên");
        }
        try {
            String diemText = txtDiem.getText().trim();
            diem = diemText.isEmpty() ? 0 : Double.parseDouble(diemText);
        } catch (NumberFormatException e) {
            throw new ValidationException("Điểm đánh giá phải là số");
        }
        Phim p = new Phim();
        p.setTenPhim(txtTen.getText().trim());
        p.setTheLoai(txtTheLoai.getText().trim());
        p.setThoiLuongPhut(thoiLuong);
        p.setDaoDien(txtDaoDien.getText().trim());
        p.setMoTa(txtMoTa.getText().trim());
        p.setDiemDanhGia(diem);
        return p;
    }

    private void themPhim() {
        try {
            Phim p = layDuLieuTuForm();
            controller.themPhim(p);
            JOptionPane.showMessageDialog(this, "Thêm phim thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaPhim() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phim trong bảng để sửa");
            return;
        }
        try {
            Phim p = layDuLieuTuForm();
            p.setId(dangSuaId);
            controller.suaPhim(p);
            JOptionPane.showMessageDialog(this, "Cập nhật phim thành công!");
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

    private void xoaPhim() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phim trong bảng để xóa");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa phim này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            controller.xoaPhim(dangSuaId);
            JOptionPane.showMessageDialog(this, "Xóa phim thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể xóa phim này vì đang có suất chiếu sử dụng phim này.\n" +
                            "Vui lòng xóa các suất chiếu liên quan trước.",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaTrangForm() {
        dangSuaId = null;
        txtTen.setText("");
        txtTheLoai.setText("");
        txtThoiLuong.setText("");
        txtDaoDien.setText("");
        txtDiem.setText("");
        txtMoTa.setText("");
        table.clearSelection();
    }
}
