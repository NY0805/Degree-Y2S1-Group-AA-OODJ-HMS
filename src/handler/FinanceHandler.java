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
 * Layout: Transaction ID | Type | Category | Description | Amount (RM) | Date | Recorded By
 * Categories are type-specific: Income → Consultation Fee, Medication Fee, Insurance Claim, Donation, Other Income
 *                              Expense → Staff Salary, Medication Supply, Asset Purchase, Equipment Maintenance, Utilities, Other Expense
 */
public class FinanceHandler {

    private static final String[] FINANCE_HEADER = {"Transaction ID", "Type", "Category", "Description", "Amount (RM)", "Date", "Recorded By"};
    private static final String FINANCE_FILE = FilePath.FINANCE.get();

    public static final String[] INCOME_CATEGORIES  = {"Consultation Fee", "Medication Fee", "Insurance Claim", "Donation", "Other Income"};
    public static final String[] EXPENSE_CATEGORIES = {"Staff Salary", "Medication Supply", "Asset Purchase", "Equipment Maintenance", "Utilities", "Other Expense"};

    /** Adds one transaction. Returns false (with a dialog) if type/category/description/amount is invalid. */
    public static boolean addFinanceRecord(String type, String category, String description, String amountText, String recordedBy) throws IOException {

        String normType = type.equalsIgnoreCase("Income") ? "Income"
                        : type.equalsIgnoreCase("Expense") ? "Expense" : null;
        if (normType == null) {
            JOptionPane.showMessageDialog(null, "Type must be Income or Expense.", "Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        boolean validCategory = false;
        for (String c : (normType.equals("Income") ? INCOME_CATEGORIES : EXPENSE_CATEGORIES)) {
            if (c.equalsIgnoreCase(category)) { validCategory = true; break; }
        }
        if (!validCategory) {
            JOptionPane.showMessageDialog(null, "Please choose a valid category for " + normType + ".", "Failed", JOptionPane.ERROR_MESSAGE);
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
                new String[]{txId, normType, category, description.trim(),
                             String.format("%.2f", amount), date, recordedBy},
                FINANCE_FILE, null, "Transaction recorded successfully!");
        return true;
    }

    /** Total of all Income records. */
    public static double getTotalIncome() throws IOException {
        double total = 0;
        for (String[] rec : FileManager.readFile(FINANCE_FILE)) {
            if (rec.length >= 5 && "Income".equalsIgnoreCase(rec[1].trim())) {
                try {
                    total += Double.parseDouble(rec[4].trim());   // Amount is index [4] in the 7-field layout
                } catch (NumberFormatException ignored) { } // skip malformed rows
            }
        }
        return total;
    }

    /** Total of all Expense records. */
    public static double getTotalExpenses() throws IOException {
        double total = 0;
        for (String[] rec : FileManager.readFile(FINANCE_FILE)) {
            if (rec.length >= 5 && "Expense".equalsIgnoreCase(rec[1].trim())) {
                try {
                    total += Double.parseDouble(rec[4].trim());   // Amount is index [4] in the 7-field layout
                } catch (NumberFormatException ignored) { } // skip malformed rows
            }
        }
        return total;
    }

    /** All transactions, file order. */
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