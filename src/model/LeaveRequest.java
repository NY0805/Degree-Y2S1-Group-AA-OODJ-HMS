/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import util.ChartCreator;
import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import util.FileManager;
import util.IdGenerator;
import util.SearchFunction;

/**
 *
 * @author user
 */
public class LeaveRequest {
    private String id, applicant, leaveType, requestDate, description, status;
    private int days;
    private static final String[] headers = {"Request ID", "Applicant", "Leave Type", "Request Date", "Description", "Days", "Status"};
    private JTable leaveRequestTable;    
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> leaveRequestTableSorter; 

    //constructor
    public LeaveRequest(String id, String applicant, String leaveType, String requestDate, String description, int days, String status) {
        this.id = id;
        this.applicant = applicant;
        this.leaveType = leaveType;
        this.requestDate = requestDate;
        this.description = description;
        this.days = days;
        this.status = status;
    }
    
    public LeaveRequest(JTable leaveRequestTable) {
        this.leaveRequestTable = leaveRequestTable;
        
        this.model = (DefaultTableModel) leaveRequestTable.getModel();
        this.leaveRequestTableSorter = new TableRowSorter<>(model);
        leaveRequestTable.setRowSorter(leaveRequestTableSorter);
    }
    
    //getter
    public String[] getRequestHeader() {
        return headers;
    }
    
    public JTable getleaveRequestTable() {
        return leaveRequestTable;
    }
    
    public TableRowSorter<DefaultTableModel> getLeaveRequestTableSorter() {
        return leaveRequestTableSorter;
    }
    
    public String getLeaveId() {
        return id;
    }
    
    public String getApplicant() {
        return applicant;
    }
    
    public String getLeaveType() {
        return leaveType;
    }
    
    public String getRequestDate() {
        return requestDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getDays() {
        return days;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String[] getData() {
        return new String[] {this.getLeaveId(), this.getApplicant(), this.getLeaveType(), 
            this.getRequestDate(), this.getDescription(), String.valueOf(this.getDays()), this.getStatus()};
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
    
    public static void leaveRequestStatusPieChart(JPanel pn_request_status_chart) {
        try {
            ArrayList<String[]> data = FileManager.readFile(FilePath.LEAVE_REQUEST.get());

            int approve = 0;
            int reject = 0;
            int pending = 0;

            for (String[] row : data) {
                if (row[6].equals("Approved")) {
                    approve ++;
                } else if (row[6].equals("Rejected")) {
                    reject ++;
                } else if (row[6].equals("Pending")) {
                    pending ++;
                }
            }

            ChartCreator.createChart(
                    pn_request_status_chart, 
                    new String[]{"Approved", "Rejected", "Pending"},
                    new int[]{approve, reject, pending},
                    new Color[]{new Color(0x47b39c), new Color(0xec6b56), new Color(0xffc154)},
                    "{1} {0}"
            );
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    public static void leaveRequestTypeBarChart(JPanel pn_request_type_chart) {
        try {
            ArrayList<String[]> data = FileManager.readFile(FilePath.LEAVE_REQUEST.get());
            
            int annual = 0;
            int medical = 0;
            int maternity = 0;
            int unpaid = 0;
            
            for(String[] row : data) {
                if (row[2].equals("Annual")) {
                    annual ++;

                } else if (row[2].equals("Medical")) {
                    medical ++;

                } else if (row[2].equals("Maternity")) {
                    maternity ++;

                } else if (row[2].equals("Unpaid")) {
                    unpaid ++;
                }
            }
            
            ChartCreator.createChart(
                    pn_request_type_chart,
                    null,
                    "Request Type",
                    "Number of Requests",
                    new String[]{"Annual", "Medical", "Maternity", "Unpaid"},
                    new int[]{annual, medical, maternity, unpaid},
                    null,
                    new Color[]{new Color(0x4844f2), new Color(0x2cc6be), new Color(0xff9800), new Color(0xd50355)},
                    null
            );
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
 
    public static void submitRequest(String doctorName, String leaveType, String description, int days) throws IOException {
        String requestId = IdGenerator.generateId("leave_request");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String requestDate = LocalDate.now().format(formatter);
        String status = "Pending";

        String[] requestData = {
                requestId,
                doctorName,
                leaveType,
                requestDate,
                description,
                String.valueOf(days),
                status
        };

        FileManager.updateData(
                false,
                null,
                headers,
                requestData,
                FilePath.LEAVE_REQUEST.get(),
                null,
                "Leave request submitted successfully!"
        );
    }
    
    public String selectTableRowToDisplay(JPanel pnRequestDetails, JLabel lbLeaveType, JLabel lbLeaveReqeustDate, 
            JTextArea taLeaveDesc, JLabel lbDays, JRadioButton radioLeaveApprove, JRadioButton radioLeaveReject, 
            JButton btnSaveLeaveApproval, ButtonGroup leaveApproveStatus) {
        
        String selectedRequestId = null;
        try {
            SearchFunction selectedRequest = new SearchFunction(FilePath.LEAVE_REQUEST.get(), leaveRequestTable);
            String[] request = selectedRequest.searchTableDataById();
            
            if (request != null) {
                selectedRequestId = request[0];
                TitledBorder border = (TitledBorder) pnRequestDetails.getBorder();
                border.setTitle(" " + request[1] + " ");
                lbLeaveType.setText(request[2]);
                lbLeaveReqeustDate.setText(request[3]);
                taLeaveDesc.setText(request[4]);
                lbDays.setText(request[5]);
                
                String status = request[6];
                boolean isPending = status.equals("Pending");

                btnSaveLeaveApproval.setVisible(isPending);
                radioLeaveApprove.setEnabled(isPending);
                radioLeaveReject.setEnabled(isPending);

                if (status.equals("Approved")) {
                    radioLeaveApprove.setSelected(true);
                } else if (status.equals("Rejected")) {
                    radioLeaveReject.setSelected(true);
                } else {
                    leaveApproveStatus.clearSelection();
                }
//                if (request[6].equals("Approved")) {
//                    radioLeaveApprove.setSelected(true);
//                    radioLeaveApprove.setEnabled(false);
//                    radioLeaveReject.setEnabled(false);
//                    btnSaveLeaveApproval.setVisible(false);
//                    
//                } else if (request[6].equals("Rejected")) {
//                    btnSaveLeaveApproval.setVisible(false);
//                    radioLeaveReject.setSelected(true);
//                    radioLeaveApprove.setEnabled(false);
//                    radioLeaveReject.setEnabled(false);
//                    
//                } else {
//                    btnSaveLeaveApproval.setVisible(true);
//                    leaveApproveStatus.clearSelection();
//                    radioLeaveApprove.setEnabled(true);
//                    radioLeaveReject.setEnabled(true);
//                }
            }
        } catch (IOException ex) {
            System.getLogger(LeaveRequest.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        
        return selectedRequestId;
    }
}
