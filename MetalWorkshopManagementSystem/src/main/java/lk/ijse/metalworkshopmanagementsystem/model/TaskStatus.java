package lk.ijse.metalworkshopmanagementsystem.model;

public enum TaskStatus {

    ASSIGNED("Assigned"),
    IN_PROGRESS("In progress"),
    DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static TaskStatus fromDb(String text) {
        try {
            return TaskStatus.valueOf(text);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

}