package lk.ijse.metalworkshopmanagementsystem.model;

import java.time.LocalDate;

public class Tasks {

    private int taskId;
    private int jobId;
    private int workerId;
    private String taskDescription;
    private LocalDate assignedDate;
    private LocalDate dueDate;
    private String status;

    public Tasks() {
    }

    public Tasks(int taskId, int jobId, int workerId, String taskDescription,
                 LocalDate assignedDate, LocalDate dueDate, String status) {
        this.taskId = taskId;
        this.jobId = jobId;
        this.workerId = workerId;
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

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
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

    @Override
    public String toString() {
        return "Tasks{" + "taskId=" + taskId + ", jobId=" + jobId + ", workerId=" + workerId + ", taskDescription=" + taskDescription + ", assignedDate=" + assignedDate + ", dueDate=" + dueDate + ", status=" + status + '}';
    }
}