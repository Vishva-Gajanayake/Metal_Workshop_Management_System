package lk.ijse.metalworkshopmanagementsystem.model.tbl;

import java.time.LocalDate;

public class TaskTbl {

    private int taskId;
    private int jobId;
    private String jobNo;
    private int workerId;
    private String workerName;
    private String taskDescription;
    private LocalDate assignedDate;
    private LocalDate dueDate;
    private String status;

    public TaskTbl() {
    }

    public TaskTbl(int taskId, int jobId, String jobNo, int workerId, String workerName,
                   String taskDescription, LocalDate assignedDate, LocalDate dueDate, String status) {
        this.taskId = taskId;
        this.jobId = jobId;
        this.jobNo = jobNo;
        this.workerId = workerId;
        this.workerName = workerName;
        this.taskDescription = taskDescription;
        this.assignedDate = assignedDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getJobNo() {
        return jobNo;
    }

    public void setJobNo(String jobNo) {
        this.jobNo = jobNo;
    }

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public void setWorkerName(String workerName) {
        this.workerName = workerName;
    }

    public String getTaskDescription() {
        return taskDescription;
    }

    public void setTaskDescription(String taskDescription) {
        this.taskDescription = taskDescription;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDate assignedDate) {
        this.assignedDate = assignedDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}