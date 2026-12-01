package lk.ijse.metalworkshopmanagementsystem.model;

public enum InvoiceStatus {

    ISSUED("Issued"),
    PARTIALLY_PAID("Partially paid"),
    PAID("Paid");

    private final String label;

    InvoiceStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static InvoiceStatus fromDb(String text) {
        try {
            return InvoiceStatus.valueOf(text);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

}