package lk.ijse.metalworkshopmanagementsystem.controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import lk.ijse.metalworkshopmanagementsystem.db.DBConnection;
import lk.ijse.metalworkshopmanagementsystem.model.JobStatus;
import lk.ijse.metalworkshopmanagementsystem.model.TaskStatus;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.TaskTbl;
import lk.ijse.metalworkshopmanagementsystem.model.Tasks;
import lk.ijse.metalworkshopmanagementsystem.model.tbl.TaskTbl;

public class TasksController implements Initializable {

    Connection conn;

    @FXML
    private AnchorPane tasksPane;

    @FXML
    private Label subtitleLbl;

    @FXML
    private TextField searchTaskTxt;

    @FXML
    private Button newTaskBtn;

    @FXML
    private TableView<TaskTbl> tasksTable;

    @FXML
    private TableColumn<TaskTbl, String> colTask;

    @FXML
    private TableColumn<TaskTbl, String> colJobNo;

    @FXML
    private TableColumn<TaskTbl, String> colWorker;

    @FXML
    private TableColumn<TaskTbl, String> colDue;

    @FXML
    private TableColumn<TaskTbl, String> colStatus;

    @FXML
    private Label recordCountLbl;

    @FXML
    private ComboBox<String> jobCombo;

    @FXML
    private ComboBox<String> workerCombo;

    @FXML
    private TextField taskDescriptionTxt;

    @FXML
    private DatePicker dueDatePicker;

    @FXML
    private ComboBox<TaskStatus> statusCombo;

    @FXML
    private Button saveBtn;

    @FXML
    private Button updateBtn;

    @FXML
    private Button deleteBtn;

    @FXML
    private Button clearFormBtn;

    private int selectedTaskId = -1;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colTask.setCellValueFactory(new PropertyValueFactory<>("taskDescription"));
        colJobNo.setCellValueFactory(new PropertyValueFactory<>("jobNo"));
        colWorker.setCellValueFactory(new PropertyValueFactory<>("workerName"));
        colDue.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        ObservableList<TaskStatus> statusList = FXCollections.observableArrayList(TaskStatus.values());
        statusCombo.setItems(statusList);
        statusCombo.setValue(TaskStatus.ASSIGNED);
        dueDatePicker.setValue(LocalDate.now());

