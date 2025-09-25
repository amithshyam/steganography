package com.example.stegano_app.Util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import de.graetz23.jwave.Transform;
import de.graetz23.jwave.transforms.FastWaveletTransform;
import de.graetz23.jwave.transforms.wavelets.daubechies.Daubechies2;
import org.jtransforms.dct.DoubleDCT_2D;

public class StegoDWT_DCT_Util {

    // Helper: next power of 2
    private static int nextPowerOf2(int n) {
        int pow = 1;
        while (pow < n) pow *= 2;
        return pow;
    }

    /**
     * Encode message into image using DCT + DWT.
     * @param inputImagePath path of original image
     * @param message the message to hide
     * @param key the key for embedding
     * @param messageId ID of the message (used to name encoded file)
     * @return full path of encoded image
     */
    public static String encode(String inputImagePath, String message, String key, Long messageId) throws IOException {
        BufferedImage image = ImageIO.read(new File(inputImagePath));
        int width = image.getWidth();
        int height = image.getHeight();

        // Convert to grayscale 2D array
        double[][] pixels = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int gray = (rgb >> 16) & 0xff; // red channel
                pixels[y][x] = gray;
            }
        }

        // Apply DCT
        DoubleDCT_2D dct = new DoubleDCT_2D(height, width);
        dct.forward(pixels, true);

        // DWT requires power-of-2 length → pad each row
        int paddedWidth = nextPowerOf2(width);
        int paddedHeight = nextPowerOf2(height);

        double[][] paddedPixels = new double[paddedHeight][paddedWidth];
        for (int y = 0; y < height; y++) {
            System.arraycopy(pixels[y], 0, paddedPixels[y], 0, width);
        }

        Transform transform = new Transform(new FastWaveletTransform(new Daubechies2()));

        // Apply DWT row by row
        for (int y = 0; y < paddedHeight; y++) {
            paddedPixels[y] = transform.forward(paddedPixels[y]);
        }

        // Store message length at first pixel
        paddedPixels[0][0] = message.length();

        // Embed message using key
        byte[] msgBytes = message.getBytes();
        int keyInt = Math.abs(key.hashCode());
        int index = keyInt % (paddedWidth * paddedHeight);

        for (byte b : msgBytes) {
            int row = index / paddedWidth;
            int col = index % paddedWidth;
            if (row == 0 && col == 0) index = (index + 1) % (paddedWidth * paddedHeight);
            paddedPixels[row][col] += (b & 0xff) * 0.1;
            index = (index + 1) % (paddedWidth * paddedHeight);
        }

        // Inverse DWT row by row
        for (int y = 0; y < paddedHeight; y++) {
            paddedPixels[y] = transform.reverse(paddedPixels[y]);
        }

        // Crop back to original size
        double[][] invDWT = new double[height][width];
        for (int y = 0; y < height; y++) {
            System.arraycopy(paddedPixels[y], 0, invDWT[y], 0, width);
        }

        // Inverse DCT
        dct.inverse(invDWT, true);

        // --- Fixed folder for encoded images ---
        String encodedFolderPath = "C:\\Users\\AMITH SHYAM\\OneDrive\\Desktop\\s3\\project mini\\encoded_images";
        File encodedFolder = new File(encodedFolderPath);
        if (!encodedFolder.exists()) {
            boolean created = encodedFolder.mkdirs();
            System.out.println("Encoded folder created: " + created + " at " + encodedFolderPath);
        }

        // Save encoded image in folder with message ID
        String outputPath = encodedFolderPath + File.separator + "encoded_" + messageId + ".png";

        BufferedImage encodedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int gray = (int) Math.round(invDWT[y][x]);
                gray = Math.max(0, Math.min(255, gray));
                int rgb = (gray << 16) | (gray << 8) | gray;
                encodedImage.setRGB(x, y, rgb);
            }
        }

        ImageIO.write(encodedImage, "png", new File(outputPath));

        return outputPath; // return full path
    }

    // Decode message from image (unchanged)
    public static String decode(String encodedImagePath, String key) throws IOException {
        BufferedImage image = ImageIO.read(new File(encodedImagePath));
        int width = image.getWidth();
        int height = image.getHeight();

        // Convert to grayscale 2D array
        double[][] pixels = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int gray = (rgb >> 16) & 0xff;
                pixels[y][x] = gray;
            }
        }

        // DCT
        DoubleDCT_2D dct = new DoubleDCT_2D(height, width);
        dct.forward(pixels, true);

        // DWT padding
        int paddedWidth = nextPowerOf2(width);
        int paddedHeight = nextPowerOf2(height);

        double[][] paddedPixels = new double[paddedHeight][paddedWidth];
        for (int y = 0; y < height; y++) {
            System.arraycopy(pixels[y], 0, paddedPixels[y], 0, width);
        }

        Transform transform = new Transform(new FastWaveletTransform(new Daubechies2()));

        // Apply DWT row by row
        for (int y = 0; y < paddedHeight; y++) {
            paddedPixels[y] = transform.forward(paddedPixels[y]);
        }

        // Read message length
        int msgLength = (int) paddedPixels[0][0];

        // Extract message
        byte[] msgBytes = new byte[msgLength];
        int keyInt = Math.abs(key.hashCode());
        int index = keyInt % (paddedWidth * paddedHeight);

        for (int i = 0; i < msgLength; i++) {
            int row = index / paddedWidth;
            int col = index % paddedWidth;
            if (row == 0 && col == 0) index = (index + 1) % (paddedWidth * paddedHeight);
            msgBytes[i] = (byte) Math.round(paddedPixels[row][col] / 0.1);
            index = (index + 1) % (paddedWidth * paddedHeight);
        }

        return new String(msgBytes);
    }
}
