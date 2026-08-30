/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import model.FilePath;
import util.FileManager;

/**
 *
 * @author user
 */
public class LeaveRequest {
    private String id, applicant, leaveType, requestDate, description, days, status;
    private String[] headers = {"Request ID", "Applicant", "Leave Type", "Request Date", "Description", "Days", "Status"};
    private String requestFile = FilePath.LEAVE_REQUEST.get();
    private JTable leaveRequestTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> leaveRequestTableSorter; 
    
    public LeaveRequest() {
        this.id = "LR000";
        this.applicant = null;
        this.leaveType = null;
        this.requestDate = null;
        this.description = null;
        this.days = null;
        this.status = null;
    }
    
    public LeaveRequest(JTable leaveRequestTable) {
        this.leaveRequestTable = leaveRequestTable;
        
        this.model = (DefaultTableModel) leaveRequestTable.getModel();
        this.leaveRequestTableSorter = new TableRowSorter<>(model);
        leaveRequestTable.setRowSorter(leaveRequestTableSorter);
    }
    
    public JTable getleaveRequestTable() {
        return leaveRequestTable;
    }
    
    public TableRowSorter<DefaultTableModel> getLeaveRequestTableSorter() {
        return leaveRequestTableSorter;
    }
    
    public void updateRequest(String id, String[] requestData, JLabel totalRequest) throws IOException {
        FileManager updateRequestFile = new FileManager();
        updateRequestFile.updateData(true, id, headers, requestData, requestFile, "Request updated successfully!", null);  
    }
    
    private int statusOrder(String status) {        
        switch (status) {
            case "Pending":
                return 0;
            case "Approved":
                return 1;
            case "Rejected":
                return 2;
            default:
                return 3;
        }
    }
    
    public void sortLeaveRequestTable(JTable table) {

        // simplify the override function of Comparator
        leaveRequestTableSorter.setComparator(5, (status1, status2) ->
            Integer.compare(statusOrder(status1.toString()), statusOrder(status2.toString()))
        );

        leaveRequestTableSorter.setSortKeys(List.of(new RowSorter.SortKey(5, SortOrder.ASCENDING)));
    }
    
    public void filterLeaveComboBox(JComboBox cb_leave_type, JComboBox cb_leave_status) throws IOException {

        cb_leave_type.removeAllItems();
        cb_leave_status.removeAllItems();

        cb_leave_type.addItem("All Leave Type"); //default  selection
        cb_leave_type.addItem("Annual");
        cb_leave_type.addItem("Medical");
        cb_leave_type.addItem("Maternity");
        cb_leave_type.addItem("Unpaid");
        
        cb_leave_status.addItem("All Status"); //default  selection
        cb_leave_status.addItem("Approved");
        cb_leave_status.addItem("Rejected");
        cb_leave_status.addItem("Pending");
    }
}
