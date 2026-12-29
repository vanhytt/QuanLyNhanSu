package vn.edu.hau.qlns;


import java.awt.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class TabNhanVien extends JPanel {
   private JTextField txtMaNV, txtHoTen, txtMaPB, txtLuongCoBan;
   private JButton btnThem, btnSua, btnXoa, btnXoaTrang;
   private JTable tableNhanVien;
   private DefaultTableModel tableModel;


   public TabNhanVien() {
       setLayout(new BorderLayout(10, 10));
       setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


       // --- Vùng Form nhập liệu ---
       JPanel pnForm = new JPanel(new GridLayout(4, 2, 8, 8));
       pnForm.setBorder(BorderFactory.createTitledBorder("Thông tin Nhân viên"));


       pnForm.add(new JLabel("Mã Nhân Viên:"));
       txtMaNV = new JTextField();
       pnForm.add(txtMaNV);


       pnForm.add(new JLabel("Họ và Tên:"));
       txtHoTen = new JTextField();
       pnForm.add(txtHoTen);


       pnForm.add(new JLabel("Mã Phòng Ban:"));
       txtMaPB = new JTextField();
       pnForm.add(txtMaPB);


       pnForm.add(new JLabel("Lương Cơ Bản:"));
       txtLuongCoBan = new JTextField();
       pnForm.add(txtLuongCoBan);


       // --- Vùng Nút thao tác ---
       JPanel pnNut = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
       btnThem = new JButton("Thêm");
       btnSua = new JButton("Sửa");
       btnXoa = new JButton("Xóa");
       btnXoaTrang = new JButton("Xóa trắng");


       pnNut.add(btnThem);
       pnNut.add(btnSua);
       pnNut.add(btnXoa);
       pnNut.add(btnXoaTrang);


       JPanel pnNorth = new JPanel(new BorderLayout());
       pnNorth.add(pnForm, BorderLayout.CENTER);
       pnNorth.add(pnNut, BorderLayout.SOUTH);
       add(pnNorth, BorderLayout.NORTH);


       // --- Bảng JTable hiển thị danh sách ---
       String[] columnNames = {"Mã NV", "Họ và Tên", "Mã PB", "Lương cơ bản"};
       tableModel = new DefaultTableModel(columnNames, 0);
       tableNhanVien = new JTable(tableModel);
       JScrollPane scrollPane = new JScrollPane(tableNhanVien);
       scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách Nhân viên"));
       add(scrollPane, BorderLayout.CENTER);


       // --- Sự kiện chọn dòng trên JTable ---
       tableNhanVien.getSelectionModel().addListSelectionListener(e -> {
           int selectedRow = tableNhanVien.getSelectedRow();
           if (selectedRow >= 0) {
               txtMaNV.setText(tableModel.getValueAt(selectedRow, 0) != null ? tableModel.getValueAt(selectedRow, 0).toString() : "");
               txtHoTen.setText(tableModel.getValueAt(selectedRow, 1) != null ? tableModel.getValueAt(selectedRow, 1).toString() : "");
               txtMaPB.setText(tableModel.getValueAt(selectedRow, 2) != null ? tableModel.getValueAt(selectedRow, 2).toString() : "");
               txtLuongCoBan.setText(tableModel.getValueAt(selectedRow, 3) != null ? tableModel.getValueAt(selectedRow, 3).toString() : "");
           }
       });


       // --- Gán sự kiện cho các nút bấm ---
       btnThem.addActionListener(e -> themNhanVien());
       btnSua.addActionListener(e -> suaNhanVien());
       btnXoa.addActionListener(e -> xoaNhanVien());
       btnXoaTrang.addActionListener(e -> xoaTrang());


       // Nạp dữ liệu ban đầu từ CSDL
       taiDuLieuCSDL();
   }


   private void taiDuLieuCSDL() {
       tableModel.setRowCount(0);
       String sql = "SELECT ma_nv, ho_ten, ma_pb, luong_co_ban FROM nhan_vien ORDER BY ma_nv";
       try (Connection conn = KetNoiDB.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
           while (rs.next()) {
               Vector<Object> row = new Vector<>();
               row.add(rs.getString("ma_nv"));
               row.add(rs.getString("ho_ten"));
               row.add(rs.getString("ma_pb"));
               row.add(String.format("%.0f", rs.getDouble("luong_co_ban")));
               tableModel.addRow(row);
           }
       } catch (SQLException e) {
           e.printStackTrace();
           JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu nhân viên: " + e.getMessage());
       }
   }


   private void themNhanVien() {
       String maNV = txtMaNV.getText().trim();
       String hoTen = txtHoTen.getText().trim();
       String maPB = txtMaPB.getText().trim();
       String luongText = txtLuongCoBan.getText().trim();


       if (maNV.isEmpty() || hoTen.isEmpty()) {
           JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã NV và Họ và Tên.");
           return;
       }


       double luongCoBan = 0;
       if (!luongText.isEmpty()) {
           try {
               luongCoBan = Double.parseDouble(luongText);
           } catch (NumberFormatException ex) {
               JOptionPane.showMessageDialog(this, "Lương cơ bản phải là số hợp lệ.");
               return;
           }
       }


       String sql = "INSERT INTO nhan_vien (ma_nv, ho_ten, ma_pb, luong_co_ban) VALUES (?, ?, ?, ?)";
       try (Connection conn = KetNoiDB.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
           pstmt.setString(1, maNV);
           pstmt.setString(2, hoTen);
           if (maPB.isEmpty()) {
               pstmt.setNull(3, Types.VARCHAR);
           } else {
               pstmt.setString(3, maPB);
           }
           pstmt.setDouble(4, luongCoBan);
           pstmt.executeUpdate();


           taiDuLieuCSDL();
           xoaTrang();
           JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công.");
       } catch (SQLException ex) {
           ex.printStackTrace();
           JOptionPane.showMessageDialog(this, "Lỗi khi thêm nhân viên: " + ex.getMessage());
       }
   }


   private void suaNhanVien() {
       String maNV = txtMaNV.getText().trim();
       String hoTen = txtHoTen.getText().trim();
       String maPB = txtMaPB.getText().trim();
       String luongText = txtLuongCoBan.getText().trim();


       if (maNV.isEmpty() || hoTen.isEmpty()) {
           JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã NV và Họ và Tên cần sửa.");
           return;
       }


       double luongCoBan = 0;
       if (!luongText.isEmpty()) {
           try {
               luongCoBan = Double.parseDouble(luongText);
           } catch (NumberFormatException ex) {
               JOptionPane.showMessageDialog(this, "Lương cơ bản phải là số hợp lệ.");
               return;
           }
       }


       String sql = "UPDATE nhan_vien SET ho_ten = ?, ma_pb = ?, luong_co_ban = ? WHERE ma_nv = ?";
       try (Connection conn = KetNoiDB.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
           pstmt.setString(1, hoTen);
           if (maPB.isEmpty()) {
               pstmt.setNull(2, Types.VARCHAR);
           } else {
               pstmt.setString(2, maPB);
           }
           pstmt.setDouble(3, luongCoBan);
           pstmt.setString(4, maNV);
           int updated = pstmt.executeUpdate();


           if (updated > 0) {
               taiDuLieuCSDL();
               JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thành công.");
           } else {
               JOptionPane.showMessageDialog(this, "Không tìm thấy Mã NV để sửa.");
           }
       } catch (SQLException ex) {
           ex.printStackTrace();
           JOptionPane.showMessageDialog(this, "Lỗi khi sửa nhân viên: " + ex.getMessage());
       }
   }


   private void xoaNhanVien() {
       String maNV = txtMaNV.getText().trim();
       if (maNV.isEmpty()) {
           JOptionPane.showMessageDialog(this, "Vui lòng chọn hoặc nhập Mã NV cần xóa.");
           return;
       }


       int confirm = JOptionPane.showConfirmDialog(
               this,
               "Bạn có chắc muốn xóa nhân viên có mã " + maNV + " không?",
               "Xác nhận xóa",
               JOptionPane.YES_NO_OPTION
       );
       if (confirm != JOptionPane.YES_OPTION) {
           return;
       }


       String sql = "DELETE FROM nhan_vien WHERE ma_nv = ?";
       try (Connection conn = KetNoiDB.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
           pstmt.setString(1, maNV);
           int deleted = pstmt.executeUpdate();


           if (deleted > 0) {
               taiDuLieuCSDL();
               xoaTrang();
               JOptionPane.showMessageDialog(this, "Xóa nhân viên thành công.");
           } else {
               JOptionPane.showMessageDialog(this, "Không tìm thấy Mã NV để xóa.");
           }
       } catch (SQLException ex) {
           ex.printStackTrace();
           JOptionPane.showMessageDialog(this, "Lỗi khi xóa nhân viên: " + ex.getMessage());
       }
   }


   private void xoaTrang() {
       txtMaNV.setText("");
       txtHoTen.setText("");
       txtMaPB.setText("");
       txtLuongCoBan.setText("");
       tableNhanVien.clearSelection();
       txtMaNV.requestFocus();
   }
}


