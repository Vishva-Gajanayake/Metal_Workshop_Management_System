package lk.ijse.metalworkshopmanagementsystem.model;

public enum BackupStatus {
    SUCCESS("Success"),
    FAILED("Failed");

    private final String label;

    private BackupStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}