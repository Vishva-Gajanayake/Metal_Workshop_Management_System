package lk.ijse.metalworkshopmanagementsystem.model.tbl;

import java.time.LocalDate;

public class WagePaymentTbl {

    private int wagePaymentId;
    private int workerId;
    private String period;
    private String workerName;
    private double daysWorked;
    private double grossWage;
    private double advancesDeducted;
    private double netPaid;
    private LocalDate paidDate;

    public WagePaymentTbl() {
    }

    public WagePaymentTbl(int wagePaymentId, int workerId, String period,
                          String workerName, double daysWorked, double grossWage,
                          double advancesDeducted, double netPaid, LocalDate paidDate) {
        this.wagePaymentId = wagePaymentId;
        this.workerId = workerId;
        this.period = period;
        this.workerName = workerName;
        this.daysWorked = daysWorked;
        this.grossWage = grossWage;
        this.advancesDeducted = advancesDeducted;
        this.netPaid = netPaid;
        this.paidDate = paidDate;
    }

    public int getWagePaymentId() {
        return wagePaymentId;
    }

    public void setWagePaymentId(int wagePaymentId) {
        this.wagePaymentId = wagePaymentId;
    }

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public double getDaysWorked() {
        return daysWorked;
    }

    public void setDaysWorked(double daysWorked) {
        this.daysWorked = daysWorked;
    }

    public double getGrossWage() {
        return grossWage;
    }

    public void setGrossWage(double grossWage) {
        this.grossWage = grossWage;
    }

    public double getAdvancesDeducted() {
        return advancesDeducted;
    }

    public void setAdvancesDeducted(double advancesDeducted) {
        this.advancesDeducted = advancesDeducted;
    }

    public double getNetPaid() {
        return netPaid;
    }

    public void setNetPaid(double netPaid) {
        this.netPaid = netPaid;
    }

    public LocalDate getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDate paidDate) {
        this.paidDate = paidDate;
    }

    @Override
    public String toString() {
        return "WagePaymentTbl{" + "wagePaymentId=" + wagePaymentId + ", workerId=" + workerId + ", period=" + period + ", workerName=" + workerName + ", daysWorked=" + daysWorked + ", grossWage=" + grossWage + ", advancesDeducted=" + advancesDeducted + ", netPaid=" + netPaid + ", paidDate=" + paidDate + '}';
    }
}