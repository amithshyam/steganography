package com.example.stegano_app.Service;

import java.awt.image.BufferedImage;

public class ImageUtil {

    public enum Channel { RED, GREEN, BLUE }

    // Extract a single color channel as 2D array
    public static double[][] getChannel(BufferedImage img, Channel ch) {
        int w = img.getWidth();
        int h = img.getHeight();
        double[][] arr = new double[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                arr[y][x] = ch == Channel.RED ? r : ch == Channel.GREEN ? g : b;
            }
        }
        return arr;
    }

    // Write modified channel back to image
    public static BufferedImage writeChannelBack(BufferedImage base, double[][] channel, Channel ch) {
        int w = base.getWidth();
        int h = base.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = base.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int val = (int) Math.round(channel[y][x]);
                if (val < 0) val = 0;
                if (val > 255) val = 255;
                int nr = ch == Channel.RED ? val : r;
                int ng = ch == Channel.GREEN ? val : g;
                int nb = ch == Channel.BLUE ? val : b;
                out.setRGB(x, y, (nr << 16) | (ng << 8) | nb);
            }
        }
        return out;
    }

    // 1-level Haar DWT forward
    public static double[][] haarDWTForward(double[][] channel) {
        int rows = channel.length;
        int cols = channel[0].length;
        int newRows = rows / 2;
        int newCols = cols / 2;

        double[][] horiz = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < newCols; c++) {
                double a = channel[r][2 * c];
                double b = channel[r][2 * c + 1];
                horiz[r][c] = (a + b) / 2.0;        // Approx
                horiz[r][newCols + c] = (a - b) / 2.0; // Detail
            }
        }

        double[][] LL = new double[newRows][newCols];
        for (int r = 0; r < newRows; r++) {
            for (int c = 0; c < newCols; c++) {
                double a = horiz[2 * r][c];
                double b = horiz[2 * r + 1][c];
                LL[r][c] = (a + b) / 2.0;
            }
        }
        return LL;
    }

    // Inverse 1-level Haar DWT
    public static double[][] haarDWTInverse(double[][] original, double[][] modifiedLL) {
        int rows = original.length;
        int cols = original[0].length;
        int newRows = modifiedLL.length;
        int newCols = modifiedLL[0].length;

        double[][] horiz = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < newCols; c++) {
                double a = original[r][2 * c];
                double b = original[r][2 * c + 1];
                horiz[r][c] = (a + b) / 2.0;
                horiz[r][newCols + c] = (a - b) / 2.0;
            }
        }

        double[][] LH = new double[newRows][newCols];
        double[][] HL = new double[newRows][newCols];
        double[][] HH = new double[newRows][newCols];

        for (int r = 0; r < newRows; r++) {
            for (int c = 0; c < newCols; c++) {
                double a = horiz[2 * r][c];
                double b = horiz[2 * r + 1][c];
                LH[r][c] = (a - b) / 2.0;

                double a2 = horiz[2 * r][newCols + c];
                double b2 = horiz[2 * r + 1][newCols + c];
                HL[r][c] = (a2 + b2) / 2.0;
                HH[r][c] = (a2 - b2) / 2.0;
            }
        }

        double[][] invHoriz = new double[rows][cols];
        for (int r = 0; r < newRows; r++) {
            for (int c = 0; c < newCols; c++) {
                double mLL = modifiedLL[r][c];
                invHoriz[2 * r][c] = mLL + LH[r][c];
                invHoriz[2 * r + 1][c] = mLL - LH[r][c];
                invHoriz[2 * r][newCols + c] = HL[r][c] + HH[r][c];
                invHoriz[2 * r + 1][newCols + c] = HL[r][c] - HH[r][c];
            }
        }

        double[][] reconstructed = new double[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < newCols; c++) {
                double approx = invHoriz[r][c];
                double detail = invHoriz[r][newCols + c];
                reconstructed[r][2 * c] = approx + detail;
                reconstructed[r][2 * c + 1] = approx - detail;
            }
        }

        return reconstructed;
    }
}
