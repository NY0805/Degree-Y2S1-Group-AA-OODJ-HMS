/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author user
 */
public class FilterFunction {
    private RowFilter<DefaultTableModel, Object> searchFilter;
    private RowFilter<DefaultTableModel, Object> comboFilter1;
    private RowFilter<DefaultTableModel, Object> comboFilter2;
    //private RowFilter<DefaultTableModel, Object> dateFilter;

    //search bar function
    public void setSearchFilter(JTextField searchTextField, TableRowSorter<DefaultTableModel> tableSorter) {
        String text = searchTextField.getText();
        if (text.isEmpty()) {
            searchFilter = null;
        } else {
            searchFilter = RowFilter.regexFilter("(?i)" + Pattern.quote(text));
        }
        updateFilter(tableSorter);
    }

    //dropdown filter (combobox)
    public void setComboFilter(JComboBox comboboxFilter, TableRowSorter<DefaultTableModel> tableSorter, 
            String defaultSelection, int tableColumnToFilter) {
        
        String selected = String.valueOf(comboboxFilter.getSelectedItem());
        
        if (selected.equals(defaultSelection)) {
            comboFilter1 = null;
        } else {
            //check row that exact match columnn index with the selection, ^ is start of text, $ is end of text
            comboFilter1 = RowFilter.regexFilter("^" + Pattern.quote(selected) + "$", tableColumnToFilter);
        }

        updateFilter(tableSorter);
    }
    
    public void setComboFilter2(JComboBox comboboxFilter, TableRowSorter<DefaultTableModel> tableSorter, 
            String defaultSelection, int tableColumnToFilter) {
        
        String selected = String.valueOf(comboboxFilter.getSelectedItem());
        
        if (selected.equals(defaultSelection)) {
            comboFilter2 = null;
        } else {
            comboFilter2 = RowFilter.regexFilter("^" + Pattern.quote(selected) + "$", tableColumnToFilter);
        }

        updateFilter(tableSorter);
    }
    
//    public void setDateFilter(JDateChooser startDate,JDateChooser endDate, TableRowSorter<DefaultTableModel> tableSorter, int tableColumnToFilter) {
//        Date start = startDate.getDate();
//        Date end = endDate.getDate();
//
//        if (start == null || end == null) {
//            dateFilter = null;
//        } else {
//            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
//
//            dateFilter = new RowFilter<DefaultTableModel, Object>() {
//                @Override
//                public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
//
//                    try {
//                        Date tableDate = sdf.parse(entry.getStringValue(tableColumnToFilter));
//
//                        return !tableDate.before(start) && !tableDate.after(end);
//
//                    } catch (ParseException e) {
//                        return false;
//                    }
//                }
//            };
//        }
//
//        updateFilter(tableSorter);
//    }
    
    //can filter within search or search within filter (combine search and filter)
    //no need call this function
    public void updateFilter(TableRowSorter<DefaultTableModel> tableSorter) {

        ArrayList<RowFilter<DefaultTableModel, Object>> filters =
                new ArrayList<>();

        if (searchFilter != null) {
            filters.add(searchFilter);
        }
        if (comboFilter1 != null) {
            filters.add(comboFilter1);
        }
        if (comboFilter2 != null) {
            filters.add(comboFilter2);
        }
//        if (dateFilter != null) {
//            filters.add(dateFilter);
//        }

        if (filters.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else if (filters.size() == 1) {
            tableSorter.setRowFilter(filters.get(0));
        } else {
            tableSorter.setRowFilter(RowFilter.andFilter(filters));
        }
        
    }
}
