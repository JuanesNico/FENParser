package frontend;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;

/**
 * Panel que muestra el tablero de ajedrez y las piezas.
 * Carga imágenes desde la carpeta /resources/pieces.
 */
public class ChessBoardPanel extends JPanel {
    private char[][] board;
    private final HashMap<Character, BufferedImage> pieceImages;

    public ChessBoardPanel() {
        board = new char[8][8];
        for (int i = 0; i < 8; i++)
            for (int j = 0; j < 8; j++)
                board[i][j] = ' ';

        pieceImages = new HashMap<>();
        setPreferredSize(new Dimension(380, 380));
        setBackground(new Color(245, 245, 250));
        cargarImagenes();
    }

    // Carga las imágenes de las piezas
    private void cargarImagenes() {
        String[] keys = {"K","Q","R","B","N","P","k","q","r","b","n","p"};
        String[] files = {
                "king_white.png","queen_white.png","rook_white.png","bishop_white.png","knight_white.png","pawn_white.png",
                "king_black.png","queen_black.png","rook_black.png","bishop_black.png","knight_black.png","pawn_black.png"
        };

        for (int i = 0; i < keys.length; i++) {
            String resourcePath = "/pieces/" + files[i];
            try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
                if (is != null) {
                    pieceImages.put(keys[i].charAt(0), ImageIO.read(is));
                    System.out.println("Cargada: " + resourcePath);
                }
            } catch (Exception e) {
                System.err.println("Error cargando " + resourcePath + ": " + e.getMessage());
            }
        }

        // Si no se encuentra en el classpath, intenta desde la carpeta local
        if (pieceImages.isEmpty()) {
            String baseDiskPath = "resources/pieces/";
            for (int i = 0; i < keys.length; i++) {
                File f = new File(baseDiskPath + files[i]);
                if (f.exists()) {
                    try {
                        pieceImages.put(keys[i].charAt(0), ImageIO.read(f));
                        System.out.println("Cargada desde disco: " + f.getPath());
                    } catch (Exception e) {
                        System.err.println("Error leyendo imagen: " + e.getMessage());
                    }
                }
            }
        }
    }

    // Recibe y actualiza el tablero desde una matriz de caracteres
    public void setBoard(char[][] board) {
        if (board == null) {
            this.board = new char[8][8];
        } else {
            this.board = board;
        }
        repaint();
    }

    // Dibuja el tablero, las piezas y las coordenadas
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cellSize = Math.min(getWidth(), getHeight()) / 9;
        int offsetX = (getWidth() - cellSize * 8) / 2;
        int offsetY = (getHeight() - cellSize * 8) / 2;

        // Sombra decorativa
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillRoundRect(offsetX + 6, offsetY + 6, cellSize * 8, cellSize * 8, 12, 12);

        // Casillas y piezas
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                boolean light = (i + j) % 2 == 0;
                g2.setColor(light ? new Color(245, 222, 179) : new Color(139, 69, 19));
                g2.fillRect(offsetX + j * cellSize, offsetY + i * cellSize, cellSize, cellSize);

                char piece = board[i][j];
                BufferedImage img = pieceImages.get(piece);
                if (img != null) {
                    g2.drawImage(img, offsetX + j * cellSize, offsetY + i * cellSize, cellSize, cellSize, null);
                }
            }
        }

        // Letras (a-h) y números (1-8)
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(Color.DARK_GRAY);
        for (int j = 0; j < 8; j++)
            g2.drawString(String.valueOf((char) ('a' + j)), offsetX + j * cellSize + cellSize / 2 - 4, offsetY + cellSize * 8 + 15);
        for (int i = 0; i < 8; i++)
            g2.drawString(String.valueOf(8 - i), offsetX - 15, offsetY + i * cellSize + cellSize / 2 + 4);

        // Borde del tablero
        g2.setColor(new Color(60, 60, 60));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(offsetX, offsetY, cellSize * 8, cellSize * 8, 12, 12);
    }
}