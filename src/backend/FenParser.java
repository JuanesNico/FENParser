package backend;

import java.util.HashSet;

/**
 * Analiza y valida una cadena FEN (Forsyth–Edwards Notation).
 * Separa los 6 campos y construye la matriz de 8x8 con las piezas.
 */
public class FenParser {

    public char[][] parse(String fen) throws Exception {
        if (fen == null)
            throw new Exception("La cadena FEN es nula.");

        String[] partes = fen.trim().split("\\s+");
        if (partes.length != 6)
            throw new Exception("La cadena FEN debe tener exactamente 6 secciones separadas por espacios (encontradas: " + partes.length + ").");

        String piecePlacement = partes[0]; // Distribución de piezas
        String side = partes[1];           // Turno de juego: 'w' o 'b'
        String castling = partes[2];       // Derechos de enroque
        String enPassant = partes[3];      // Casilla de captura al paso
        String halfmove = partes[4];       // Reloj de medias jugadas
        String fullmove = partes[5];       // Contador de jugadas completas

        // Validación básica de cada campo
        validarCharsPiecePlacement(piecePlacement);
        if (!(side.equals("w") || side.equals("b")))
            throw new Exception("El segundo campo (turno) debe ser 'w' para blancas o 'b' para negras.");
        validarCharsCastling(castling);
        validarCharsEnPassant(enPassant);
        if (!halfmove.matches("^\\d+$"))
            throw new Exception("El contador de media jugada debe ser un número entero mayor o igual que 0.");
        if (!fullmove.matches("^\\d+$"))
            throw new Exception("El contador de jugada completa debe ser un número entero mayor o igual que 1.");

        // Construcción del tablero y validaciones adicionales
        char[][] tablero = construirTablero(piecePlacement);
        validarCastling(castling);
        validarEnPassant(enPassant);
        validarHalfmoveClock(halfmove);
        validarFullmoveCounter(fullmove);
        return tablero;
    }

    // Verifica que el campo de distribución de piezas contenga solo caracteres válidos.
    private void validarCharsPiecePlacement(String s) throws Exception {
        if (s == null || s.isEmpty())
            throw new Exception("La sección de distribución de piezas está vacía.");

        String piezas = "PNBRQKpnbrqk";
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '/') continue;
            if (Character.isDigit(c)) {
                if (c < '1' || c > '8')
                    throw new Exception("El dígito '" + c + "' en la distribución de piezas no es válido. Solo se permiten números entre 1 y 8.");
                continue;
            }
            if (piezas.indexOf(c) == -1)
                throw new Exception("La sección de la distribución de piezas contiene caracteres no válidos. Solo se permiten letras de piezas (PNBRQKpnbrqk), dígitos (1-8) y '/'.");
        }
    }

    // Verifica que el campo de enroque solo contenga los caracteres permitidos (KQkq o '-').
    private void validarCharsCastling(String c) throws Exception {
        if (c == null || c.isEmpty())
            throw new Exception("El campo de enroque no puede estar vacío. Usa '-' si no hay derechos de enroque.");
        if (c.equals("-")) return;
        for (char ch : c.toCharArray()) {
            if ("KQkq".indexOf(ch) == -1)
                throw new Exception("El campo de enroque sólo puede contener los caracteres 'K', 'Q', 'k' o 'q', o '-' si no hay enroques.");
        }
    }

    // Verifica que el campo de en-passant esté correctamente formateado. Debe ser '-' o una casilla válida (ej. e3, d6).
    private void validarCharsEnPassant(String e) throws Exception {
        if (e == null || e.isEmpty())
            throw new Exception("El campo de en-passant no puede estar vacío. Usa '-' si no aplica.");
        if (e.equals("-")) return;
        if (e.length() != 2)
            throw new Exception("El campo de en-passant debe indicar una casilla válida como 'e3' o 'd6', o el símbolo '-' si no aplica.");
        char file = e.charAt(0);
        char rank = e.charAt(1);
        if (file < 'a' || file > 'h' || (rank != '3' && rank != '6'))
            throw new Exception("El campo de en-passant debe indicar una casilla válida como 'e3' o 'd6', o el símbolo '-' si no aplica.");
    }

    // Construye el tablero 8x8 a partir de la primera parte de la cadena FEN.
    private char[][] construirTablero(String posiciones) throws Exception {
        String[] filas = posiciones.split("/");
        if (filas.length != 8)
            throw new Exception("El tablero debe tener exactamente 8 filas separadas por '/' (encontradas: " + filas.length + ").");

        char[][] tablero = new char[8][8];
        for (int i = 0; i < 8; i++) {
            String fila = filas[i];
            int col = 0;
            if (fila.isEmpty())
                throw new Exception("La fila " + (i + 1) + " del tablero está vacía.");
            for (char c : fila.toCharArray()) {
                if (Character.isDigit(c)) {
                    int vacias = Character.getNumericValue(c);
                    for (int j = 0; j < vacias; j++) tablero[i][col++] = ' ';
                } else {
                    tablero[i][col++] = c;
                }
            }
            if (col != 8)
                throw new Exception("La fila " + (i + 1) + " tiene menos o más de 8 casillas (encontradas: " + col + ").");
        }
        return tablero;
    }

    // Verifica que no haya duplicados en el campo de enroque.
    private void validarCastling(String c) throws Exception {
        if (c.equals("-")) return;

        HashSet<Character> vistos = new HashSet<>();
        for (char ch : c.toCharArray()) {
            if (!vistos.add(ch))
                throw new Exception("El campo de enroque contiene un carácter duplicado: '" + ch + "'.");
        }
    }

    // Comprueba el formato de la casilla de captura al paso.
    private void validarEnPassant(String e) throws Exception {
        if (e.equals("-")) return;
        if (!e.matches("^[a-h][36]$"))
            throw new Exception("El campo de en-passant debe indicar una casilla válida como 'e3' o 'd6', o el símbolo '-' si no aplica.");
    }

    // Valida que el contador de medias jugadas sea un número mayor o igual a 0.
    private void validarHalfmoveClock(String h) throws Exception {
        int valor = Integer.parseInt(h);
        if (valor < 0)
            throw new Exception("El contador de media jugada debe ser un número entero mayor o igual que 0.");
    }

    // Valida que el contador de jugadas completas sea un número mayor o igual a 1.
    private void validarFullmoveCounter(String f) throws Exception {
        int valor = Integer.parseInt(f);
        if (valor < 1)
            throw new Exception("El contador de jugada completa debe ser un número entero mayor o igual que 1.");
    }
}