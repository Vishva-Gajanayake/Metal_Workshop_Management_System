package lk.ijse.metalworkshopmanagementsystem.model;

import java.time.LocalDate;

public class WagePayment {

    private int wagePaymentId;
    private int workerId;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private double daysWorked;
    private double grossWage;
    private double advancesDeducted;
    private double netPaid;
    private LocalDate paidDate;

    public WagePayment() {
    }

    public WagePayment(int wagePaymentId, int workerId, LocalDate periodStart,
                       LocalDate periodEnd, double daysWorked, double grossWage,
                       double advancesDeducted, double netPaid, LocalDate paidDate) {
        this.wagePaymentId = wagePaymentId;
        this.workerId = workerId;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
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

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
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
        return "WagePayment{" + "wagePaymentId=" + wagePaymentId + ", workerId=" + workerId + ", periodStart=" + periodStart + ", periodEnd=" + periodEnd + ", daysWorked=" + daysWorked + ", grossWage=" + grossWage + ", advancesDeducted=" + advancesDeducted + ", netPaid=" + netPaid + ", paidDate=" + paidDate + '}';
    }
    
    
}