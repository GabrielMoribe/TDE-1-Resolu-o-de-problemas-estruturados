import javax.swing.*;
import java.awt.Color;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ImageUI viewer = new ImageUI();
            Image imagem = new Image();

            imagem.setUpdateCallback(viewer::updateImage);

            imagem.loadImage("src/asset/document_8847796.png");
            viewer.updateImage(imagem.getProcessedImage());

            // Usando Pilha
//            new Thread(() -> {
//                try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
//                System.out.println("Iniciando colorização com Pilha...");
//                imagem.fillImageWithStack(256, 256, Color.RED);  //<-- Coordenada inicial , tem que arrumar
//                System.out.println("Processamento concluído!");
//                imagem.saveProcessedImage("src/output/resultado.png");
//            }, "flood-fill-thread").start();


            // Usando Fila
            new Thread(() -> {
                try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                System.out.println("Iniciando colorização com Pilha...");
                imagem.fillImageWithQueue(256, 256, Color.RED);  //<-- Coordenada inicial , tem que arrumar
                System.out.println("Processamento concluído!");
                imagem.saveProcessedImage("src/output/resultado.png");
            }, "flood-fill-thread").start();

        });

    }
}