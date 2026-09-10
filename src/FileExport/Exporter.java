/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import model.FilePath;
import util.PdfContent;



/**
 *
 * @author user
 */
public class Exporter {
    
    protected Document document;
    protected Component parent;
    protected String filename;
    protected PdfContent content;
    
    public Exporter(Component parent, String filename, PdfContent content) {
        this.document = document;
        this.parent = parent;
        this.filename = filename;
        this.content = content;
    }
    
    public Exporter(Document document) {
        this.document = document;
    }

    protected void addTitle(String title) {
        document.add(
            new Paragraph(title)
                .setBold()
                .setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
        );
    }
    
    public void createPdf() throws Exception {
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF");
        fileChooser.setSelectedFile(new File(filename));

        if (fileChooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        PdfWriter writer = new PdfWriter(fileChooser.getSelectedFile().getAbsolutePath());

        PdfDocument pdf = new PdfDocument(writer);
        document = new Document(pdf);
        document.setMargins(40, 40, 40, 40);

        content.create(document);
        document.close();
        JOptionPane.showMessageDialog(parent, "PDF exported successfully!");
        
    }
}
