import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

public class Image {

    private static final int ALPHA_THRESHOLD = 10;

    private BufferedImage originalImage;
    private BufferedImage processedImage;
    private int frameCounter = 0;
    private Consumer<BufferedImage> updateCallback;

    public void setUpdateCallback(Consumer<BufferedImage> callback) {
        this.updateCallback = callback;
    }

    public BufferedImage loadImage(String path) {
        System.out.println("Carregando imagem de: " + path);
        try {
            originalImage = ImageIO.read(new File(path));
            processedImage = new BufferedImage(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    BufferedImage.TYPE_INT_ARGB // Alpha RBG -> tipo para suportar transparência de PNGs
            );
            for (int y = 0; y < originalImage.getHeight(); y++) {
                for (int x = 0; x < originalImage.getWidth(); x++) {
                    processedImage.setRGB(x, y, originalImage.getRGB(x, y));
                }
            }
            return originalImage;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void fillImageWithStack(int startX, int startY, Color newColor) {
        if (processedImage == null) return;
        if (startX < 0 || startY < 0 ||
                startX >= processedImage.getWidth() ||
                startY >= processedImage.getHeight()) return;

        final int startARGB = processedImage.getRGB(startX, startY);
        final int startAlpha = (startARGB >>> 24) & 0xFF;
        final boolean fillByAlpha = startAlpha <= ALPHA_THRESHOLD;

        // Quando não for por alpha, usa RBG padrao
        final int targetRGB = startARGB & 0x00FFFFFF;
        final int replacementRGB = (newColor.getRGB() & 0x00FFFFFF) | 0xFF000000;

        if (!fillByAlpha && ((replacementRGB & 0x00FFFFFF) == targetRGB)) return;

        Stack<Pixel> pilha = new Stack<>();
        pilha.push(new Pixel(startX, startY));

        while (!pilha.isEmpty()) {
            Pixel curr = pilha.pop();
            int x = curr.getX();
            int y = curr.getY();

            if (x < 0 || x >= processedImage.getWidth() || y < 0 || y >= processedImage.getHeight()) {
                continue;
            }

            int argb = processedImage.getRGB(x, y);
            if (fillByAlpha) {
                int a = (argb >>> 24) & 0xFF;
                if (a > ALPHA_THRESHOLD) continue; // só preenche pixels "transparentes"
            } else {
                if ( (argb & 0x00FFFFFF) != targetRGB ) continue;
            }

            processedImage.setRGB(x, y, replacementRGB);

            pilha.push(new Pixel(x + 1, y));
            pilha.push(new Pixel(x - 1, y));
            pilha.push(new Pixel(x, y + 1));
            pilha.push(new Pixel(x, y - 1));

            if (frameCounter % 50 == 0) {
                dispatchUpdate();
                sleepQuiet(10);
            }
            frameCounter++;
        }

        dispatchUpdate();
    }

    public void fillImageWithQueue(int startX, int startY, Color newColor) {
        if (processedImage == null) return;
        if (startX < 0 || startY < 0 ||
                startX >= processedImage.getWidth() ||
                startY >= processedImage.getHeight()) return;

        final int startARGB = processedImage.getRGB(startX, startY);
        final int startAlpha = (startARGB >>> 24) & 0xFF;
        final boolean fillByAlpha = startAlpha <= ALPHA_THRESHOLD;

        final int targetRGB = startARGB & 0x00FFFFFF;
        final int replacementRGB = (newColor.getRGB() & 0x00FFFFFF) | 0xFF000000;

        if (!fillByAlpha && ((replacementRGB & 0x00FFFFFF) == targetRGB)) return;

        Queue<Pixel> fila = new Queue<>();
        fila.enqueue(new Pixel(startX, startY));

        while (!fila.isEmpty()) {
            Pixel curr = fila.dequeue();
            int x = curr.getX();
            int y = curr.getY();

            if (x < 0 || x >= processedImage.getWidth() || y < 0 || y >= processedImage.getHeight()) {
                continue;
            }

            int argb = processedImage.getRGB(x, y);
            if (fillByAlpha) {
                int a = (argb >>> 24) & 0xFF;
                if (a > ALPHA_THRESHOLD) continue;
            } else {
                if ((argb & 0x00FFFFFF) != targetRGB) continue;
            }

            processedImage.setRGB(x, y, replacementRGB);

            fila.enqueue(new Pixel(x + 1, y));
            fila.enqueue(new Pixel(x - 1, y));
            fila.enqueue(new Pixel(x, y + 1));
            fila.enqueue(new Pixel(x, y - 1));

            if (frameCounter % 10 == 0) {
                dispatchUpdate();
                sleepQuiet(30);
            }
            frameCounter++;
        }

        dispatchUpdate();
    }

    private void dispatchUpdate() {
        if (updateCallback == null) return;
        SwingUtilities.invokeLater(() -> updateCallback.accept(processedImage));
    }

    private static void sleepQuiet(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    public BufferedImage getProcessedImage() {
        return processedImage;
    }


    public void saveProcessedImage(String outputPath) {
        try {
            ImageIO.write(processedImage, "png", new File(outputPath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}