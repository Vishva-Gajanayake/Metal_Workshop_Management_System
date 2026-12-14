package lk.ijse.metalworkshopmanagementsystem.model;

public enum BackupType {
    MANUAL("Manual"),
    RESTORE("Restore");

    private final String label;

    private BackupType(String label) {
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