package client.utils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.util.LoadLibs;

public class BotUtils {
    private BotUtils() {
    }

    public static String getCapchar(byte[] array) throws Exception {
        BufferedImage original = BotUtils.prepareImageForOcr(array);

        File tessDataFolder = LoadLibs.extractTessResources("tessdata");
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessDataFolder.getAbsolutePath());
        tesseract.setLanguage("eng");
        tesseract.setTessVariable("tessedit_char_whitelist", "0123456789");

        // Perform OCR on the BufferedImage
        String result = tesseract.doOCR(original);

        // BotUtils.saveImage(original, "C:/output.png", "png");
        return result;
    }

    public static BufferedImage prepareImageForOcr(byte[] array) throws IOException {
        BufferedImage original = ImageIO.read(new ByteArrayInputStream(array));
        // Crop center (assuming the number is small and centered)
        int cropWidth = 50; // adjust as needed
        int cropHeight = 20; // adjust as needed
        int x = (original.getWidth() - cropWidth) / 2;
        int y = (original.getHeight() - cropHeight) / 2;
        BufferedImage cropped = original.getSubimage(x, y, cropWidth, cropHeight);

        // Convert to RGB (remove transparency)
        BufferedImage rgbImage = new BufferedImage(
                cropped.getWidth(),
                cropped.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgbImage.createGraphics();
        g.setColor(Color.BLACK); // set background white
        g.fillRect(0, 0, cropped.getWidth(), cropped.getHeight());
        g.drawImage(cropped, 0, 0, null);
        g.dispose();

        // Optionally, scale up for better OCR
        int scale = 4;
        BufferedImage scaled = new BufferedImage(
                rgbImage.getWidth() * scale,
                rgbImage.getHeight() * scale,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(rgbImage, 0, 0, scaled.getWidth(), scaled.getHeight(), null);
        g2.dispose();

        return scaled;
    }

    public static void saveImage(BufferedImage image, String filePath, String format) {
        try {
            // Create a File object for the destination path
            File outputFile = new File(filePath);

            // Write the image to the file
            ImageIO.write(image, format, outputFile);

            System.out.println("Image successfully saved to: " + filePath);
        } catch (IOException e) {
            System.err.println("Error saving image: " + e.getMessage());
        }
    }

    public static void saveData(byte[] data, String filePath) {
        try {

            File outputFile = new File(filePath);
            outputFile.getParentFile().mkdirs();

            // Write the data to the file
            java.io.FileOutputStream fos = new java.io.FileOutputStream(outputFile);
            fos.write(data);
            fos.close();

            System.out.println("Data successfully saved to: " + filePath);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

}