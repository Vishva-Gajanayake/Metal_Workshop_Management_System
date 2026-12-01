package lk.ijse.metalworkshopmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import lk.ijse.metalworkshopmanagementsystem.db.DBConnection;
import lk.ijse.metalworkshopmanagementsystem.model.WagePayment;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.WageAdvancesTbl;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.WagePaymentTbl;

public class WagesController implements Initializable {

    Connection conn;

    @FXML
    private AnchorPane wagesPane;

    @FXML
    private Label subtitleLbl;

    @FXML
    private ComboBox<String> workerCombo;

    @FXML
    private DatePicker periodStartPicker;

    @FXML
    private DatePicker periodEndPicker;

    @FXML
    private Button calculateBtn;

    @FXML
    private Label daysWorkedLbl;

    @FXML
    private Label dailyWageLbl;

    @FXML
    private Label grossWageLbl;

    @FXML
    private Label advancesDeductedLbl;

    @FXML
    private Label netPayLbl;

    @FXML
    private Button payAndSaveBtn;

    @FXML
    private Button printWageSlipBtn;

    @FXML
    private TableView<WageAdvancesTbl> advancesTable;

    @FXML
    private TableColumn<WageAdvancesTbl, LocalDate> colAdvDate;

    @FXML
    private TableColumn<WageAdvancesTbl, Double> colAdvAmount;

    @FXML
    private TableColumn<WageAdvancesTbl, String> colAdvReason;

    @FXML
    private TableView<WagePaymentTbl> wageLedgerTable;

    @FXML
    private TableColumn<WagePaymentTbl, String> colPeriod;

    @FXML
    private TableColumn<WagePaymentTbl, String> colWorker;

    @FXML
    private TableColumn<WagePaymentTbl, Double> colDays;

    @FXML
    private TableColumn<WagePaymentTbl, Double> colGross;

    @FXML
    private TableColumn<WagePaymentTbl, Double> colAdvances;

    @FXML
    private TableColumn<WagePaymentTbl, Double> colNetPaid;

    private int calculatedWorkerId = -1;
    private LocalDate calculatedStartDate = null;
    private LocalDate calculatedEndDate = null;
    private double calculatedDaysWorked = 0.0;
    private double calculatedDailyWage = 0.0;
    private double calculatedGrossWage = 0.0;
    private double calculatedAdvancesTotal = 0.0;
    private double calculatedNetPay = 0.0;

    private DateTimeFormatter periodFormatter = DateTimeFormatter.ofPattern("dd-MM");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colAdvDate.setCellValueFactory(new PropertyValueFactory<>("advanceDate"));
        colAdvAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAdvReason.setCellValueFactory(new PropertyValueFactory<>("reason"));

        colPeriod.setCellValueFactory(new PropertyValueFactory<>("period"));
        colWorker.setCellValueFactory(new PropertyValueFactory<>("workerName"));
        colDays.setCellValueFactory(new PropertyValueFactory<>("daysWorked"));
        colGross.setCellValueFactory(new PropertyValueFactory<>("grossWage"));
        colAdvances.setCellValueFactory(new PropertyValueFactory<>("advancesDeducted"));
        colNetPaid.setCellValueFactory(new PropertyValueFactory<>("netPaid"));

        LocalDate today = LocalDate.now();
        periodStartPicker.setValue(today.withDayOfMonth(1));
        periodEndPicker.setValue(today);

