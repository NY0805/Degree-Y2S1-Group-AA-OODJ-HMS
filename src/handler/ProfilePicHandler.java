/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handler;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author user
 */
public class ProfilePicHandler {
    
    public static void loadProfilePic(String currentUserId, JLabel lbProfilePic) {
        File profileFolder = new File("src/images/profilePic");
        File[] files = profileFolder.listFiles();
        
        if(files == null) {
            return;
        }
        boolean found = false;
        
        for (File file : files) {
            String filename = file.getName();
            if (filename.startsWith(currentUserId + ".")) {
                uploadProfilePic(file.getAbsolutePath(), lbProfilePic);
                found = true;
                break;
            }
        }
        if(!found) {
            File defaultImg = new File("src/images/default_profile_pic.png");
            if(defaultImg.exists()) {
                uploadProfilePic(defaultImg.getAbsolutePath(), lbProfilePic);
            }
        }
    }
    
    public static void selectProfilePic(JPanel currentPanel, String currentUserId, JLabel lbProfilePic) throws IOException {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(currentPanel);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            File profileFolder = new File("src/images/profilePic");
            if (!profileFolder.exists()) {
                profileFolder.mkdir();
            }

            String filename = selectedFile.getName();
            String extension = filename.substring(filename.lastIndexOf("."));
            File destination = new File(profileFolder, currentUserId + extension);
            Files.copy(selectedFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

            uploadProfilePic(destination.getAbsolutePath(), lbProfilePic);
            JOptionPane.showMessageDialog(null, "Profile picture uploaded successfully.");
        } 
    }
    
    public static void uploadProfilePic(String imagePath, JLabel label) {
        try {
            BufferedImage originalImage = ImageIO.read(new File(imagePath));
            
            if (originalImage == null) {
                System.out.println("Unable to read image: " + imagePath);
                return;
            }
            
            int labelWidth = label.getWidth();
            int labelHeight = label.getHeight();
            
            if (labelWidth <= 0 || labelHeight <= 0) {
                return;
            }

            //calculate how much width and height should scale
            //use max() to select the larger value (width or height)
            //Scale image so it completely fills the label
            double scale = Math.max((double) labelWidth / originalImage.getWidth(), (double) labelHeight / originalImage.getHeight());

            int newWidth = (int) (originalImage.getWidth() * scale);
            int newHeight = (int) (originalImage.getHeight() * scale);

            //create a resized version of image
            Image scaledImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            //create a blank canva that same size to the label, prepare to draw the image
            BufferedImage result = new BufferedImage(labelWidth, labelHeight, BufferedImage.TYPE_INT_RGB);

            Graphics2D g2 = result.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR); //make the image smoother
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY); //prioritize quality over speed

            //center the image
            int x = (labelWidth - newWidth) / 2;
            int y = (labelHeight - newHeight) / 2;

            g2.drawImage(scaledImage, x, y, null);
            g2.dispose();
            label.setIcon(new ImageIcon(result));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
