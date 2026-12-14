package lk.ijse.metalworkshopmanagementsystem.model.tbl;

public class BackupHistoryTbl {

    private final String id;
    private final String date;
    private final String type;
    private final String fileName;
    private final String createdBy;
    private final String result;

    public BackupHistoryTbl(String id, String date, String type, String fileName, String createdBy, String result) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.result = result;
    }

    public String getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getFileName() {
        return fileName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getResult() {
        return result;
    }
}