        resetCalculationState();
        loadWorkersCombo();
        loadWageLedgerTable();
    }

    private void loadWorkersCombo() {
        List<String> workerList = new ArrayList<>();

        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT worker_id, full_name FROM workers WHERE is_active = '1' ORDER BY full_name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int workerId = rs.getInt("worker_id");
                String fullName = rs.getString("full_name");
                workerList.add(workerId + " - " + fullName);
            }

            rs.close();
            stmt.close();
            workerCombo.setItems(FXCollections.observableArrayList(workerList));

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading workers!").show();
        }
    }

    private int parseWorkerId(String workerItem) {
        if (workerItem == null || !workerItem.contains(" - ")) {
            return -1;
        }
        String[] parts = workerItem.split(" - ");
        try {
            return Integer.parseInt(parts[0].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    //---------------------- CALCULATE WAGES ----------------------

    @FXML
    void clickCalculate(ActionEvent event) {
        String selectedWorker = workerCombo.getValue();
        LocalDate startDate = periodStartPicker.getValue();
        LocalDate endDate = periodEndPicker.getValue();

        int workerId = parseWorkerId(selectedWorker);
        if (workerId <= 0) {
            new Alert(Alert.AlertType.WARNING, "Please select a worker!").show();
            return;
        }
        if (startDate == null || endDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please select both Period Start and Period End dates!").show();
            return;
        }
        if (endDate.isBefore(startDate)) {
            new Alert(Alert.AlertType.WARNING, "Period End cannot be before Period Start!").show();
            return;
        }

        double dailyWage = getWorkerDailyWage(workerId);
        double daysWorked = getDaysWorked(workerId, startDate, endDate);
        List<WageAdvancesTbl> unpaidAdvances = getUnpaidAdvances(workerId, selectedWorker);

        double advanceSum = 0.0;
        for (int i = 0; i < unpaidAdvances.size(); i++) {
            WageAdvancesTbl adv = unpaidAdvances.get(i);
            if (adv.getAmount() != null) {
                advanceSum = advanceSum + adv.getAmount();
            }
        }

        double grossWage = daysWorked * dailyWage;
        double deductibleAdvances = advanceSum;
        if (deductibleAdvances > grossWage) {
            deductibleAdvances = grossWage;
        }
        double netPay = grossWage - deductibleAdvances;

        calculatedWorkerId = workerId;
        calculatedStartDate = startDate;
        calculatedEndDate = endDate;
        calculatedDaysWorked = daysWorked;
        calculatedDailyWage = dailyWage;
        calculatedGrossWage = grossWage;
        calculatedAdvancesTotal = deductibleAdvances;
        calculatedNetPay = netPay;

        advancesTable.setItems(FXCollections.observableArrayList(unpaidAdvances));
        updateCalculationLabels(daysWorked, dailyWage, grossWage, deductibleAdvances, netPay);
    }

    private double getWorkerDailyWage(int workerId) {
        double dailyWage = 0.0;
        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT daily_wage FROM workers WHERE worker_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, workerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                dailyWage = rs.getDouble("daily_wage");
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while fetching worker daily wage!").show();
        }
        return dailyWage;
    }

    private double getDaysWorked(int workerId, LocalDate startDate, LocalDate endDate) {
        double days = 0.0;
        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT COUNT(*) FROM attendance "
                    + "WHERE worker_id = ? "
                    + "AND attendance_date BETWEEN ? AND ? "
                    + "AND status IN ('PRESENT', 'HALF_DAY', 'LATE')";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, workerId);
            pstmt.setDate(2, Date.valueOf(startDate));
            pstmt.setDate(3, Date.valueOf(endDate));
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                days = rs.getDouble(1);
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while counting worked days!").show();
        }
        return days;
    }

    private List<WageAdvancesTbl> getUnpaidAdvances(int workerId, String workerLabel) {
        List<WageAdvancesTbl> list = new ArrayList<>();
        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT advance_id, advance_date, amount, reason "
                    + "FROM worker_advances "
                    + "WHERE worker_id = ? AND wage_payment_id IS NULL "
                    + "ORDER BY advance_date ASC, advance_id ASC";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, workerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("advance_id");
                String advCode = String.format("ADV-%04d", id);
                Date sqlDate = rs.getDate("advance_date");
                LocalDate advDate = null;
                if (sqlDate != null) {
                    advDate = sqlDate.toLocalDate();
                }
                Double amount = rs.getDouble("amount");
                String reason = rs.getString("reason");

                WageAdvancesTbl row = new WageAdvancesTbl(advCode, workerLabel, advDate, amount);
                row.setReason(reason);
                list.add(row);
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading outstanding advances!").show();
        }
        return list;
    }

    private void updateCalculationLabels(double days, double daily, double gross, double advances, double net) {
        if (days == (long) days) {
            daysWorkedLbl.setText(String.valueOf((long) days));
        } else {
            daysWorkedLbl.setText(String.format("%.1f", days));
        }
        dailyWageLbl.setText(String.format("Rs. %.2f", daily));
        grossWageLbl.setText(String.format("Rs. %.2f", gross));
        advancesDeductedLbl.setText(String.format("- Rs. %.2f", advances));
        netPayLbl.setText(String.format("Rs. %.2f", net));
    }

    //---------------------- PAY AND SAVE ----------------------

    @FXML
    void clickPayAndSave(ActionEvent event) {
        if (calculatedWorkerId <= 0 || calculatedStartDate == null || calculatedEndDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please click CALCULATE first!").show();
            return;
        }
        if (calculatedGrossWage <= 0) {
            new Alert(Alert.AlertType.WARNING, "Gross wage is Rs. 0.00. Nothing to pay!").show();
            return;
        }

        WagePayment payment = new WagePayment();
        payment.setWorkerId(calculatedWorkerId);
        payment.setPeriodStart(calculatedStartDate);
        payment.setPeriodEnd(calculatedEndDate);
        payment.setDaysWorked(calculatedDaysWorked);
        payment.setGrossWage(calculatedGrossWage);
        payment.setAdvancesDeducted(calculatedAdvancesTotal);
        payment.setNetPaid(calculatedNetPay);
        payment.setPaidDate(LocalDate.now());

        saveWagePayment(payment);
    }

    private void saveWagePayment(WagePayment payment) {
        try {
            conn = DBConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            String insertSql = "INSERT INTO wage_payments("
                    + "worker_id, "
                    + "period_start, "
                    + "period_end, "
                    + "days_worked, "
                    + "gross_wage, "
                    + "advances_deducted, "
                    + "net_paid, "
                    + "paid_date) "
                    + "VALUES(?,?,?,?,?,?,?,?)";

            PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, payment.getWorkerId());
            pstmt.setDate(2, Date.valueOf(payment.getPeriodStart()));
            pstmt.setDate(3, Date.valueOf(payment.getPeriodEnd()));
            pstmt.setDouble(4, payment.getDaysWorked());
            pstmt.setDouble(5, payment.getGrossWage());
            pstmt.setDouble(6, payment.getAdvancesDeducted());
            pstmt.setDouble(7, payment.getNetPaid());
            pstmt.setDate(8, Date.valueOf(payment.getPaidDate()));

            int affected = pstmt.executeUpdate();
            int generatedPaymentId = -1;

            if (affected > 0) {
                ResultSet keys = pstmt.getGeneratedKeys();
                if (keys.next()) {
                    generatedPaymentId = keys.getInt(1);
                }
                keys.close();
            }
            pstmt.close();

            if (generatedPaymentId > 0 && payment.getAdvancesDeducted() > 0) {
                String linkAdvSql = "UPDATE worker_advances SET wage_payment_id = ? "
                        + "WHERE worker_id = ? AND wage_payment_id IS NULL";
                PreparedStatement advStmt = conn.prepareStatement(linkAdvSql);
                advStmt.setInt(1, generatedPaymentId);
                advStmt.setInt(2, payment.getWorkerId());
                advStmt.executeUpdate();
                advStmt.close();
            }

            conn.commit();
            conn.setAutoCommit(true);

            new Alert(Alert.AlertType.INFORMATION, "Wage payment saved successfully!").show();
            loadWageLedgerTable();
            resetCalculationState();
            advancesTable.getItems().clear();

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                if (conn != null) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            new Alert(Alert.AlertType.ERROR, "Something went wrong while saving wage payment!").show();
        }
    }

    @FXML
    void clickPrintWageSlip(ActionEvent event) {
        new Alert(Alert.AlertType.INFORMATION, "Wage slip printing can be connected to JasperReports here.").show();
    }

    //---------------------- WAGE LEDGER TABLE ----------------------

    private void loadWageLedgerTable() {
        List<WagePaymentTbl> list = new ArrayList<>();

        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT "
                    + "wp.wage_payment_id, "
                    + "wp.worker_id, "
                    + "w.full_name, "
                    + "wp.period_start, "
                    + "wp.period_end, "
                    + "wp.days_worked, "
                    + "wp.gross_wage, "
                    + "wp.advances_deducted, "
                    + "wp.net_paid, "
                    + "wp.paid_date "
                    + "FROM wage_payments wp "
                    + "LEFT JOIN workers w ON wp.worker_id = w.worker_id "
                    + "ORDER BY wp.wage_payment_id DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int paymentId = rs.getInt("wage_payment_id");
                int workerId = rs.getInt("worker_id");
                String workerName = rs.getString("full_name");
                if (workerName == null || workerName.trim().isEmpty()) {
                    workerName = "Worker #" + workerId;
                }

                Date startSql = rs.getDate("period_start");
                Date endSql = rs.getDate("period_end");
                String periodText = "";
                if (startSql != null && endSql != null) {
                    periodText = startSql.toLocalDate().format(periodFormatter)
                            + " to "
                            + endSql.toLocalDate().format(periodFormatter);
                }

                double daysWorked = rs.getDouble("days_worked");
                double grossWage = rs.getDouble("gross_wage");
                double advancesDeducted = rs.getDouble("advances_deducted");
                double netPaid = rs.getDouble("net_paid");

                Date paidSql = rs.getDate("paid_date");
                LocalDate paidDate = null;
                if (paidSql != null) {
                    paidDate = paidSql.toLocalDate();
                }

                WagePaymentTbl row = new WagePaymentTbl(
                        paymentId,
                        workerId,
                        periodText,
                        workerName,
                        daysWorked,
                        grossWage,
                        advancesDeducted,
                        netPaid,
                        paidDate
                );
                list.add(row);
            }

            rs.close();
            stmt.close();
            wageLedgerTable.setItems(FXCollections.observableArrayList(list));

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading wage ledger!").show();
        }
    }

    @FXML
    void selectWageRow(MouseEvent event) {
        WagePaymentTbl selected = wageLedgerTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            updateCalculationLabels(
                    selected.getDaysWorked(),
                    0.0,
                    selected.getGrossWage(),
                    selected.getAdvancesDeducted(),
                    selected.getNetPaid()
            );
        }
    }

    private void resetCalculationState() {
        calculatedWorkerId = -1;
        calculatedStartDate = null;
        calculatedEndDate = null;
        calculatedDaysWorked = 0.0;
        calculatedDailyWage = 0.0;
        calculatedGrossWage = 0.0;
        calculatedAdvancesTotal = 0.0;
        calculatedNetPay = 0.0;
        updateCalculationLabels(0.0, 0.0, 0.0, 0.0, 0.0);
    }
}