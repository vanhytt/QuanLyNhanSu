package vn.edu.hau.qlns;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Tab Tính lương & Xuất file TXT/CSV (Phần của Đăng).
 * Kết nối CSDL qua KetNoiDB (JDBC + PreparedStatement), hiển thị bằng JTable,
 * và xuất báo cáo ra file TXT/CSV bằng BufferedWriter (UTF-8).
 */
public class TabLuong extends JPanel {
    public static final int NGAY_CONG_CHUAN = 26;

    private final DecimalFormat dinhDangTien = new DecimalFormat("#,##0");

    // Các ô nhập liệu
    private final JTextField txtMaNV = new JTextField(12);
    private final JTextField txtHoTen = new JTextField(16);
    private final JTextField txtLuongCB = new JTextField(12);
    private final JTextField txtNgayCong = new JTextField(12);
    private final JTextField txtPhuCap = new JTextField(12);
    private final JTextField txtThuong = new JTextField(12);

    // Các nút chức năng
    private final JButton btnTinhLuong = new JButton("Tính & Lưu lương");
    private final JButton btnTaiLai = new JButton("Tải lại");
    private final JButton btnXuatTXT = new JButton("Xuất file TXT");
    private final JButton btnXuatCSV = new JButton("Xuất file CSV");

    // Bảng dữ liệu và nhãn tổng kết
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel lblTongKet = new JLabel("Tổng nhân viên: 0 | Tổng quỹ lương: 0 VNĐ");

    // Danh sách dữ liệu gốc (giữ số nguyên/thực chưa định dạng để tính toán và xuất CSV)
    private final List<DongLuong> danhSachLuong = new ArrayList<>();

    /** Lớp nội bộ lưu thông tin một dòng trong bảng lương. */
    private static class DongLuong {
        String maNV;
        String hoTen;
        String maPB;
        double luongCoBan;
        int soNgayCong;
        double phuCap;
        double thuong;
        double thucLinh;

        DongLuong(String maNV, String hoTen, String maPB, double luongCoBan,
                  int soNgayCong, double phuCap, double thuong, double thucLinh) {
            this.maNV = maNV;
            this.hoTen = hoTen;
            this.maPB = maPB;
            this.luongCoBan = luongCoBan;
            this.soNgayCong = soNgayCong;
            this.phuCap = phuCap;
            this.thuong = thuong;
            this.thucLinh = thucLinh;
        }
    }

    public TabLuong() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 1. Vùng NORTH: Tiêu đề + Form nhập thông tin tính lương
        JLabel lblTieuDe = new JLabel("BẢNG TÍNH LƯƠNG NHÂN VIÊN & XUẤT FILE", SwingConstants.CENTER);
        lblTieuDe.setFont(new Font("SansSerif", Font.BOLD, 16));

        txtMaNV.setEditable(false);
        txtHoTen.setEditable(false);
        txtLuongCB.setEditable(false);

        JPanel pnNhap = new JPanel(new GridLayout(3, 4, 8, 6));
        pnNhap.setBorder(BorderFactory.createTitledBorder("Thông tin tính lương (chọn 1 nhân viên trong bảng)"));
        pnNhap.add(new JLabel("Mã NV:"));
        pnNhap.add(txtMaNV);
        pnNhap.add(new JLabel("Họ tên:"));
        pnNhap.add(txtHoTen);
        pnNhap.add(new JLabel("Lương cơ bản:"));
        pnNhap.add(txtLuongCB);
        pnNhap.add(new JLabel("Số ngày công (0-31):"));
        pnNhap.add(txtNgayCong);
        pnNhap.add(new JLabel("Phụ cấp (VNĐ):"));
        pnNhap.add(txtPhuCap);
        pnNhap.add(new JLabel("Thưởng (VNĐ):"));
        pnNhap.add(txtThuong);

        JPanel pnTren = new JPanel(new BorderLayout(6, 6));
        pnTren.add(lblTieuDe, BorderLayout.NORTH);
        pnTren.add(pnNhap, BorderLayout.CENTER);
        add(pnTren, BorderLayout.NORTH);