        loadJobsCombo();
        loadWorkersCombo();
        loadTasksTable("");
    }

    private void loadJobsCombo() {
        List<String> jobList = new ArrayList<>();

        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT job_id, job_no FROM job_orders "
                    + "WHERE status NOT IN (?, ?) "
                    + "ORDER BY job_id DESC";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, JobStatus.COMPLETED.name());
            pstmt.setString(2, JobStatus.CANCELLED.name());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int jobId = rs.getInt("job_id");
                String jobNo = rs.getString("job_no");
                if (jobNo == null || jobNo.trim().isEmpty()) {
                    jobNo = String.format("JOB-%04d", jobId);
                }
                jobList.add(jobNo);
            }

            rs.close();
            pstmt.close();
            jobCombo.setItems(FXCollections.observableArrayList(jobList));

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading jobs!").show();
        }
    }

    private void loadWorkersCombo() {
        List<String> workerList = new ArrayList<>();

        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT worker_id, full_name FROM workers WHERE is_active = '1' ORDER BY full_name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int workerId = rs.getInt("worker_id");
                String fullName = rs.getString("full_name");
                workerList.add(workerId + " - " + fullName);
            }

            rs.close();
            stmt.close();
            workerCombo.setItems(FXCollections.observableArrayList(workerList));

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading workers!").show();
        }
    }

    private int getJobIdByJobNo(String jobNo) {
        int jobId = -1;
        if (jobNo == null || jobNo.trim().isEmpty()) {
            return -1;
        }

        try {
            conn = DBConnection.getInstance().getConnection();
            String query = "SELECT job_id FROM job_orders WHERE job_no = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, jobNo.trim());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                jobId = rs.getInt("job_id");
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return jobId;
    }

    private int parseWorkerId(String workerItem) {
        if (workerItem == null || !workerItem.contains(" - ")) {
            return -1;
        }
        String[] parts = workerItem.split(" - ");
        try {
            return Integer.parseInt(parts[0].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    //---------------------- SAVE TASK ----------------------

    @FXML
    void clickSave(ActionEvent event) {
        String selectedJobNo = jobCombo.getValue();
        String selectedWorkerItem = workerCombo.getValue();
        String description = taskDescriptionTxt.getText().trim();
        LocalDate dueDate = dueDatePicker.getValue();
        TaskStatus selectedStatus = statusCombo.getValue();

        if (selectedJobNo == null || selectedJobNo.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select a job!").show();
        } else if (selectedWorkerItem == null || selectedWorkerItem.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select a worker!").show();
        } else if (description.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a task description!").show();
        } else if (dueDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a due date!").show();
        } else if (selectedStatus == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a status!").show();
        } else {
            int jobId = getJobIdByJobNo(selectedJobNo);
            int workerId = parseWorkerId(selectedWorkerItem);

            if (jobId <= 0 || workerId <= 0) {
                new Alert(Alert.AlertType.ERROR, "Invalid job or worker selected!").show();
                return;
            }

            Tasks taskModel = new Tasks();
            taskModel.setJobId(jobId);
            taskModel.setWorkerId(workerId);
            taskModel.setTaskDescription(description);
            taskModel.setAssignedDate(LocalDate.now());
            taskModel.setDueDate(dueDate);
            taskModel.setStatus(selectedStatus.name());

            addTask(taskModel);
        }
    }

    private void addTask(Tasks taskModel) {
        try {
            conn = DBConnection.getInstance().getConnection();

            String queryInsert = "INSERT INTO job_tasks("
                    + "job_id, "
                    + "worker_id, "
                    + "task_description, "
                    + "assigned_date, "
                    + "due_date, "
                    + "status) "
                    + "VALUES(?,?,?,?,?,?)";

            PreparedStatement pstmt = conn.prepareStatement(queryInsert);
            pstmt.setInt(1, taskModel.getJobId());
            pstmt.setInt(2, taskModel.getWorkerId());
            pstmt.setString(3, taskModel.getTaskDescription());
            pstmt.setDate(4, Date.valueOf(taskModel.getAssignedDate()));
            pstmt.setDate(5, Date.valueOf(taskModel.getDueDate()));
            pstmt.setString(6, taskModel.getStatus());

            int result = pstmt.executeUpdate();
            pstmt.close();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Task saved successfully!").show();
                loadTasksTable(searchTaskTxt.getText());
                cleanTaskFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    //---------------------- UPDATE TASK ----------------------

    @FXML
    void clickUpdate(ActionEvent event) {
        if (selectedTaskId <= 0) {
            new Alert(Alert.AlertType.WARNING, "Please select a task row first!").show();
            return;
        }

        String selectedJobNo = jobCombo.getValue();
        String selectedWorkerItem = workerCombo.getValue();
        String description = taskDescriptionTxt.getText().trim();
        LocalDate dueDate = dueDatePicker.getValue();
        TaskStatus selectedStatus = statusCombo.getValue();

        if (selectedJobNo == null || selectedJobNo.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select a job!").show();
        } else if (selectedWorkerItem == null || selectedWorkerItem.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select a worker!").show();
        } else if (description.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a task description!").show();
        } else if (dueDate == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a due date!").show();
        } else if (selectedStatus == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a status!").show();
        } else {
            int jobId = getJobIdByJobNo(selectedJobNo);
            int workerId = parseWorkerId(selectedWorkerItem);

            if (jobId <= 0 || workerId <= 0) {
                new Alert(Alert.AlertType.ERROR, "Invalid job or worker selected!").show();
                return;
            }

            Tasks taskModel = new Tasks();
            taskModel.setTaskId(selectedTaskId);
            taskModel.setJobId(jobId);
            taskModel.setWorkerId(workerId);
            taskModel.setTaskDescription(description);
            taskModel.setDueDate(dueDate);
            taskModel.setStatus(selectedStatus.name());

            updateTask(taskModel);
        }
    }

    private void updateTask(Tasks taskModel) {
        try {
            conn = DBConnection.getInstance().getConnection();

            String query = "UPDATE job_tasks SET "
                    + "job_id=?, "
                    + "worker_id=?, "
                    + "task_description=?, "
                    + "due_date=?, "
                    + "status=? "
                    + "WHERE task_id=?";

            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, taskModel.getJobId());
            pstmt.setInt(2, taskModel.getWorkerId());
            pstmt.setString(3, taskModel.getTaskDescription());
            pstmt.setDate(4, Date.valueOf(taskModel.getDueDate()));
            pstmt.setString(5, taskModel.getStatus());
            pstmt.setInt(6, taskModel.getTaskId());

            int result = pstmt.executeUpdate();
            pstmt.close();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Task updated successfully!").show();
                loadTasksTable(searchTaskTxt.getText());
                cleanTaskFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Task not found or not updated!").show();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    //---------------------- DELETE TASK ----------------------

    @FXML
    void clickDelete(ActionEvent event) {
        if (selectedTaskId <= 0) {
            new Alert(Alert.AlertType.WARNING, "Please select a task row first!").show();
            return;
        }

        deleteTask(selectedTaskId);
    }

    private void deleteTask(int taskId) {
        try {
            conn = DBConnection.getInstance().getConnection();

            String query = "DELETE FROM job_tasks WHERE task_id=?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, taskId);

            int result = pstmt.executeUpdate();
            pstmt.close();

            if (result > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Task deleted successfully!").show();
                loadTasksTable(searchTaskTxt.getText());
                cleanTaskFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Task not found!").show();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong!").show();
        }
    }

    //---------------------- LOAD TASKS TABLE ----------------------

    private void loadTasksTable(String keyword) {
        List<TaskTbl> taskTblList = getAllTasks(keyword);
        ObservableList<TaskTbl> obList = FXCollections.observableArrayList(taskTblList);
        tasksTable.setItems(obList);

        int totalCount = getTotalTaskCount();
        recordCountLbl.setText("Showing " + taskTblList.size() + " of " + totalCount + " records");
    }

    private List<TaskTbl> getAllTasks(String keyword) {
        List<TaskTbl> list = new ArrayList<>();
        String search = "";
        if (keyword != null) {
            search = keyword.trim();
        }

        try {
            conn = DBConnection.getInstance().getConnection();

            String query = "SELECT "
                    + "jt.task_id, "
                    + "jt.job_id, "
                    + "jo.job_no, "
                    + "jt.worker_id, "
                    + "w.full_name, "
                    + "jt.task_description, "
                    + "jt.assigned_date, "
                    + "jt.due_date, "
                    + "jt.status "
                    + "FROM job_tasks jt "
                    + "LEFT JOIN job_orders jo ON jt.job_id = jo.job_id "
                    + "LEFT JOIN workers w ON jt.worker_id = w.worker_id "
                    + "WHERE jt.task_description LIKE ? "
                    + "OR jo.job_no LIKE ? "
                    + "OR w.full_name LIKE ? "
                    + "OR jt.status LIKE ? "
                    + "ORDER BY jt.task_id DESC";

            String pattern = "%" + search + "%";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int taskId = rs.getInt("task_id");
                int jobId = rs.getInt("job_id");
                String jobNo = rs.getString("job_no");
                if (jobNo == null || jobNo.trim().isEmpty()) {
                    jobNo = String.format("JOB-%04d", jobId);
                }

                int workerId = rs.getInt("worker_id");
                String workerName = rs.getString("full_name");
                if (workerName == null || workerName.trim().isEmpty()) {
                    workerName = "Unassigned";
                }

                String description = rs.getString("task_description");

                Date assignedSql = rs.getDate("assigned_date");
                LocalDate assignedDate = null;
                if (assignedSql != null) {
                    assignedDate = assignedSql.toLocalDate();
                }

                Date dueSql = rs.getDate("due_date");
                LocalDate dueDate = null;
                if (dueSql != null) {
                    dueDate = dueSql.toLocalDate();
                }

                String status = rs.getString("status");

                TaskTbl row = new TaskTbl(
                        taskId,
                        jobId,
                        jobNo,
                        workerId,
                        workerName,
                        description,
                        assignedDate,
                        dueDate,
                        status
                );
                list.add(row);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Something went wrong while loading tasks!").show();
        }

        return list;
    }

    private int getTotalTaskCount() {
        int count = 0;
        try {
            conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM job_tasks");
            if (rs.next()) {
                count = rs.getInt(1);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    //---------------------- TABLE SELECTION & SEARCH ----------------------

    @FXML
    void selectTaskRow(MouseEvent event) {
        TaskTbl selected = tasksTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selectedTaskId = selected.getTaskId();
            taskDescriptionTxt.setText(selected.getTaskDescription());
            dueDatePicker.setValue(selected.getDueDate());
            statusCombo.setValue(TaskStatus.fromDb(selected.getStatus()));

            jobCombo.setValue(selected.getJobNo());

            String workerPrefix = selected.getWorkerId() + " - ";
            for (int i = 0; i < workerCombo.getItems().size(); i++) {
                String item = workerCombo.getItems().get(i);
                if (item.startsWith(workerPrefix)) {
                    workerCombo.setValue(item);
                    break;
                }
            }
        }
    }

    @FXML
    void searchTasks(KeyEvent event) {
        loadTasksTable(searchTaskTxt.getText());
    }

    @FXML
    void clickNewTask(ActionEvent event) {
        cleanTaskFields();
        jobCombo.requestFocus();
    }

    //---------------------- CLEAR FORM ----------------------

    @FXML
    void clickClearForm(ActionEvent event) {
        cleanTaskFields();
    }

    private void cleanTaskFields() {
        selectedTaskId = -1;
        tasksTable.getSelectionModel().clearSelection();
        jobCombo.getSelectionModel().clearSelection();
        workerCombo.getSelectionModel().clearSelection();
        taskDescriptionTxt.setText("");
        dueDatePicker.setValue(LocalDate.now());
        statusCombo.setValue(TaskStatus.ASSIGNED);
    }
}