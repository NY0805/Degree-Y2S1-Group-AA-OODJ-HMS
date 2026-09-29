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
    private static RowFilter<DefaultTableModel, Object> searchFilter;
    private static RowFilter<DefaultTableModel, Object> comboFilter1;
    private static RowFilter<DefaultTableModel, Object> comboFilter2;
    private static RowFilter<DefaultTableModel, Object> comboFilterShift;

    //search bar function
    public static void setSearchFilter(JTextField searchTextField, TableRowSorter<DefaultTableModel> tableSorter) {
        String text = searchTextField.getText();
        if (text.isEmpty()) {
            searchFilter = null;
        } else {
            searchFilter = RowFilter.regexFilter("(?i)" + Pattern.quote(text));
        }
        updateFilter(tableSorter);
    }

    //dropdown filter (combobox)
    public static void setComboFilter(JComboBox comboboxFilter, TableRowSorter<DefaultTableModel> tableSorter, 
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
    
    public static void setComboFilter2(JComboBox comboboxFilter, TableRowSorter<DefaultTableModel> tableSorter, 
            String defaultSelection, int tableColumnToFilter) {
        
        String selected = String.valueOf(comboboxFilter.getSelectedItem());
        
        if (selected.equals(defaultSelection)) {
            comboFilter2 = null;
        } else {
            comboFilter2 = RowFilter.regexFilter("^" + Pattern.quote(selected) + "$", tableColumnToFilter);
        }

        updateFilter(tableSorter);
    }
    
    //dropdown shift type filter
    public static void setShiftTypeFilter(JComboBox comboboxFilter, TableRowSorter<DefaultTableModel> tableSorter) {

        String selected = String.valueOf(comboboxFilter.getSelectedItem());

        String filterValue = switch (selected) {
            case "Morning" -> "06:00 - 14:00";
            case "Afternoon" -> "14:00 - 22:00";
            case "Night" -> "22:00 - 06:00";
            case "Leave" -> "LEAVE";
            default -> null;
        };

        if (filterValue == null) {
            comboFilterShift = null;
        } else {
            comboFilterShift = RowFilter.regexFilter(Pattern.quote(filterValue));
        }

        updateFilter(tableSorter);
    }
        
    //can filter within search or search within filter (combine search and filter)
    //no need call this function
    public static void updateFilter(TableRowSorter<DefaultTableModel> tableSorter) {
        //create a list to store multiple row filter
        ArrayList<RowFilter<DefaultTableModel, Object>> filters = new ArrayList<>();

        if (searchFilter != null) {
            filters.add(searchFilter);
        }
        if (comboFilter1 != null) {
            filters.add(comboFilter1);
        }
        if (comboFilter2 != null) {
            filters.add(comboFilter2);
        }
        if (comboFilterShift != null) {
            filters.add(comboFilterShift);
        }
        
        if (filters.isEmpty()) {
            tableSorter.setRowFilter(null);
        } else if (filters.size() == 1) {
            tableSorter.setRowFilter(filters.get(0));
        } else {
            tableSorter.setRowFilter(RowFilter.andFilter(filters));
        }
        
    }
}
