package lk.ijse.metalworkshopmanagementsystem.controller;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import lk.ijse.metalworkshopmanagementsystem.db.DBConnection;
import lk.ijse.metalworkshopmanagementsystem.model.InvoiceStatus;
import lk.ijse.metalworkshopmanagementsystem.model.Invoice;
import lk.ijse.metalworkshopmanagementsystem.model.InvoiceStatus;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.InvoiceTbl;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class InvoicesController implements Initializable {

    Connection conn;

    @FXML
    private AnchorPane invoicesPane;

    @FXML
    private Label subtitleLbl;

    @FXML
    private TextField searchInvoiceTxt;

    @FXML
    private TableView<InvoiceTbl> invoicesTable;

    @FXML
    private TableColumn<InvoiceTbl, String> colInvoiceNo;

    @FXML
    private TableColumn<InvoiceTbl, String> colJob;

    @FXML
    private TableColumn<InvoiceTbl, LocalDate> colDate;

    @FXML
    private TableColumn<InvoiceTbl, Double> colTotal;

    @FXML
    private TableColumn<InvoiceTbl, String> colStatus;

    @FXML
    private Label invoiceTitleLbl;

    @FXML
    private Label invoiceContextLbl;

    @FXML
    private TextField invoiceNoTxt;

    @FXML
    private DatePicker invoiceDatePicker;

    @FXML
    private ComboBox<String> jobOrderCombo;

    @FXML
    private TextField totalAmountTxt;

    @FXML
    private ComboBox<InvoiceStatus> statusCombo;

    @FXML
    private Label summaryTotalLbl;

    @FXML
    private Label paidSoFarLbl;

    @FXML
    private Label balanceDueLbl;

    @FXML
    private Button generatePdfBtn;

    @FXML
    private Button saveBtn;

    @FXML
    private Button printBtn;

    @FXML
    private Button clearFormBtn;

    private int selectedInvoiceId = -1;

    private final String INVOICE_NO_REGEX = "^[A-Za-z0-9-]+$";
    private final String AMOUNT_REGEX = "^\\d+(?:\\.\\d{1,2})?$";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadStatusCombo();
        loadJobOrderCombo();

        colInvoiceNo.setCellValueFactory(new PropertyValueFactory<>("invoiceNo"));
        colJob.setCellValueFactory(new PropertyValueFactory<>("jobNo"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("invoiceDate"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadInvoiceTable("");
        updateSummaryLabels(0.0, 0.0);
    }

    private void loadStatusCombo() {
        statusCombo.setItems(FXCollections.observableArrayList(InvoiceStatus.values()));
    }

    private void loadJobOrderCombo() {
        List<String> jobItems = new ArrayList<>();
        try {
            conn = DBConnection.getInstance().getConnection();
            String sql = "SELECT job_id FROM job_orders ORDER BY job_id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                int id = rs.getInt("job_id");
                jobItems.add(String.format("JOB%03d", id));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        jobOrderCombo.setItems(FXCollections.observableArrayList(jobItems));
    }

    private int parseNumericId(String rawText) {
        if (rawText == null) {
            return -1;
        }
        String digits = rawText.trim().replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    //---------------------- SEARCH & TABLE SELECTION ----------------------

    @FXML
    void searchInvoices(KeyEvent event) {
        String keyword = searchInvoiceTxt.getText().trim();
        loadInvoiceTable(keyword);
    }

    @FXML
    void selectInvoiceRow(MouseEvent event) {
        InvoiceTbl selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        selectedInvoiceId = selected.getInvoiceId();
        invoiceNoTxt.setText(selected.getInvoiceNo());
        invoiceDatePicker.setValue(selected.getInvoiceDate());
        totalAmountTxt.setText(String.valueOf(selected.getTotalAmount()));

        String formattedJob = String.format("JOB%03d", selected.getJobId());
        jobOrderCombo.setValue(formattedJob);

        if (selected.getStatus() != null && !selected.getStatus().trim().isEmpty()) {
            statusCombo.setValue(InvoiceStatus.valueOf(selected.getStatus().trim()));
        } else {
            statusCombo.setValue(null);
        }

        invoiceTitleLbl.setText("Invoice " + selected.getInvoiceNo());

        String clientText = "-";
        if (selected.getClientName() != null && !selected.getClientName().trim().isEmpty()) {
            clientText = selected.getClientName();
        }
        String jobText = "-";
        if (selected.getJobNo() != null && !selected.getJobNo().trim().isEmpty()) {
            jobText = selected.getJobNo();
        } else if (selected.getJobId() > 0) {
            jobText = formattedJob;
        }
        invoiceContextLbl.setText("Client: " + clientText + " | Job: " + jobText);

        updateSummaryLabels(selected.getTotalAmount(), selected.getPaidSoFar());
    }

    //---------------------- SAVE INVOICE ----------------------

    @FXML
    void clickSave(ActionEvent event) {
        String invoiceNo = invoiceNoTxt.getText().trim();
        LocalDate invoiceDate = invoiceDatePicker.getValue();
        String selectedJob = jobOrderCombo.getValue();
        String rawAmount = totalAmountTxt.getText().trim();
        InvoiceStatus selectedStatus = statusCombo.getValue();

        int jobId = parseNumericId(selectedJob);

        if (!invoiceNo.matches(INVOICE_NO_REGEX)) {
            new Alert(Alert.AlertType.ERROR, "Invalid Invoice No").show();
        } else if (invoiceDate == null) {
            new Alert(Alert.AlertType.ERROR, "Please select Invoice Date").show();
        } else if (jobId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Please select a valid Job Order").show();
        } else if (!rawAmount.matches(AMOUNT_REGEX)) {
            new Alert(Alert.AlertType.ERROR, "Invalid Total Amount").show();
        } else if (selectedStatus == null) {
            new Alert(Alert.AlertType.ERROR, "Please select Status").show();
        } else {
            double totalAmount = Double.parseDouble(rawAmount);
            Invoice invoiceModel = new Invoice(
                    jobId,
                    invoiceNo,
                    invoiceDate,
                    totalAmount,
                    selectedStatus.name()
            );
            addInvoice(invoiceModel);
        }
    }

    private void addInvoice(Invoice invoiceModel) {
        try {
            conn = DBConnection.getInstance().getConnection();

            String queryInsert = "INSERT INTO invoices("
                    + "job_id, "
                    + "invoice_no, "
                    + "invoice_date, "
                    + "total_amount, "
                    + "status) "
                    + "VALUES(?,?,?,?,?)";

            PreparedStatement pstmt = conn.prepareStatement(queryInsert);
            pstmt.setInt(1, invoiceModel.getJobId());
            pstmt.setString(2, invoiceModel.getInvoiceNo());
            pstmt.setDate(3, Date.valueOf(invoiceModel.getInvoiceDate()));
            pstmt.setDouble(4, invoiceModel.getTotalAmount());
            pstmt.setString(5, invoiceModel.getStatus());

            int result = pstmt.executeUpdate();
            pstmt.close();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Invoice saved successfully!").show();
                loadInvoiceTable(searchInvoiceTxt.getText().trim());
                clearForm();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    //---------------------- PDF & PRINT ----------------------

    @FXML
    void clickGeneratePdf(ActionEvent event) {
        if (selectedInvoiceId <= 0) {
            new Alert(Alert.AlertType.WARNING, "Please select an invoice row first!").show();
            return;
        }
        exportInvoicePdf(selectedInvoiceId);
    }

    @FXML
    void clickPrint(ActionEvent event) {
        if (selectedInvoiceId <= 0) {
            new Alert(Alert.AlertType.WARNING, "Please select an invoice row first!").show();
            return;
        }
        previewInvoice(selectedInvoiceId);
    }
    
    private void previewInvoice(int invoiceId) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/invoice.jrxml");
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found!").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("INVOICE_ID", invoiceId);

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Something went wrong printing invoice!").show();
        }
    }

    private void exportInvoicePdf(int invoiceId) {
        try {
            conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/invoice.jrxml");
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found: /reports/invoice.jrxml").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("INVOICE_ID", Integer.valueOf(invoiceId));

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            String userHome = System.getProperty("user.home");
            String filePath = userHome + File.separator + "Downloads" + File.separator
                    + String.format("INV%03d.pdf", invoiceId);

            JasperExportManager.exportReportToPdfFile(jp, filePath);

            new Alert(Alert.AlertType.INFORMATION, "Exported to:\n" + filePath).show();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong exporting PDF!").show();
        }
    }

    //---------------------- CLEAR FORM & SUMMARY ----------------------

    @FXML
    void clickClearForm(ActionEvent event) {
        clearForm();
    }

    private void clearForm() {
        selectedInvoiceId = -1;
        invoiceNoTxt.setText("");
        invoiceDatePicker.setValue(null);
        jobOrderCombo.setValue(null);
        totalAmountTxt.setText("");
        statusCombo.setValue(null);
        invoiceTitleLbl.setText("Invoice INV-0001");
        invoiceContextLbl.setText("Client: - | Job: -");
        invoicesTable.getSelectionModel().clearSelection();
        updateSummaryLabels(0.0, 0.0);
    }

    private void updateSummaryLabels(double totalAmount, double paidSoFar) {
        double balanceDue = totalAmount - paidSoFar;
        summaryTotalLbl.setText(String.format("Rs. %.2f", Double.valueOf(totalAmount)));
        paidSoFarLbl.setText(String.format("Rs. %.2f", Double.valueOf(paidSoFar)));
        balanceDueLbl.setText(String.format("Rs. %.2f", Double.valueOf(balanceDue)));
    }

    //---------------------- LOAD TABLE ----------------------

    private void loadInvoiceTable(String keyword) {
        List<InvoiceTbl> invoiceTblList = new ArrayList<>();

        try {
            conn = DBConnection.getInstance().getConnection();

            String sql = "SELECT "
                    + "invoice_id, "
                    + "job_id, "
                    + "invoice_no, "
                    + "invoice_date, "
                    + "total_amount, "
                    + "status "
                    + "FROM invoices "
                    + "WHERE invoice_no LIKE ? OR CAST(job_id AS CHAR) LIKE ? OR status LIKE ? "
                    + "ORDER BY invoice_id DESC";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("invoice_id");
                int jobId = rs.getInt("job_id");
                String invoiceNo = rs.getString("invoice_no");
                String jobNo = String.format("JOB-%04d", jobId);
                String clientName = "";
                Date sqlDate = rs.getDate("invoice_date");
                LocalDate invoiceDate = null;
                if (sqlDate != null) {
                    invoiceDate = sqlDate.toLocalDate();
                }
                double totalAmount = rs.getDouble("total_amount");
                double paidSoFar = 0.0;
                double balanceDue = totalAmount - paidSoFar;
                String status = rs.getString("status");

                invoiceTblList.add(new InvoiceTbl(
                        id,
                        jobId,
                        invoiceNo,
                        jobNo,
                        clientName,
                        invoiceDate,
                        totalAmount,
                        paidSoFar,
                        balanceDue,
                        status
                ));
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong loading invoices!").show();
        }

        ObservableList<InvoiceTbl> obList = FXCollections.observableArrayList(invoiceTblList);
        invoicesTable.setItems(obList);
    }
}