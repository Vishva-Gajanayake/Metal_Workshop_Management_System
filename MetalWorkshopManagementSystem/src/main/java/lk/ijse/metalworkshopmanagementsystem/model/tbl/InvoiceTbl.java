package lk.ijse.metalworkshopmanagementsystem.model.tbl;

import java.time.LocalDate;

public class InvoiceTbl {

    private int invoiceId;
    private int jobId;
    private String invoiceNo;
    private String jobNo;
    private String clientName;
    private LocalDate invoiceDate;
    private double totalAmount;
    private double paidSoFar;
    private double balanceDue;
    private String status;

    public InvoiceTbl() {
    }

    public InvoiceTbl(int invoiceId, int jobId, String invoiceNo, String jobNo,
                      String clientName, LocalDate invoiceDate, double totalAmount,
                      double paidSoFar, double balanceDue, String status) {
        this.invoiceId = invoiceId;
        this.jobId = jobId;
        this.invoiceNo = invoiceNo;
        this.jobNo = jobNo;
        this.clientName = clientName;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.paidSoFar = paidSoFar;
        this.balanceDue = balanceDue;
        this.status = status;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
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

    public String getJobNo() {
        return jobNo;
    }

    public void setJobNo(String jobNo) {
        this.jobNo = jobNo;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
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

    public double getPaidSoFar() {
        return paidSoFar;
    }

    public void setPaidSoFar(double paidSoFar) {
        this.paidSoFar = paidSoFar;
    }

    public double getBalanceDue() {
        return balanceDue;
    }

    public void setBalanceDue(double balanceDue) {
        this.balanceDue = balanceDue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}