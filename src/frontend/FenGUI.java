package frontend;

import javax.swing.*;
import java.awt.*;
import backend.FenParser;

/**
 * Ventana principal del programa.
 * Contiene el campo de texto FEN, el tablero, los paneles de información y botones.
 */
public class FenGUI extends JFrame {
    // Campos principales de la interfaz
    private final JTextField fenField;
    private final JButton pintarButton, limpiarButton, posForsythButton, posInicialButton;
    private final ChessBoardPanel boardPanel;
    private final JLabel fenActualLabel;
    private final JLabel turnoValueLabel, enroqueValueLabel, alPasoValueLabel, halfmoveValueLabel, fullmoveValueLabel;

    public FenGUI() {
        // Configuración general de la ventana
        Color fondo = new Color(245, 245, 250);
        setTitle("Analizador FEN");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(fondo);

        // Panel superior con campo de texto FEN
        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBackground(fondo);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        fenField = new JTextField("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        fenField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,220)),
                BorderFactory.createEmptyBorder(6,6,6,6)
        ));
        JLabel fenLabel = new JLabel("Cadena FEN: ");
        fenLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        topPanel.add(fenLabel, BorderLayout.WEST);
        topPanel.add(fenField, BorderLayout.CENTER);

        // Panel central con el tablero
        boardPanel = new ChessBoardPanel();
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(fondo);
        centerPanel.add(boardPanel, BorderLayout.CENTER);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(6,6,6,6));

        // Panel inferior con botones e información
        fenActualLabel = new JLabel("FEN actual: -");
        fenActualLabel.setHorizontalAlignment(SwingConstants.CENTER);
        fenActualLabel.setFont(new Font("Consolas", Font.PLAIN, 12));

        JPanel bottomPanel = new JPanel(new BorderLayout(8,8));
        bottomPanel.setBackground(fondo);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        split.setBackground(fondo);

        // Panel de botones (izquierda)
        JPanel leftButtonsWrapper = new JPanel(new GridBagLayout());
        leftButtonsWrapper.setBackground(fondo);
        JPanel leftButtons = new JPanel(new GridLayout(2, 2, 12, 12));
        leftButtons.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        leftButtons.setBackground(fondo);

        pintarButton = new JButton("Pintar Tablero");
        posInicialButton = new JButton("Pos. Inicial");
        limpiarButton = new JButton("Limpiar Tablero");
        posForsythButton = new JButton("Pos. Forsyth");

        JButton[] botones = {pintarButton, posInicialButton, limpiarButton, posForsythButton};
        for (JButton b : botones) {
            b.setFocusPainted(true);
            b.setPreferredSize(new Dimension(140, 36));
            b.setBackground(null);
        }

        leftButtons.add(pintarButton);
        leftButtons.add(posInicialButton);
        leftButtons.add(limpiarButton);
        leftButtons.add(posForsythButton);
        leftButtonsWrapper.add(leftButtons);

        // Panel de información (derecha)
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setBackground(fondo);

        JPanel infoPanel = new JPanel(new GridLayout(2, 5, 10, 6));
        infoPanel.setBackground(new Color(255,255,255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,200,210)),
                BorderFactory.createEmptyBorder(10,10,10,10)
        ));

        JLabel hTurno = new JLabel("Turno"); hTurno.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel hEnroque = new JLabel("Enroque"); hEnroque.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel hAlPaso = new JLabel("Al paso"); hAlPaso.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel hHalf = new JLabel("Media jugada"); hHalf.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel hFull = new JLabel("Jugada completa"); hFull.setHorizontalAlignment(SwingConstants.CENTER);

        turnoValueLabel = new JLabel("-"); turnoValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        enroqueValueLabel = new JLabel("-"); enroqueValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        alPasoValueLabel = new JLabel("-"); alPasoValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        halfmoveValueLabel = new JLabel("-"); halfmoveValueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        fullmoveValueLabel = new JLabel("-"); fullmoveValueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        infoPanel.add(hTurno);
        infoPanel.add(hEnroque);
        infoPanel.add(hAlPaso);
        infoPanel.add(hHalf);
        infoPanel.add(hFull);
        infoPanel.add(turnoValueLabel);
        infoPanel.add(enroqueValueLabel);
        infoPanel.add(alPasoValueLabel);
        infoPanel.add(halfmoveValueLabel);
        infoPanel.add(fullmoveValueLabel);

        rightWrapper.add(infoPanel);

        split.setLeftComponent(leftButtonsWrapper);
        split.setRightComponent(rightWrapper);

        bottomPanel.add(fenActualLabel, BorderLayout.NORTH);
        bottomPanel.add(split, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Eventos de botones
        pintarButton.addActionListener(e -> procesarFEN());
        limpiarButton.addActionListener(e -> limpiarTablero());
        posInicialButton.addActionListener(e -> cargarPosicionInicial());
        posForsythButton.addActionListener(e -> cargarEjemploForsyth());

        // Mostrar ventana
        split.setDividerLocation(0.5);
        setVisible(true);
    }

    // Analiza la cadena FEN e interpreta su contenido
    private void procesarFEN() {
        String fen = fenField.getText().trim();
        if (fen.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor ingresa una cadena FEN antes de analizar.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            FenParser parser = new FenParser();
            char[][] board = parser.parse(fen);
            boardPanel.setBoard(board);
            fenActualLabel.setText("FEN actual: " + fen);
            String[] partes = fen.trim().split("\\s+");
            if (partes.length == 6) {
                turnoValueLabel.setText(partes[1].equals("w") ? "Blancas" : "Negras");
                enroqueValueLabel.setText(partes[2]);
                alPasoValueLabel.setText(partes[3]);
                halfmoveValueLabel.setText(partes[4]);
                fullmoveValueLabel.setText(partes[5]);
            }
        } catch (Exception ex) {
            boardPanel.setBoard(new char[8][8]);
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error en la cadena FEN",
                    JOptionPane.ERROR_MESSAGE);
            limpiarInfo();
            fenActualLabel.setText("FEN actual: -");
        }
    }

    // Limpia tablero y datos mostrados
    private void limpiarTablero() {
        fenField.setText("");
        boardPanel.setBoard(new char[8][8]);
        fenActualLabel.setText("FEN actual: -");
        limpiarInfo();
    }

    // Restablece los valores informativos a "-"
    private void limpiarInfo() {
        turnoValueLabel.setText("-");
        enroqueValueLabel.setText("-");
        alPasoValueLabel.setText("-");
        halfmoveValueLabel.setText("-");
        fullmoveValueLabel.setText("-");
    }

    // Carga la posición inicial estándar
    private void cargarPosicionInicial() {
        fenField.setText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        procesarFEN();
    }

    // Carga una posición de ejemplo avanzada
    private void cargarEjemploForsyth() {
        fenField.setText("2r3k1/p3bqp1/1p2p2p/3pP3/3P1Q2/1P1B4/P5PP/5R1K b - - 2 27");
        procesarFEN();
    }
}