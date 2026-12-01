package lk.ijse.metalworkshopmanagementsystem.model;

import java.time.LocalDate;

public class Invoice {

    private int invoiceId;
    private String formattedId;
    private int jobId;
    private String invoiceNo;
    private LocalDate invoiceDate;
    private double totalAmount;
    private String status;

    public Invoice() {
    }

    public Invoice(int jobId, String invoiceNo, LocalDate invoiceDate, double totalAmount, String status) {
        this.jobId = jobId;
        this.invoiceNo = invoiceNo;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public Invoice(int invoiceId, int jobId, String invoiceNo, LocalDate invoiceDate, double totalAmount, String status) {
        this.invoiceId = invoiceId;
        this.jobId = jobId;
        this.invoiceNo = invoiceNo;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public Invoice(String formattedId, int jobId, String invoiceNo, LocalDate invoiceDate, double totalAmount, String status) {
        this.formattedId = formattedId;
        this.jobId = jobId;
        this.invoiceNo = invoiceNo;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getFormattedId() {
        return formattedId;
    }

    public void setFormattedId(String formattedId) {
        this.formattedId = formattedId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Invoice{" + "invoiceId=" + invoiceId + ", formattedId=" + formattedId + ", jobId=" + jobId + ", invoiceNo=" + invoiceNo + ", invoiceDate=" + invoiceDate + ", totalAmount=" + totalAmount + ", status=" + status + '}';
    }
}