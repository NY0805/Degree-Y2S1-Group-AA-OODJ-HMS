/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package FileExport;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import javax.swing.JOptionPane;

/**
 *
 * @author jx102
 */

public class LabReportExporter extends Exporter {

    public LabReportExporter(String filename) {
        super(filename);
    }

    public void exportLabReportPdf(
            String patientId,
            String reportType,
            String date,
            String imagePath
    ) throws Exception {

        boolean created = createLabReportPdf();

        if (!created) {
            return;
        }

        try {

            Paragraph title =
                    new Paragraph("Laboratory Report Result")
                            .setBold()
                            .setFontSize(24)
                            .setFontColor(
                                    new DeviceRgb(
                                            13,
                                            59,
                                            102
                                    )
                            )
                            .setTextAlignment(
                                    TextAlignment.CENTER
                            )
                            .setMarginBottom(25);

            document.add(title);


            // =========================
            // PATIENT INFORMATION
            // =========================

            Paragraph patientIdParagraph =
                    new Paragraph(
                            "Patient ID: " + patientId
                    )
                            .setFontSize(12)
                            .setMarginBottom(5);

            Paragraph reportTypeParagraph =
                    new Paragraph(
                            "Report Type: " + reportType
                    )
                            .setFontSize(12)
                            .setMarginBottom(5);

            Paragraph dateParagraph =
                    new Paragraph(
                            "Date: " + date
                    )
                            .setFontSize(12)
                            .setMarginBottom(20);


            document.add(patientIdParagraph);
            document.add(reportTypeParagraph);
            document.add(dateParagraph);


            // =========================
            // REPORT IMAGE TITLE
            // =========================

            Paragraph resultTitle =
                    new Paragraph("Report Result")
                            .setBold()
                            .setFontSize(16)
                            .setMarginTop(10)
                            .setMarginBottom(15);

            document.add(resultTitle);

            if (imagePath != null
                    && !imagePath.isBlank()
                    && !imagePath.equals("-")) {

                File imageFile =
                        new File(imagePath);

                if (!imageFile.isAbsolute()) {

                    String projectRoot =
                            System.getProperty("user.dir");

                    imageFile =
                            new File(
                                    projectRoot,
                                    imagePath
                            );
                }

                System.out.println(
                        "Image path: "
                        + imageFile.getAbsolutePath()
                );


                if (imageFile.exists()
                        && imageFile.isFile()) {

                    try {

                        byte[] imageBytes =
                                Files.readAllBytes(
                                        imageFile.toPath()
                                );

                        ImageData imageData =
                                ImageDataFactory.create(
                                        imageBytes
                                );

                        Image reportImage =
                                new Image(imageData);

                        // Prevent image from becoming
                        // larger than the PDF page
                        reportImage.setMaxWidth(500);

                        reportImage.setMaxHeight(550);

                        reportImage.setAutoScale(true);

                        reportImage.setHorizontalAlignment(
                                HorizontalAlignment.CENTER
                        );

                        document.add(reportImage);

                    } catch (Exception imageException) {

                        imageException.printStackTrace();

                        document.add(
                                new Paragraph(
                                        "Failed to load report image."
                                )
                                        .setItalic()
                                        .setFontColor(
                                                new DeviceRgb(
                                                        200,
                                                        0,
                                                        0
                                                )
                                        )
                                        .setTextAlignment(
                                                TextAlignment.CENTER
                                        )
                        );
                    }

                } else {

                    document.add(
                            new Paragraph(
                                    "Report image not found:\n"
                                    + imageFile.getAbsolutePath()
                            )
                                    .setItalic()
                                    .setFontColor(
                                            new DeviceRgb(
                                                    200,
                                                    0,
                                                    0
                                            )
                                    )
                                    .setTextAlignment(
                                            TextAlignment.CENTER
                                    )
                    );
                }

            } else {

                document.add(
                        new Paragraph(
                                "No report image available."
                        )
                                .setItalic()
                                .setTextAlignment(
                                        TextAlignment.CENTER
                                )
                );
            }

        } finally {

            if (document != null) {

                document.close();

                document = null;
            }
        }

        try {

            if (selectedFile != null
                    && selectedFile.exists()
                    && Desktop.isDesktopSupported()) {

                Desktop.getDesktop().open(
                        selectedFile
                );
            }

        } catch (Exception openException) {

            System.out.println(
                    "PDF created at: "
                    + selectedFile.getAbsolutePath()
            );

            openException.printStackTrace();
        }
    }
}
