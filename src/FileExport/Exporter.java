/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.properties.TextAlignment;
import java.awt.Component;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import model.FilePath;



/**
 *
 * @author user
 */
public class Exporter {
    
    protected Document document;
    protected String filename;
    
    public Exporter(String filename) {
        this.filename = filename;
    }

    protected void addTitle(String title) {
        document.add(
            new Paragraph(title)
                .setBold()
                .setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
        );
    }
    
    public boolean createPdf() throws Exception {
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF");
        fileChooser.setSelectedFile(new File(filename));

        if (fileChooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        
        File file = fileChooser.getSelectedFile();
        if (file.exists()) {
            int result = JOptionPane.showConfirmDialog(
                null,
                "File already exists. Do you want to overwrite it?",
                "Confirm Overwrite",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (result != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        PdfWriter writer = new PdfWriter(fileChooser.getSelectedFile().getAbsolutePath());
        PdfDocument pdf = new PdfDocument(writer);
        document = new Document(pdf);
        document.setMargins(40, 40, 40, 40);

        return true;
    }
}
