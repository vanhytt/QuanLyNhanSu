package vn.edu.hau.qlns;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TabPhongBan extends JPanel {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/quan_ly_nhan_su?useUnicode=true&characterEncoding=utf8";
    private static final String USER_NAME = "root";
    private static final String PASSWORD = "";

    // Phần Phòng ban
    private final JTextField txtMaPB = new JTextField(12);
    private final JTextField txtTenPB = new JTextField(20);
    private final JLabel lblTongPB = new JLabel("Tổng số phòng ban: 0");

    private final DefaultTableModel modelPB = new DefaultTableModel(
            new String[]{"Mã PB", "Tên phòng ban"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablePB = new JTable(modelPB);

    // Phần Tìm kiếm nhân viên theo mã NV
    private final JTextField txtTimMaNV = new JTextField(14);
    private final DefaultTableModel modelNV = new DefaultTableModel(
            new String[]{"Mã NV", "Họ tên", "Mã PB", "Lương cơ bản"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableNV = new JTable(modelNV);

    public TabPhongBan() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // 1. Khu vực Phòng ban (phía trên)
        JPanel pnTop = new JPanel(new BorderLayout(6, 6));
        pnTop.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Quản lý phòng ban",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        JPanel pnFormPB = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnFormPB.add(new JLabel("Mã PB:"));
        pnFormPB.add(txtMaPB);
        pnFormPB.add(new JLabel("Tên phòng ban:"));
        pnFormPB.add(txtTenPB);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        JButton btnLamMoi = new JButton("Làm mới");
        pnFormPB.add(btnThem);
        pnFormPB.add(btnSua);
        pnFormPB.add(btnXoa);
        pnFormPB.add(btnLamMoi);

        tablePB.setRowHeight(20);
        JScrollPane scrollPB = new JScrollPane(tablePB);
        scrollPB.setPreferredSize(new Dimension(0, 140));

        lblTongPB.setHorizontalAlignment(SwingConstants.RIGHT);
        pnTop.add(pnFormPB, BorderLayout.NORTH);
        pnTop.add(scrollPB, BorderLayout.CENTER);
        pnTop.add(lblTongPB, BorderLayout.SOUTH);

        // 2. Khu vực Tìm kiếm nhân viên theo mã NV (phía dưới)
        JPanel pnBottom = new JPanel(new BorderLayout(6, 6));
        pnBottom.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Tìm kiếm nhân viên theo mã NV",
                TitledBorder.LEFT,
                TitledBorder.TOP
        ));

        JPanel pnTimNV = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnTimNV = new JButton("Tìm kiếm");
        JButton btnTatCaNV = new JButton("Hiện tất cả");
        pnTimNV.add(new JLabel("Mã nhân viên:"));
        pnTimNV.add(txtTimMaNV);
        pnTimNV.add(btnTimNV);
        pnTimNV.add(btnTatCaNV);

        tableNV.setRowHeight(20);
        JScrollPane scrollNV = new JScrollPane(tableNV);
        scrollNV.setPreferredSize(new Dimension(0, 150));

        pnBottom.add(pnTimNV, BorderLayout.NORTH);
        pnBottom.add(scrollNV, BorderLayout.CENTER);

        add(pnTop, BorderLayout.NORTH);
        add(pnBottom, BorderLayout.CENTER);

        // Sự kiện chọn dòng bảng phòng ban
        tablePB.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tablePB.getSelectedRow();
                if (row >= 0) {
                    txtMaPB.setText(modelPB.getValueAt(row, 0).toString());
                    txtTenPB.setText(modelPB.getValueAt(row, 1).toString());
                    txtMaPB.setEditable(false);
                }
            }
        });

        btnThem.addActionListener(e -> themPhongBan());
        btnSua.addActionListener(e -> suaPhongBan());
        btnXoa.addActionListener(e -> xoaPhongBan());
        btnLamMoi.addActionListener(e -> lamMoiFormPB());

        btnTimNV.addActionListener(e -> timNhanVienTheoMa(txtTimMaNV.getText().trim()));
        btnTatCaNV.addActionListener(e -> {
            txtTimMaNV.setText("");
            timNhanVienTheoMa("");
        });
        txtTimMaNV.addActionListener(e -> timNhanVienTheoMa(txtTimMaNV.getText().trim()));

        taiDanhSachPhongBan();
        timNhanVienTheoMa("");
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
    }

    public void taiDanhSachPhongBan() {
        modelPB.setRowCount(0);
        String sql = "SELECT ma_pb, ten_pb FROM phong_ban ORDER BY ma_pb";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelPB.addRow(new Object[]{
                        rs.getString("ma_pb"),
                        rs.getString("ten_pb")
                });
            }
            lblTongPB.setText("Tổng số phòng ban: " + modelPB.getRowCount());
        } catch (SQLException ex) {
            baoLoi("Lỗi tải danh sách phòng ban: " + ex.getMessage());
        }
    }

    private void themPhongBan() {
        String maPB = txtMaPB.getText().trim();
        String tenPB = txtTenPB.getText().trim();
        if (maPB.isEmpty() || tenPB.isEmpty()) {
            baoLoi("Vui lòng nhập đầy đủ Mã PB và Tên phòng ban.");
            return;
        }

        String sql = "INSERT INTO phong_ban(ma_pb, ten_pb) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPB);
            ps.setString(2, tenPB);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Thêm phòng ban thành công.");
            taiDanhSachPhongBan();
            lamMoiFormPB();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                baoLoi("Mã phòng ban '" + maPB + "' đã tồn tại.");
            } else {
                baoLoi("Lỗi thêm phòng ban: " + ex.getMessage());
            }
        }
    }

    private void suaPhongBan() {
        String maPB = txtMaPB.getText().trim();
        String tenPB = txtTenPB.getText().trim();
        if (maPB.isEmpty()) {
            baoLoi("Hãy chọn phòng ban cần sửa.");
            return;
        }
        if (tenPB.isEmpty()) {
            baoLoi("Tên phòng ban không được để trống.");
            return;
        }

        String sql = "UPDATE phong_ban SET ten_pb = ? WHERE ma_pb = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenPB);
            ps.setString(2, maPB);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                baoLoi("Không tìm thấy phòng ban có mã: " + maPB);
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật phòng ban thành công.");
                taiDanhSachPhongBan();
                lamMoiFormPB();
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi cập nhật phòng ban: " + ex.getMessage());
        }
    }

    private void xoaPhongBan() {
        String maPB = txtMaPB.getText().trim();
        if (maPB.isEmpty()) {
            baoLoi("Hãy chọn phòng ban cần xóa.");
            return;
        }

        int chon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa phòng ban '" + maPB + "'?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM phong_ban WHERE ma_pb = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPB);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                baoLoi("Không tìm thấy phòng ban có mã: " + maPB);
            } else {
                JOptionPane.showMessageDialog(this, "Xóa phòng ban thành công.");
                taiDanhSachPhongBan();
                lamMoiFormPB();
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                baoLoi("Không thể xóa phòng ban '" + maPB + "' vì đang có nhân viên thuộc phòng ban này.");
            } else {
                baoLoi("Lỗi xóa phòng ban: " + ex.getMessage());
            }
        }
    }

    public void timNhanVienTheoMa(String maNV) {
        modelNV.setRowCount(0);
        String tuKhoa = maNV == null ? "" : maNV.trim();
        String sql = "SELECT ma_nv, ho_ten, ma_pb, luong_co_ban "
                   + "FROM nhan_vien "
                   + "WHERE ma_nv LIKE ? "
                   + "ORDER BY ma_nv";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelNV.addRow(new Object[]{
                            rs.getString("ma_nv"),
                            rs.getString("ho_ten"),
                            rs.getString("ma_pb"),
                            String.format("%.0f", rs.getDouble("luong_co_ban"))
                    });
                }
            }
        } catch (SQLException ex) {
            baoLoi("Lỗi tìm kiếm nhân viên: " + ex.getMessage());
        }
    }

    private void lamMoiFormPB() {
        txtMaPB.setText("");
        txtTenPB.setText("");
        txtMaPB.setEditable(true);
        tablePB.clearSelection();
    }

    private void baoLoi(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Thông báo", JOptionPane.WARNING_MESSAGE);
    }
}