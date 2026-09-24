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
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 *
 * @author user
 */
public class ProfilePicHandler {
    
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
