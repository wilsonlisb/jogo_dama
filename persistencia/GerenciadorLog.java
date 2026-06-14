package jogo.persistencia;

import jogo.modelo.Partida;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Escreve os resultados parciais e finais da partida em arquivo CSV.
 * Método principal repassa IOException (requisito: throws sem try-catch interno).
 */
public class GerenciadorLog {

    private static final String ARQUIVO_LOG = "dados/resultado_partida.csv";

    /**
     * Grava todos os movimentos da partida no arquivo CSV.
     * Lança IOException (repasse — sem try-catch neste método).
     */
    public static void gravarLog(Partida partida) throws IOException {
        File dir = new File("dados");
        if (!dir.exists()) dir.mkdirs();

        PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO_LOG, true));

        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        pw.println("# Registro gerado em: " + ts);
        pw.println("sequencia,timestamp,descricao");

        List<String> log = partida.getLog();
        for (int i = 0; i < log.size(); i++) {
            // Separa o timestamp da descrição para colunas CSV
            String linha = log.get(i);
            String tsEvento  = linha.substring(1, 9);      // HH:mm:ss
            String descricao = linha.substring(11);         // resto
            pw.println((i + 1) + "," + tsEvento + ",\"" + descricao + "\"");
        }

        // Resultado final
        pw.println();
        pw.println("# RESULTADO FINAL");
        pw.println(partida.gerarRegistro().replace("\n", " | "));
        pw.println();
        pw.close();

        System.out.println("Log gravado em: " + ARQUIVO_LOG);
    }

    /**
     * Grava resultado parcial (snapshot intermediário) no log.
     * Repassa IOException.
     */
    public static void gravarResultadoParcial(String descricao) throws IOException {
        File dir = new File("dados");
        if (!dir.exists()) dir.mkdirs();

        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO_LOG, true));
        pw.println("PARCIAL," + ts + ",\"" + descricao + "\"");
        pw.close();
    }
}
