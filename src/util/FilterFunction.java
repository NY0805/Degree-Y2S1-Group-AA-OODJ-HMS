/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.util.Arrays;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JMenuItem;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author user
 */
public class FilterFunction {
    private RowFilter<DefaultTableModel, Object> searchFilter;
    private RowFilter<DefaultTableModel, Object> comboFilter;

    //search bar function
    public void setSearchFilter(JTextField searchTextField, TableRowSorter<DefaultTableModel> tableSorter) {
        String text = searchTextField.getText();
        if (text.isEmpty()) {
            searchFilter = null;
        } else {
            searchFilter = RowFilter.regexFilter("(?i)" + Pattern.quote(text));
        }
        
        searchTextField.getDocument().addDocumentListener(new DocumentListener() {

            private void search() {
                setSearchFilter(searchTextField, tableSorter);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                search();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                search();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                search();
            }
        });

        updateFilter(tableSorter);
    }

    //dropdown filter (combobox)
    public void setComboFilter(JComboBox comboboxFilter, 
            TableRowSorter<DefaultTableModel> tableSorter, String defaultSelection, int tableColumnToFilter) {
        
        String selected = String.valueOf(comboboxFilter.getSelectedItem());
        if (selected.equals(defaultSelection)) {
            comboFilter = null;
        } else {
            //check row that exact match columnn index with the selection, ^ is start of text, $ is end of text
            comboFilter = RowFilter.regexFilter("^" + Pattern.quote(selected) + "$", tableColumnToFilter);
        }

        updateFilter(tableSorter);
    }
    
    //can filter within search or search within filter (combine search and filter)
    //no need call this function
    public void updateFilter(TableRowSorter<DefaultTableModel> tableSorter) {

        if (searchFilter != null && comboFilter != null) {
            tableSorter.setRowFilter(RowFilter.andFilter(Arrays.asList(comboFilter, searchFilter)));

        } else if (searchFilter != null) {
            tableSorter.setRowFilter(searchFilter);

        } else if (comboFilter != null) {
            tableSorter.setRowFilter(comboFilter);

        } else {
            tableSorter.setRowFilter(null);
        }
        
    }
    
    
}