        // 2. Vùng CENTER: Bảng lương JTable
        String[] cot = {"Mã NV", "Họ tên", "Mã PB", "Lương CB", "Ngày công", "Phụ cấp", "Thưởng", "Thực lĩnh"};
        model = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hienThiDongDangChon();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách lương nhân viên"));
        add(scrollPane, BorderLayout.CENTER);

        // 3. Vùng SOUTH: Hàng nút thao tác + Nhãn tổng kết
        JPanel pnNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnNut.add(btnTinhLuong);
        pnNut.add(btnTaiLai);
        pnNut.add(btnXuatTXT);
        pnNut.add(btnXuatCSV);

        lblTongKet.setFont(new Font("SansSerif", Font.BOLD, 12));
        JPanel pnThongKe = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pnThongKe.add(lblTongKet);

        JPanel pnDuoi = new JPanel(new BorderLayout(4, 4));
        pnDuoi.add(pnNut, BorderLayout.NORTH);
        pnDuoi.add(pnThongKe, BorderLayout.SOUTH);
        add(pnDuoi, BorderLayout.SOUTH);

        // Đăng ký sự kiện bằng lambda (Lab 7)
        btnTinhLuong.addActionListener(e -> xuLyTinhVaLuuLuong());
        btnTaiLai.addActionListener(e -> taiDuLieuBangLuong());
        btnXuatTXT.addActionListener(e -> xuatFileTXT());
        btnXuatCSV.addActionListener(e -> xuatFileCSV());

