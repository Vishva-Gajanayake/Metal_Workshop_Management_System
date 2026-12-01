package lk.ijse.metalworkshopmanagementsystem.controller;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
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
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import lk.ijse.metalworkshopmanagementsystem.db.DBConnection;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class ReportsController implements Initializable {

    @FXML
    private Button exportInvoiceBtn;

    @FXML
    private Button exportJobStatusBtn;

    @FXML
    private Button exportMaterialUsageBtn;

    @FXML
    private Button exportMonthlySummaryBtn;

    @FXML
    private Button exportQuotationBtn;

    @FXML
    private Button exportStockBtn;

    @FXML
    private Button exportWorkerWageBtn;

    @FXML
    private ComboBox<String> invoiceCombo;

    @FXML
    private ComboBox<?> jobStatusCombo;

    @FXML
    private ComboBox<String> materialUsageCombo;

    @FXML
    private ComboBox<?> monthlySummaryCombo;

    @FXML
    private Button previewInvoiceBtn;

    @FXML
    private Button previewJobStatusBtn;

    @FXML
    private Button previewMaterialUsageBtn;

    @FXML
    private Button previewMonthlySummaryBtn;

    @FXML
    private Button previewQuotationBtn;

    @FXML
    private Button previewStockBtn;

    @FXML
    private Button previewWorkerWageBtn;

    @FXML
    private ComboBox<String> quotationCombo;

    @FXML
    private AnchorPane reportsPane;

    @FXML
    private ComboBox<String> stockLevelCombo;

    @FXML
    private Label subtitleLbl;

    @FXML
    private ComboBox<String> workerWageCombo;

    Connection conn;

    private void printFullCauseChain(Exception e) {
        e.printStackTrace();
        Throwable cause = e.getCause();
        while (cause != null) {
            cause.printStackTrace();
            cause = cause.getCause();
        }
    }

    @FXML
    void clickExportJobStatus(ActionEvent event) {

    }

    @FXML
    void clickExportMonthlySummary(ActionEvent event) {

    }

    //------------------------- Quotation Report -------------------------------
    @FXML
    void clickExportQuotation(ActionEvent event) {
        String quotation = quotationCombo.getValue();
        if (quotation == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a quotation first!").show();
            return;
        }

        int quotationId = parseQuotationId(quotation);
        if (quotationId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Invalid quotation selection!").show();
            return;
        }

        exportQuotationPdf(quotationId);
    }

    private void exportQuotationPdf(int quotationId) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/quotation_report.jrxml");
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found!").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("QUOTATION_ID", quotationId);

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            String userHome = System.getProperty("user.home");
            String filePath = userHome + File.separator + "Downloads" + File.separator
                    + String.format("QU%03d.pdf", quotationId);

            JasperExportManager.exportReportToPdfFile(jp, filePath);

            new Alert(Alert.AlertType.INFORMATION, "Exported to:\n" + filePath).show();

        } catch (Exception e) {
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong exporting PDF!").show();
        }
    }

    private void loadQuotationCombo() {
        ObservableList<String> quotationlist = FXCollections.observableArrayList();

        try {
            conn = DBConnection.getInstance().getConnection();

            String query = "SELECT q.quotation_id, q.quotation_no, q.status, c.full_name FROM quotations q "
                    + "LEFT JOIN estimates e ON q.estimate_id = e.estimate_id "
                    + "LEFT JOIN inquiries i ON e.inquiry_id = i.inquiry_id "
                    + "LEFT JOIN clients c ON i.client_id = c.client_id "
                    + "ORDER BY q.quotation_id DESC";

            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String id = String.format("QU%03d", result.getInt("quotation_id"));
                String name = result.getString("full_name");
                if (name == null || name.trim().isEmpty()) {
                    name = "Unknown Client";
                }
                String status = result.getString("status");
                if (status == null || status.trim().isEmpty()) {
                    status = "UNKNOWN";
                }

                quotationlist.add(id + "  " + name + " [" + status + "]");
            }

            quotationCombo.setItems(quotationlist);

            result.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong! in loading combo").show();
        }
    }

    @FXML
    void clickPreviewQuotation(ActionEvent event) {
        String quotation = quotationCombo.getValue();
        if (quotation == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a quotation first!").show();
            return;
        }

        int quotationId = parseQuotationId(quotation);
        if (quotationId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Invalid quotation selection!").show();
            return;
        }

        previewQuotation(quotationId);
    }

    private void previewQuotation(int quotationId) {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/quotation_report.jrxml");
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found!").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("QUOTATION_ID", quotationId);

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong printing quotation!").show();
        }
    }

    private int parseQuotationId(String selectedItem) {
        if (selectedItem == null || selectedItem.trim().isEmpty()) {
            return -1;
        }
        String codePart = selectedItem.split("\\s+")[0];
        if (codePart.startsWith("QU")) {
            codePart = codePart.substring(2);
        }
        try {
            return Integer.parseInt(codePart);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    @FXML
    void clickExportWorkerWage(ActionEvent event) {

    }

    //--------------------------- Invoice Report -------------------------------
    @FXML
    void clickPreviewInvoice(ActionEvent event) {
        String invoice = invoiceCombo.getValue();
        if (invoice == null) {
            new Alert(Alert.AlertType.WARNING, "Please select an invoice first!").show();
            return;
        }

        int invoiceId = parseInvoiceId(invoice);
        if (invoiceId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Invalid invoice selection!").show();
            return;
        }

        previewInvoice(invoiceId);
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
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong printing invoice!").show();
        }
    }

    @FXML
    void clickExportInvoice(ActionEvent event) {
        String invoice = invoiceCombo.getValue();
        if (invoice == null) {
            new Alert(Alert.AlertType.WARNING, "Please select an invoice first!").show();
            return;
        }

        int invoiceId = parseInvoiceId(invoice);
        if (invoiceId <= 0) {
            new Alert(Alert.AlertType.ERROR, "Invalid invoice selection!").show();
            return;
        }

        exportInvoicePdf(invoiceId);
    }

    private void exportInvoicePdf(int invoiceId) {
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

            String userHome = System.getProperty("user.home");
            String filePath = userHome + File.separator + "Downloads" + File.separator
                    + String.format("INV%03d.pdf", invoiceId);

            JasperExportManager.exportReportToPdfFile(jp, filePath);

            new Alert(Alert.AlertType.INFORMATION, "Exported to:\n" + filePath).show();

        } catch (Exception e) {
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong exporting PDF!").show();
        }
    }

    private int parseInvoiceId(String selectedItem) {
        if (selectedItem == null || selectedItem.trim().isEmpty()) {
            return -1;
        }
        String codePart = selectedItem.split("\\s+")[0];
        if (codePart.startsWith("INV")) {
            codePart = codePart.substring(3);
        }
        try {
            return Integer.parseInt(codePart);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void loadInvoicesCombo() {
        ObservableList<String> invoiceslist = FXCollections.observableArrayList();

        try {
            conn = DBConnection.getInstance().getConnection();

            String query = "SELECT invoice_id, invoice_no, status FROM invoices "
                    + "ORDER BY invoice_id DESC";

            Statement stmt = conn.createStatement();
            ResultSet result = stmt.executeQuery(query);

            while (result.next()) {
                String id = String.format("INV%03d", result.getInt("invoice_id"));
                String no = result.getString("invoice_no");
                if (no == null || no.trim().isEmpty()) {
                    no = "Unknown Number";
                }
                String status = result.getString("status");
                if (status == null || status.trim().isEmpty()) {
                    status = "UNKNOWN";
                }

                invoiceslist.add(id + "  " + no + " [" + status + "]");
            }

            invoiceCombo.setItems(invoiceslist);

            result.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong! in loading combo").show();
        }
    }

    @FXML
    void clickPreviewJobStatus(ActionEvent event) {

    }

    @FXML
    void clickPreviewMonthlySummary(ActionEvent event) {

    }

    //--------------------------- Stock Level Report -----------------------------
    private void loadStockLevelCombo() {
        ObservableList<String> stockFilterList = FXCollections.observableArrayList();
        stockFilterList.add("ALL - All Materials");
        stockFilterList.add("LOW_STOCK - Low Stock Only");
        stockLevelCombo.setItems(stockFilterList);
        stockLevelCombo.getSelectionModel().selectFirst();
    }

    private String resolveStockFilterCode() {
        String selected = stockLevelCombo.getValue();
        if (selected != null && selected.startsWith("LOW_STOCK")) {
            return "LOW_STOCK";
        }
        return "ALL";
    }

    private String resolveStockReportTitle() {
        String selected = stockLevelCombo.getValue();
        if (selected != null && selected.startsWith("LOW_STOCK")) {
            return "Stock Level Report - Low Stock Only";
        }
        return "Stock Level Report - All Materials";
    }

    private String resolveStockFileName() {
        String selected = stockLevelCombo.getValue();
        if (selected != null && selected.startsWith("LOW_STOCK")) {
            return "Low_Stock_Report.pdf";
        }
        return "Stock_Level_Report.pdf";
    }

    @FXML
    void clickPreviewStock(ActionEvent event) {
        String filterCode = resolveStockFilterCode();
        String reportTitle = resolveStockReportTitle();

        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/stock_level_report.jrxml");
            System.out.println("stock_level_report stream = " + inputStream);
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found!").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("STOCK_FILTER", filterCode);
            params.put("REPORT_TITLE", reportTitle);

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            JasperViewer.viewReport(jp, false);

        } catch (Exception e) {
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong previewing stock report!").show();
        }
    }

    @FXML
    void clickExportStock(ActionEvent event) {
        String filterCode = resolveStockFilterCode();
        String reportTitle = resolveStockReportTitle();
        String fileName = resolveStockFileName();

        try {
            Connection conn = DBConnection.getInstance().getConnection();

            InputStream inputStream = getClass().getResourceAsStream("/reports/stock_level_report.jrxml");
            System.out.println("stock_level_report stream = " + inputStream);
            if (inputStream == null) {
                new Alert(Alert.AlertType.ERROR, "Report template not found!").show();
                return;
            }

            JasperReport jr = JasperCompileManager.compileReport(inputStream);

            Map<String, Object> params = new HashMap<>();
            params.put("STOCK_FILTER", filterCode);
            params.put("REPORT_TITLE", reportTitle);

            JasperPrint jp = JasperFillManager.fillReport(jr, params, conn);

            String userHome = System.getProperty("user.home");
            String filePath = userHome + File.separator + "Downloads" + File.separator + fileName;

            JasperExportManager.exportReportToPdfFile(jp, filePath);

            new Alert(Alert.AlertType.INFORMATION, "Exported to:\n" + filePath).show();

        } catch (Exception e) {
            printFullCauseChain(e);
            new Alert(Alert.AlertType.ERROR, "Something went wrong exporting PDF!").show();
        }
    }

    //---------------------- Material Usage & Waste Report ----------------------
    @FXML
    void clickPreviewMaterialUsage(ActionEvent event) {
        
    }

    @FXML
    void clickExportMaterialUsage(ActionEvent event) {
        
    }

    @FXML
    void clickPreviewWorkerWage(ActionEvent event) {

    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadQuotationCombo();
        loadInvoicesCombo();
        loadStockLevelCombo();
    }
}