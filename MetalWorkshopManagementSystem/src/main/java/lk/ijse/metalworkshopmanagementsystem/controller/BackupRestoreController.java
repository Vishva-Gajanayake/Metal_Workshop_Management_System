package lk.ijse.metalworkshopmanagementsystem.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import lk.ijse.metalworkshopmanagementsystem.db.DBConnection;
import lk.ijse.metalworkshopmanagementsystem.model.BackupLog;
import lk.ijse.metalworkshopmanagementsystem.model.BackupStatus;
import lk.ijse.metalworkshopmanagementsystem.model.BackupType;
import lk.ijse.metalworkshopmanagementsystem.model.User;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.BackupHistoryTbl;

public class BackupRestoreController implements Initializable {

    private int CURRENT_USER_ID = 1;
    
    
    private static final DateTimeFormatter FILE_STAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmm");
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @FXML
    private AnchorPane backupRestorePane;

    @FXML
    private Label subtitleLbl;

    @FXML
    private TextField backupFolderField;

    @FXML
    private Button backupNowBtn;

    @FXML
    private TextField restoreFileField;

    @FXML
    private Button restoreBtn;

    @FXML
    private TableView <BackupHistoryTbl> backupHistoryTable;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colId;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colDate;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colType;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colFile;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colCreatedBy;

    @FXML
    private TableColumn <BackupHistoryTbl, String> colResult;
    