        // Tự động tạo bảng bang_luong (nếu chưa có) và nạp dữ liệu từ MySQL
        taoBangLuongNeuChuaCo();
        taiDuLieuBangLuong();
    }

    /**
     * Công thức tính lương thực lĩnh:
     * Thực lĩnh = (Lương cơ bản / 26) * Số ngày công + Phụ cấp + Thưởng.
     */
    public static double tinhThucLinh(double luongCoBan, int soNgayCong, double phuCap, double thuong) {
        return Math.round((luongCoBan / NGAY_CONG_CHUAN) * soNgayCong + phuCap + thuong);
    }

    /** Tạo bảng bang_luong trong CSDL quan_ly_nhan_su nếu chưa tồn tại (Lab 6). */
    private void taoBangLuongNeuChuaCo() {
        String sql = "CREATE TABLE IF NOT EXISTS bang_luong ("
                + "ma_nv VARCHAR(20) NOT NULL PRIMARY KEY, "
                + "so_ngay_cong INT NOT NULL DEFAULT 26, "
                + "phu_cap DOUBLE NOT NULL DEFAULT 0, "
                + "thuong DOUBLE NOT NULL DEFAULT 0, "
                + "thuc_linh DOUBLE NOT NULL DEFAULT 0"
                + ")";
        try (Connection conn = KetNoiDB.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể khởi tạo bảng lương: " + ex.getMessage(),
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Đọc danh sách nhân viên và thông tin lương từ CSDL lên JTable. */
    private void taiDuLieuBangLuong() {
        model.setRowCount(0);
        danhSachLuong.clear();

        String sql = "SELECT nv.ma_nv, nv.ho_ten, nv.ma_pb, nv.luong_co_ban, "
                + "COALESCE(bl.so_ngay_cong, 26) AS so_ngay_cong, "
                + "COALESCE(bl.phu_cap, 0) AS phu_cap, "
                + "COALESCE(bl.thuong, 0) AS thuong, "
                + "bl.thuc_linh "
                + "FROM nhan_vien nv "
                + "LEFT JOIN bang_luong bl ON nv.ma_nv = bl.ma_nv "
                + "ORDER BY nv.ma_nv";

        double tongQuyLuong = 0;
        try (Connection conn = KetNoiDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String maNV = rs.getString("ma_nv");
                String hoTen = rs.getString("ho_ten");
                String maPB = rs.getString("ma_pb");
                double luongCB = rs.getDouble("luong_co_ban");
                int ngayCong = rs.getInt("so_ngay_cong");
                double phuCap = rs.getDouble("phu_cap");
                double thuong = rs.getDouble("thuong");

                // Nếu nhân viên chưa có bản ghi trong bang_luong thì tự tính theo công thức
                double thucLinh = rs.getObject("thuc_linh") != null
                        ? rs.getDouble("thuc_linh")
                        : tinhThucLinh(luongCB, ngayCong, phuCap, thuong);

                DongLuong dong = new DongLuong(maNV, hoTen, maPB, luongCB, ngayCong, phuCap, thuong, thucLinh);
                danhSachLuong.add(dong);
                tongQuyLuong += thucLinh;

                model.addRow(new Object[]{
                    maNV,
                    hoTen,
                    maPB,
                    dinhDangTien.format(luongCB),
                    ngayCong,
                    dinhDangTien.format(phuCap),
                    dinhDangTien.format(thuong),
                    dinhDangTien.format(thucLinh)
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải dữ liệu bảng lương: " + ex.getMessage(),
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }

        lblTongKet.setText("Tổng nhân viên: " + danhSachLuong.size()
                + " | Tổng quỹ lương: " + dinhDangTien.format(tongQuyLuong) + " VNĐ");
    }

    /** Đổ dữ liệu của dòng đang chọn trên JTable lên các ô nhập liệu. */
    private void hienThiDongDangChon() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= danhSachLuong.size()) {
            return;
        }
        DongLuong d = danhSachLuong.get(row);
        txtMaNV.setText(d.maNV);
        txtHoTen.setText(d.hoTen);
        txtLuongCB.setText(String.valueOf(Math.round(d.luongCoBan)));
        txtNgayCong.setText(String.valueOf(d.soNgayCong));
        txtPhuCap.setText(String.valueOf(Math.round(d.phuCap)));
        txtThuong.setText(String.valueOf(Math.round(d.thuong)));
    }

    /** Kiểm tra dữ liệu nhập, tính lương thực lĩnh và lưu vào bảng bang_luong. */
    private void xuLyTinhVaLuuLuong() {
        String maNV = txtMaNV.getText().trim();
        if (maNV.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một nhân viên trong bảng trước khi tính lương.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double luongCB;
        int ngayCong;
        double phuCap;
        double thuong;
        try {
            luongCB = Double.parseDouble(txtLuongCB.getText().trim());
            ngayCong = Integer.parseInt(txtNgayCong.getText().trim());
            phuCap = Double.parseDouble(txtPhuCap.getText().trim().replace(',', '.'));
            thuong = Double.parseDouble(txtThuong.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Số ngày công phải là số nguyên; phụ cấp và thưởng phải là số hợp lệ.",
                    "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (ngayCong < 0 || ngayCong > 31) {
            JOptionPane.showMessageDialog(this,
                    "Số ngày công phải nằm trong khoảng từ 0 đến 31.",
                    "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            txtNgayCong.requestFocus();
            return;
        }
        if (phuCap < 0 || thuong < 0) {
            JOptionPane.showMessageDialog(this,
                    "Phụ cấp và thưởng không được âm.",
                    "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double thucLinh = tinhThucLinh(luongCB, ngayCong, phuCap, thuong);

        String sql = "INSERT INTO bang_luong (ma_nv, so_ngay_cong, phu_cap, thuong, thuc_linh) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "so_ngay_cong = VALUES(so_ngay_cong), "
                + "phu_cap = VALUES(phu_cap), "
                + "thuong = VALUES(thuong), "
                + "thuc_linh = VALUES(thuc_linh)";

        try (Connection conn = KetNoiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.setInt(2, ngayCong);
            ps.setDouble(3, phuCap);
            ps.setDouble(4, thuong);
            ps.setDouble(5, thucLinh);
            ps.executeUpdate();

            taiDuLieuBangLuong();
            JOptionPane.showMessageDialog(this,
                    "Đã tính và lưu lương cho nhân viên " + maNV
                            + "\nThực lĩnh: " + dinhDangTien.format(thucLinh) + " VNĐ",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi lưu bảng lương: " + ex.getMessage(),
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Xuất bảng lương ra file văn bản (.txt) có căn cột rõ ràng bằng BufferedWriter (Lab 5). */
    private void xuatFileTXT() {
        if (danhSachLuong.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có dữ liệu bảng lương để xuất.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File file = chonFileLuu("bang_luong.txt", "Text Files (*.txt)", "txt");
        if (file == null) {
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            bw.write("==================== BẢNG LƯƠNG NHÂN VIÊN ====================");
            bw.newLine();
            bw.write(String.format("%-8s %-22s %-8s %12s %6s %12s %12s %14s",
                    "Mã NV", "Họ tên", "Mã PB", "Lương CB", "Công", "Phụ cấp", "Thưởng", "Thực lĩnh"));
            bw.newLine();
            bw.write("----------------------------------------------------------------------------------------------------");
            bw.newLine();

            double tongQuyLuong = 0;
            for (DongLuong d : danhSachLuong) {
                tongQuyLuong += d.thucLinh;
                bw.write(String.format("%-8s %-22s %-8s %12s %6d %12s %12s %14s",
                        d.maNV,
                        d.hoTen,
                        d.maPB != null ? d.maPB : "",
                        dinhDangTien.format(d.luongCoBan),
                        d.soNgayCong,
                        dinhDangTien.format(d.phuCap),
                        dinhDangTien.format(d.thuong),
                        dinhDangTien.format(d.thucLinh)));
                bw.newLine();
            }

            bw.write("----------------------------------------------------------------------------------------------------");
            bw.newLine();
            bw.write("Tổng số nhân viên: " + danhSachLuong.size());
            bw.newLine();
            bw.write("Tổng quỹ lương   : " + dinhDangTien.format(tongQuyLuong) + " VNĐ");
            bw.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi ghi file TXT: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Xuất file TXT thành công!\nĐường dẫn: " + file.getAbsolutePath()
                        + "\nDung lượng: " + file.length() + " byte",
                "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Xuất bảng lương ra file CSV (.csv) chuẩn UTF-8 có BOM để mở tiếng Việt đúng trong Excel. */
    private void xuatFileCSV() {
        if (danhSachLuong.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có dữ liệu bảng lương để xuất.",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        File file = chonFileLuu("bang_luong.csv", "CSV Files (*.csv)", "csv");
        if (file == null) {
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(file, StandardCharsets.UTF_8))) {
            // Ghi BOM UTF-8 để Microsoft Excel hiển thị đúng tiếng Việt có dấu
            bw.write('\uFEFF');
            bw.write("Ma NV,Ho ten,Ma PB,Luong co ban,So ngay cong,Phu cap,Thuong,Thuc linh");
            bw.newLine();

            for (DongLuong d : danhSachLuong) {
                bw.write(chuanHoaCSV(d.maNV) + ","
                        + chuanHoaCSV(d.hoTen) + ","
                        + chuanHoaCSV(d.maPB != null ? d.maPB : "") + ","
                        + Math.round(d.luongCoBan) + ","
                        + d.soNgayCong + ","
                        + Math.round(d.phuCap) + ","
                        + Math.round(d.thuong) + ","
                        + Math.round(d.thucLinh));
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi ghi file CSV: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Xuất file CSV thành công!\nĐường dẫn: " + file.getAbsolutePath()
                        + "\nDung lượng: " + file.length() + " byte",
                "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Mở hộp thoại chọn nơi lưu file và tự bổ sung đuôi mở rộng nếu người dùng không gõ. */
    private File chonFileLuu(String tenMacDinh, String moTaBoLoc, String duoiMoRong) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(tenMacDinh));
        chooser.setFileFilter(new FileNameExtensionFilter(moTaBoLoc, duoiMoRong));

        int ketQua = chooser.showSaveDialog(this);
        if (ketQua != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith("." + duoiMoRong)) {
            file = new File(file.getAbsolutePath() + "." + duoiMoRong);
        }
        return file;
    }

    /** Bọc chuỗi trong dấu ngoặc kép nếu có dấu phẩy hoặc ngoặc kép để đúng chuẩn CSV. */
    private static String chuanHoaCSV(String s) {
        if (s == null) {
            return "";
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}