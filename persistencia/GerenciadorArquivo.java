package jogo.persistencia;

import jogo.modelo.Partida;

import java.io.*;

/**
 * Responsável por serializar e desserializar objetos Partida em formato binário.
 * Métodos com throws repassam exceções sem capturá-las (requisito do trabalho).
 */
public class GerenciadorArquivo {

    private static final String ARQUIVO_BINARIO = "dados/partida.dat";

    /**
     * Salva o objeto Partida em arquivo binário.
     * Repassa IOException sem capturar (cláusula throws).
     */
    public static void salvarPartida(Partida partida) throws IOException {
        File dir = new File("dados");
        if (!dir.exists()) dir.mkdirs();

        try (ObjectOutputStream oos =
                 new ObjectOutputStream(new FileOutputStream(ARQUIVO_BINARIO))) {
            oos.writeObject(partida);
        }
        System.out.println("Partida salva em: " + ARQUIVO_BINARIO);
    }

    /**
     * Carrega o objeto Partida do arquivo binário.
     * Repassa IOException e ClassNotFoundException (cláusula throws).
     */
    public static Partida carregarPartida() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois =
                 new ObjectInputStream(new FileInputStream(ARQUIVO_BINARIO))) {
            return (Partida) ois.readObject();
        }
    }

    /**
     * Verifica se existe arquivo de partida salva.
     */
    public static boolean existeArquivoSalvo() {
        return new File(ARQUIVO_BINARIO).exists();
    }
}
