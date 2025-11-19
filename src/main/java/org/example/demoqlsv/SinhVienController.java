package org.example.demoqlsv;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;

public class SinhVienController implements Initializable {

    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;databaseName=QLSV;encrypt=false";
    private static final String USER = "root";
    private static final String PASS = "root";

    @FXML
    private TextField txtMaSV;
    @FXML
    private TextField txtHoTen;
    @FXML
    private TextField txtLop;
    @FXML
    private TextField txtGPA;

    @FXML
    private Button btnHienThi;
    @FXML
    private Button btnThem;
    @FXML
    private Button btnCapNhat;
    @FXML
    private Button btnXoa;
    @FXML
    private Button btnReset;

    @FXML
    private TableView<SinhVien> tblSinhVien;
    @FXML
    private TableColumn<SinhVien, String> colMaSV;
    @FXML
    private TableColumn<SinhVien, String> colHoTen;
    @FXML
    private TableColumn<SinhVien, String> colLop;
    @FXML
    private TableColumn<SinhVien, Double> colGPA;

    private ObservableList<SinhVien> sinhVienList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        colMaSV.setCellValueFactory(new PropertyValueFactory<>("maSV"));
        colHoTen.setCellValueFactory(new PropertyValueFactory<>("hoTen"));
        colLop.setCellValueFactory(new PropertyValueFactory<>("lop"));
        colGPA.setCellValueFactory(new PropertyValueFactory<>("gpa"));

        handleHienThi(null);

        tblSinhVien.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> showStudentDetails(newValue)
        );
    }


    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(DB_URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy SQL Server JDBC Driver", e);
        }
    }


    private void showStudentDetails(SinhVien sv) {
        if (sv != null) {
            txtMaSV.setText(sv.getMaSV());
            txtHoTen.setText(sv.getHoTen());
            txtLop.setText(sv.getLop());
            txtGPA.setText(String.valueOf(sv.getGpa()));
            txtMaSV.setEditable(false);
        } else {
            handleReset(null);
        }
    }

    @FXML
    void handleHienThi(ActionEvent event) {
        sinhVienList.clear();
        String sql = "SELECT * FROM SinhVien";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                sinhVienList.add(new SinhVien(
                        rs.getString("MaSV"),
                        rs.getString("HoTen"),
                        rs.getString("Lop"),
                        rs.getDouble("GPA")
                ));
            }
            tblSinhVien.setItems(sinhVienList);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Lỗi khi tải dữ liệu: " + e.getMessage());
        }
    }

    @FXML
    void handleReset(ActionEvent event) {
        txtMaSV.clear();
        txtHoTen.clear();
        txtLop.clear();
        txtGPA.clear();
        txtMaSV.setEditable(true);
        tblSinhVien.getSelectionModel().clearSelection();
    }

    @FXML
    void handleThem(ActionEvent event) {
        String maSV = txtMaSV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        String lop = txtLop.getText().trim();

        if (maSV.isEmpty() || hoTen.isEmpty() || lop.isEmpty() || txtGPA.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Vui lòng nhập đầy đủ thông tin.");
            return;
        }

        double gpa;
        try {
            gpa = Double.parseDouble(txtGPA.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "GPA phải là một con số.");
            return;
        }

        String sql = "INSERT INTO SinhVien (MaSV, HoTen, Lop, GPA) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maSV);
            pstmt.setString(2, hoTen);
            pstmt.setString(3, lop);
            pstmt.setDouble(4, gpa);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Thêm sinh viên thành công!");
                handleHienThi(null); // Tải lại bảng
                handleReset(null); // Xóa form
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                showAlert(Alert.AlertType.ERROR, "Lỗi Trùng lặp", "Lỗi: Mã SV đã tồn tại.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Lỗi khi thêm sinh viên: " + e.getMessage());
            }
        }
    }

    @FXML
    void handleCapNhat(ActionEvent event) {
        String maSV = txtMaSV.getText().trim();
        if (maSV.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Vui lòng chọn sinh viên để cập nhật.");
            return;
        }

        String hoTen = txtHoTen.getText().trim();
        String lop = txtLop.getText().trim();
        double gpa;
        try {
            gpa = Double.parseDouble(txtGPA.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "GPA phải là một con số.");
            return;
        }

        String sql = "UPDATE SinhVien SET HoTen = ?, Lop = ?, GPA = ? WHERE MaSV = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, hoTen);
            pstmt.setString(2, lop);
            pstmt.setDouble(3, gpa);
            pstmt.setString(4, maSV);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật thành công!");
                handleHienThi(null);
                handleReset(null);
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy sinh viên với Mã SV này.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Lỗi khi cập nhật: " + e.getMessage());
        }
    }

    @FXML
    void handleXoa(ActionEvent event) {
        SinhVien selectedSV = tblSinhVien.getSelectionModel().getSelectedItem();
        if (selectedSV == null) {
            showAlert(Alert.AlertType.WARNING, "Lỗi", "Vui lòng chọn sinh viên để xoá.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION, "Bạn có chắc chắn muốn xoá sinh viên " + selectedSV.getMaSV() + "?", ButtonType.YES, ButtonType.NO);
        confirmAlert.showAndWait();

        if (confirmAlert.getResult() != ButtonType.YES) {
            return;
        }

        String sql = "DELETE FROM SinhVien WHERE MaSV = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, selectedSV.getMaSV());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Xoá thành công!");
                handleHienThi(null);
                handleReset(null);
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Lỗi khi xoá: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
