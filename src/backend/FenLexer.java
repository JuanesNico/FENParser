package backend;

/**
 * Verifica que una cadena FEN solo contenga caracteres permitidos.
 */
public class FenLexer {

    // Recorre la cadena FEN y valida cada carácter.
    public void validarCaracteres(String fen) throws Exception {
        if (fen == null) throw new Exception("La cadena FEN es nula.");
        for (int i = 0; i < fen.length(); i++) {
            char c = fen.charAt(i);
            if (!esValido(c))
                throw new Exception("Carácter inválido en posición " + (i + 1) + ": '" + c + "'.");
        }
    }

    // Verifica si un carácter individual pertenece al conjunto permitido.
    private boolean esValido(char c) {
        String piezas = "PNBRQKpnbrqk"; // Letras válidas para piezas
        return piezas.indexOf(c) != -1 ||
                (c >= '0' && c <= '9') || // Números
                c == ' ' || c == '/' || c == '-' || // Separadores
                (c >= 'a' && c <= 'h') || // Columnas válidas
                c == 'w' || c == 'b'; // Turnos válidos
    }
}