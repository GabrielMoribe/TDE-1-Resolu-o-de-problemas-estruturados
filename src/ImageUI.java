import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ImageUI extends JFrame {
    private JLabel imageLabel;
    private JPanel imagePanel;

    public ImageUI() {
        setTitle("Visualizador de Colorização");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        imagePanel = new JPanel();
        imagePanel.setBackground(Color.LIGHT_GRAY);
        imageLabel = new JLabel();
        imagePanel.add(imageLabel);

        JScrollPane scrollPane = new JScrollPane(imagePanel);
        add(scrollPane, BorderLayout.CENTER);

        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void updateImage(BufferedImage image) {
        if (image != null) {
            ImageIcon icon = new ImageIcon(image);
            imageLabel.setIcon(icon);
            imagePanel.revalidate();
            imagePanel.repaint();
        }
    }
}