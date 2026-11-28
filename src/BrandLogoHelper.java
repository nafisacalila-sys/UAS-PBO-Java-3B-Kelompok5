import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public final class BrandLogoHelper {
    private static final int LOGO_WIDTH = 580;
    private static final int LOGO_HEIGHT = 170;
    private static volatile BufferedImage cachedLogo;

    private BrandLogoHelper() {
    }

    public static File ensureLogoExists() throws IOException {
        File file = new File("assets\\logo_cuciin_aja.png");
        if (!file.isFile()) {
            File directory = file.getParentFile();
            if (!directory.exists() && !directory.mkdirs())
                throw new IOException("Folder assets tidak dapat dibuat.");
            if (!ImageIO.write(createLogoImage(false), "png", file))
                throw new IOException("Format PNG tidak tersedia untuk menyimpan logo.");
        }
        return file;
    }

    public static BufferedImage logoImage() {
        BufferedImage current = cachedLogo;
        if (current != null)
            return current;
        try {
            BufferedImage image = ImageIO.read(ensureLogoExists());
            if (image == null)
                throw new IOException("File logo tidak dapat dibaca sebagai PNG.");
            cachedLogo = image;
            return cachedLogo;
        } catch (IOException ex) {
            throw new IllegalStateException("Logo Cuciin Aja tidak dapat disiapkan.", ex);
        }
    }

    public static ImageIcon logoIcon(int width, int height) {
        Image scaled = logoImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static ImageIcon logoIconOnDark(int width, int height) {
        Image scaled = createLogoImage(true).getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    public static JPanel createBrandPanel() {
        return new JPanel() {
            {
                setOpaque(true);
                setPreferredSize(new java.awt.Dimension(270, 520));
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(0x102F4A),
                        getWidth(), getHeight(), new Color(0x128AAB)));
                g.fillRect(0, 0, getWidth(), getHeight());
                int logoWidth = Math.min(getWidth() - 28, 252);
                int logoHeight = logoWidth * LOGO_HEIGHT / LOGO_WIDTH;
                int logoX = (getWidth() - logoWidth) / 2;
                int logoY = Math.max(58, getHeight() / 3 - logoHeight / 2);
                g.drawImage(createLogoImage(true), logoX, logoY, logoWidth, logoHeight, null);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 19));
                String heading = "Laundry lebih mudah";
                int headingWidth = g.getFontMetrics().stringWidth(heading);
                g.drawString(heading, (getWidth() - headingWidth) / 2, logoY + logoHeight + 54);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                String caption = "Bersih, rapi, siap menemani harimu.";
                int captionWidth = g.getFontMetrics().stringWidth(caption);
                g.drawString(caption, (getWidth() - captionWidth) / 2, logoY + logoHeight + 82);
                g.dispose();
            }
        };
    }

    private static BufferedImage createLogoImage(boolean lightText) {
        BufferedImage image = new BufferedImage(LOGO_WIDTH, LOGO_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(0x0F5F83));
        g.fillRoundRect(24, 25, 122, 122, 28, 28);
        g.setColor(new Color(0xD9F5FB));
        g.fillRoundRect(34, 35, 102, 102, 23, 23);
        g.setColor(new Color(0x1286AD));
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(49, 50, 72, 72);
        g.setColor(new Color(0x63D5EB));
        g.fill(new Ellipse2D.Double(58, 59, 54, 54));

        g.setColor(Color.WHITE);
        Path2D swirl = new Path2D.Double();
        swirl.moveTo(101, 69);
        swirl.curveTo(80, 57, 65, 77, 78, 89);
        swirl.curveTo(88, 98, 102, 86, 95, 78);
        swirl.curveTo(88, 71, 79, 80, 86, 85);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(swirl);
        g.setColor(new Color(0x70D8EC));
        g.fill(new Ellipse2D.Double(119, 41, 12, 12));
        g.fill(new Ellipse2D.Double(43, 29, 8, 8));
        g.setColor(new Color(0xB8F0F7));
        g.fill(new Ellipse2D.Double(128, 62, 7, 7));
        g.setColor(new Color(0x0B3852));
        g.fillRoundRect(75, 29, 18, 5, 3, 3);

        g.setColor(lightText ? Color.WHITE : new Color(0x15344B));
        g.setFont(new Font("Segoe UI", Font.BOLD, 49));
        g.drawString("Cuciin Aja", 168, 96);
        g.setColor(lightText ? new Color(0xB8F0F7) : new Color(0x1688AA));
        g.setFont(new Font("Segoe UI", Font.PLAIN, 19));
        g.drawString("Bersihnya bikin nyaman", 172, 129);
        g.dispose();
        return image;
    }
}
