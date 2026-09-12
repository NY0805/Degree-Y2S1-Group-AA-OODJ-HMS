/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import model.FilePath;
import util.FileManager;
import util.IdGenerator;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * Records and summarises hospital income/expenses in finance.txt.
 * Layout: Transaction ID | Type (Income/Expense) | Description | Amount (RM) | Date | Recorded By
 */
public class FinanceHandler {

    private static final String[] FINANCE_HEADER = {"Transaction ID", "Type", "Description", "Amount (RM)", "Date", "Recorded By"};
    private static final String FINANCE_FILE = FilePath.FINANCE.get();

    /** Adds one transaction. Returns false (with a dialog) if type/description/amount is invalid. */
    public static boolean addFinanceRecord(String type, String description, String amountText, String recordedBy) throws IOException {

        if (!type.equalsIgnoreCase("Income") && !type.equalsIgnoreCase("Expense")) {
            JOptionPane.showMessageDialog(null, "Type must be Income or Expense.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (description == null || description.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Description cannot be empty.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Amount must be a number.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (amount <= 0) {
            JOptionPane.showMessageDialog(null, "Amount must be greater than 0.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // Non-colliding transaction ID
        String txId;
        do {
            txId = IdGenerator.generateId("finance");
        } while (recordExists(txId));

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        FileManager.updateData(false, txId, FINANCE_HEADER,
                new String[]{txId,
                             type.substring(0, 1).toUpperCase() + type.substring(1).toLowerCase(), // "Income"/"Expense"
                             description.trim(),
                             String.format("%.2f", amount),
                             date,
                             recordedBy},
                FINANCE_FILE, null, "Transaction recorded successfully!");
        return true;
    }

    /** Total of all Income records. */
    public static double getTotalIncome() throws IOException {
        double total = 0;
        for (String[] rec : FileManager.readFile(FINANCE_FILE)) {
                if (rec.length >= 4 && "Income".equalsIgnoreCase(rec[1].trim())) {
                try {
                    total += Double.parseDouble(rec[3].trim());
                } catch (NumberFormatException ignored) { }
            }
        }
        return total;
    }

    /** Total of all Expense records. */
    public static double getTotalExpenses() throws IOException {
        double total = 0;
        for (String[] rec : FileManager.readFile(FINANCE_FILE)) {
            if (rec.length >= 4 && "Expense".equalsIgnoreCase(rec[1].trim())) {  // was "Income"
                try {
                    total += Double.parseDouble(rec[3].trim());
                } catch (NumberFormatException ignored) { } // skip malformed rows
            }
        }
        return total;
    }

    /** All transactions, newest first isn't guaranteed — file order. */
    public static ArrayList<String[]> getAllTransactions() throws IOException {
        return FileManager.readFile(FINANCE_FILE);
    }

    private static boolean recordExists(String txId) throws IOException {
        for (String[] rec : FileManager.readFile(FINANCE_FILE)) {
            if (rec.length > 0 && rec[0].equals(txId)) return true;
        }
        return false;
    }
}