    String path = null;
    String restorePath = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        CURRENT_USER_ID = toInt(LoginController.loggedUser);
        setupTableColumns();
        loadBackupHistory();
    }

    
    private int toInt(User loggedUser){
        
        int id = -1;
        
        
        if (loggedUser.getUserId() == null) {
            return -1;
        }
        String digits = loggedUser.getUserId().trim().replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colFile.setCellValueFactory(new PropertyValueFactory<>("fileName"));
        colCreatedBy.setCellValueFactory(new PropertyValueFactory<>("createdBy"));
        colResult.setCellValueFactory(new PropertyValueFactory<>("result"));
    }
    
    //======================= Restore Logics ============================
    
    @FXML
    void selectRestoreFile(MouseEvent event) {
        
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select SQL Backup File");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("SQL Files (*.sql)", "*.sql")
        );

        File selectedFile = fileChooser.showOpenDialog(
                restoreFileField.getScene().getWindow()
        );

        if (selectedFile != null) {
            restoreFileField.setText(selectedFile.getAbsolutePath());
            restorePath = selectedFile.getAbsolutePath();

        }
    }
    
    @FXML
    void clickRestoreBackup(ActionEvent event) {

        if (restorePath == null || restorePath.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Selecet a backup file").show();
            return;
        }
        restoreDatabase(restorePath);
        
    }
    
    public static boolean restoreDatabase(String backupPath) {

        String username = "root";
        String password = "vishva";
        String database = "metal_workshop_db";

        File backupFile = new File(backupPath);

        if (!backupFile.exists() || !backupFile.isFile()) {
            System.out.println("Backup file does not exist!");
            return false;
        }

        ProcessBuilder processBuilder = new ProcessBuilder(
                "mysql",
                "-u" + username,
                "-p" + password
        );

        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            try (var outputStream = process.getOutputStream(); var inputStream = new java.io.FileInputStream(backupFile)) {

                inputStream.transferTo(outputStream);
            }

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                new Alert(Alert.AlertType.INFORMATION,
                        "Datbase restored successfully").show();
                return true;
            } else {
                new Alert(Alert.AlertType.WARNING,
                        "Restored fail " + output).show();
                return false;
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return false;
        }
    }

    //======================= Backup Logics ============================
    @FXML
    void clickBackupNow(ActionEvent event) {
        
        if(path == null || path.isEmpty())
        {
            new Alert(Alert.AlertType.WARNING,
                    "Select a folder").show();
            return;
        }

        LocalDate date = LocalDate.now();

        String fileName = "metal_workshop_backup_" + date + ".sql";
//        String backupPath = "C:\\Users\\USER\\Documents\\LSGBackups\\lsg_backup.sql";
        String backupPath = path + File.separator + fileName;
        backup(backupPath, fileName);
    }
    
    private boolean backup(String path, String file) {
        String username = "root";
        String password = "vishva";
        String database = "metal_workshop_db";

        String mysqldump = "mysqldump";

        ProcessBuilder processBuilder = new ProcessBuilder(
                mysqldump,
                "-u" + username,
                "-p" + password,
                "--databases",
                database,
                "--set-gtid-purged=OFF",
                "--result-file=" + path
        );

        processBuilder.redirectErrorStream(true);

        try {
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                
                BackupLog log = new BackupLog();
                log.setCreatedBy(CURRENT_USER_ID);
                log.setBackupType(BackupType.MANUAL);
                log.setFilePath(path);
                log.setBackupStatus(BackupStatus.SUCCESS);
                log.setCreatedAt(LocalDateTime.now());

                insertBackupLog(log);
                loadBackupHistory();
                
                System.out.println("Database backup successful!");
                new Alert(Alert.AlertType.INFORMATION, "Database backup successful!!").show();

                return true;
            } else {
                System.out.println("Backup failed: " + output);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return false;
        }

    }
    
    //=================  load file locations ====================
    @FXML
    void selectBackup(MouseEvent event) {
        DirectoryChooser directoryChooser = new DirectoryChooser();

        directoryChooser.setTitle("Choose Backup Location");

        File selectedDirectory = directoryChooser.showDialog(
                backupFolderField.getScene().getWindow()
        );

        if (selectedDirectory != null) {
            backupFolderField.setText(selectedDirectory.getAbsolutePath());
            
            //we are converting selected path to String
            path = selectedDirectory.getAbsolutePath();
        }
    }

    //==================== Insert Backup Log to database =======================
    private void insertBackupLog(BackupLog log) {
        String sql = "INSERT INTO backup_log (created_by, backup_type, file_path, status, created_at) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setInt(1, log.getCreatedBy());
                pst.setString(2, log.getBackupType().name());
                pst.setString(3, log.getFilePath());
                pst.setString(4, log.getBackupStatus().name());
                pst.setTimestamp(5, Timestamp.valueOf(log.getCreatedAt()));
                pst.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //======================= load backup log table ===========================
    private void loadBackupHistory() {
        ObservableList <BackupHistoryTbl> rows = FXCollections.observableArrayList();
        String sql = "SELECT backup_id, created_by, backup_type, file_path, "
                + "status, created_at FROM backup_log ORDER BY backup_id DESC";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    BackupLog log = new BackupLog();
                    log.setBackupId(rs.getInt("backup_id"));
                    log.setCreatedBy(rs.getInt("created_by"));
                    log.setBackupType(parseBackupType(rs.getString("backup_type")));
                    log.setFilePath(rs.getString("file_path"));
                    log.setBackupStatus(parseBackupStatus(rs.getString("status")));

                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        log.setCreatedAt(ts.toLocalDateTime());
                    }

                    rows.add(toHistoryRow(log));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        backupHistoryTable.setItems(rows);
    }

    private BackupType parseBackupType(String rawType) {
        if (rawType == null || rawType.trim().isEmpty()) {
            return BackupType.MANUAL;
        }
        try {
            return BackupType.valueOf(rawType.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return BackupType.MANUAL;
        }
    }

    private BackupStatus parseBackupStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.trim().isEmpty()) {
            return BackupStatus.FAILED;
        }
        try {
            return BackupStatus.valueOf(rawStatus.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return BackupStatus.FAILED;
        }
    }

    private BackupHistoryTbl toHistoryRow(BackupLog log) {
        String idStr = String.valueOf(log.getBackupId());
        String dateStr = formatCreatedAt(log.getCreatedAt());
        String typeStr;
        if (log.getBackupType() != null) {
            typeStr = log.getBackupType().name();
        } else {
            typeStr = "";
        }
        String fileNameStr = extractFileName(log.getFilePath());
        String createdByStr = resolveUserLabel(log.getCreatedBy());
        String statusStr;
        if (log.getBackupStatus() != null) {
            statusStr = log.getBackupStatus().name();
        } else {
            statusStr = "";
        }

        return new BackupHistoryTbl(idStr, dateStr, typeStr, fileNameStr, createdByStr, statusStr);
    }

    private String resolveUserLabel(int userId) {
        if (userId == 1) {
            return "owner";
        }
        return String.valueOf(userId);
    }

    private String extractFileName(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        File file = new File(filePath);
        return file.getName();
    }

    private String formatCreatedAt(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DISPLAY_DATE_FORMAT);
    }

}