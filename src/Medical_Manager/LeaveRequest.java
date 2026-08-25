/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Medical_Manager;

import java.io.IOException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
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
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());

        // simplify the override function of Comparator
        sorter.setComparator(5, (status1, status2) ->
            Integer.compare(statusOrder(status1.toString()), statusOrder(status2.toString()))
        );

        table.setRowSorter(sorter);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(5, SortOrder.ASCENDING)));
    }
}
