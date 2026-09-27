/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Div;
import com.itextpdf.layout.properties.TextAlignment;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;



/**
 *
 * @author user
 */
public class Exporter {
    
    protected Document document;
    protected String filename;
    protected File selectedFile;
    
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
                "File already exists. Do you want to replace it?",
                "Confirm Replace",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (result != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        selectedFile = file;
        PdfWriter writer = new PdfWriter(fileChooser.getSelectedFile().getAbsolutePath());
        PdfDocument pdf = new PdfDocument(writer);
        document = new Document(pdf);
        document.setMargins(40, 40, 40, 40);
        
        return true;
    }
    
    //add chart to pdf
    protected void addPanelToPdf(String title, JPanel chartPanel) throws IOException {
        chartPanel.setSize(chartPanel.getPreferredSize());
        chartPanel.doLayout();
        
        BufferedImage image = new BufferedImage(
            chartPanel.getWidth(),
            chartPanel.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graphics = image.createGraphics();
        chartPanel.printAll(graphics);
        graphics.dispose();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", outputStream);
        Image pdfImage = new Image(ImageDataFactory.create(outputStream.toByteArray()));
        pdfImage.scaleToFit(500, 300);;
        
        Div block = new Div();
        block.setKeepTogether(true);
        block.add(new Paragraph(title).setBold().setMarginBottom(10));
        block.add(pdfImage);
        block.add(new Paragraph().setMarginBottom(30));

        document.add(block);
    }
    
    public boolean createLabReportPdf() throws Exception {

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle("Save Laboratory Report");

        fileChooser.setSelectedFile(
                new File(filename + ".pdf")
        );

        int choice = fileChooser.showSaveDialog(null);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return false;
        }

        File file = fileChooser.getSelectedFile();

        String path = file.getAbsolutePath();

        // Add .pdf extension automatically
        if (!path.toLowerCase().endsWith(".pdf")) {
            file = new File(path + ".pdf");
        }

        // Ask before replacing existing file
        if (file.exists()) {

            int result = JOptionPane.showConfirmDialog(
                    null,
                    "File already exists. Do you want to replace it?",
                    "Confirm Replace",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (result != JOptionPane.YES_OPTION) {
                return false;
            }
        }

        selectedFile = file;

        PdfWriter writer =
                new PdfWriter(selectedFile.getAbsolutePath());

        PdfDocument pdfDocument =
                new PdfDocument(writer);

        document =
                new Document(pdfDocument);

        document.setMargins(
                40,
                40,
                40,
                40
        );

        return true;
    }
}
