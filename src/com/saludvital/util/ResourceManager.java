package com.saludvital.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Taskbar;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

public class ResourceManager {

    private static final String FONTS_PATH = "/fonts/";
    private static final String ICONS_PATH = "/icons/";
    private static final String REGULAR_FONT = "RobotoCondensed-Regular.ttf";
    private static final String BOLD_FONT = "RobotoCondensed-Bold.ttf";
    private static final String APP_ICON_FILE = "app_icon.png";
    private static final int[] APP_ICON_SIZES = {16, 24, 32, 48, 64, 128, 256};

    private static BufferedImage cachedAppIconSource;
    private static List<Image> cachedAppWindowIcons;

    public static Font getRegularFont(float size) {
        Font font = loadFont(REGULAR_FONT, size);
        if (font != null) {
            return font;
        }
        return new Font("SansSerif", Font.PLAIN, Math.round(size));
    }

    public static Font getBoldFont(float size) {
        Font font = loadFont(BOLD_FONT, size);
        if (font != null) {
            return font;
        }
        return new Font("SansSerif", Font.BOLD, Math.round(size));
    }

    private static Font loadFont(String fileName, float size) {
        String path = FONTS_PATH + fileName;
        try (InputStream stream = ResourceManager.class.getResourceAsStream(path)) {
            if (stream == null) {
                System.err.println("[ResourceManager] Fuente no encontrada en classpath: " + path);
                return null;
            }
            Font baseFont = Font.createFont(Font.TRUETYPE_FONT, stream);
            return baseFont.deriveFont(size);
        } catch (FontFormatException | IOException e) {
            System.err.println("[ResourceManager] Error al cargar fuente " + path + ": " + e.getMessage());
            return null;
        }
    }

    // Pasa -1 en width o height si deseas mantener la proporcion original
    public static ImageIcon loadIcon(String fileName, int width, int height) {
        String path = ICONS_PATH + fileName;
        URL resourceUrl = ResourceManager.class.getResource(path);
        if (resourceUrl == null) {
            System.err.println("[ResourceManager] Icono no encontrado en classpath: " + path);
            return null;
        }
        ImageIcon originalIcon = new ImageIcon(resourceUrl);
        Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    // Carga y escala progresivamente el ícono institucional (isotipo en recuadro blanco con borde turquesa)
    public static Image createFramedLogoImage(int size) {
        BufferedImage source = readAppIconSource();
        if (source != null) {
            return downscaleProgressive(source, size);
        }

        // Respaldo limpio si app_icon.png no estuviera disponible
        BufferedImage fallback = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = fallback.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int arc = Math.max(4, Math.round(size * 0.22f));
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, size - 1, size - 1, arc, arc);
        g2.setColor(new Color(14, 143, 163));
        g2.setStroke(new BasicStroke(Math.max(1f, size * 0.04f)));
        g2.drawRoundRect(0, 0, size - 1, size - 1, arc, arc);
        g2.dispose();
        return fallback;
    }

    // Reduce la imagen por mitades sucesivas para conservar nitidez en trazos finos
    private static BufferedImage downscaleProgressive(BufferedImage source, int targetSize) {
        if (source.getWidth() == targetSize && source.getHeight() == targetSize) {
            return source;
        }
        BufferedImage current = source;
        int width = current.getWidth();
        int height = current.getHeight();

        while (width > targetSize || height > targetSize) {
            int nextWidth = width / 2;
            int nextHeight = height / 2;
            if (nextWidth < targetSize) {
                nextWidth = targetSize;
            }
            if (nextHeight < targetSize) {
                nextHeight = targetSize;
            }

            BufferedImage step = new BufferedImage(nextWidth, nextHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, nextWidth, nextHeight, null);
            g2.dispose();

            current = step;
            width = nextWidth;
            height = nextHeight;
        }

        if (current.getWidth() != targetSize || current.getHeight() != targetSize) {
            BufferedImage exact = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = exact.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, targetSize, targetSize, null);
            g2.dispose();
            current = exact;
        }

        return current;
    }

    private static BufferedImage readAppIconSource() {
        if (cachedAppIconSource != null) {
            return cachedAppIconSource;
        }
        String path = ICONS_PATH + APP_ICON_FILE;
        URL resourceUrl = ResourceManager.class.getResource(path);
        if (resourceUrl == null) {
            System.err.println("[ResourceManager] Ícono de aplicación no encontrado en classpath: " + path);
            return null;
        }
        try {
            cachedAppIconSource = ImageIO.read(resourceUrl);
            return cachedAppIconSource;
        } catch (IOException e) {
            System.err.println("[ResourceManager] Error al leer ícono " + path + ": " + e.getMessage());
            return null;
        }
    }

    // Devuelve y cachea la lista multirresolución de íconos para ventanas y barra de tareas
    public static List<Image> getAppWindowIcons() {
        if (cachedAppWindowIcons == null) {
            List<Image> icons = new ArrayList<Image>();
            for (int i = 0; i < APP_ICON_SIZES.length; i++) {
                icons.add(createFramedLogoImage(APP_ICON_SIZES[i]));
            }
            cachedAppWindowIcons = Collections.unmodifiableList(icons);
        }
        return cachedAppWindowIcons;
    }

    // Aplica el ícono institucional a un JFrame o JDialog específico
    public static void applyAppIcon(Window window) {
        if (window != null) {
            window.setIconImages(getAppWindowIcons());
        }
    }

    // Configura el ícono institucional global en la barra de tareas y en JOptionPane sin dueño
    public static void configureGlobalAppIcons() {
        List<Image> icons = getAppWindowIcons();
        JOptionPane.getRootFrame().setIconImages(icons);
        try {
            if (Taskbar.isTaskbarSupported()) {
                Taskbar taskbar = Taskbar.getTaskbar();
                if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    taskbar.setIconImage(createFramedLogoImage(128));
                }
            }
        } catch (UnsupportedOperationException | SecurityException ignored) {
            // El entorno de escritorio no permite cambiar el ícono global desde Java
        }
    }
}
