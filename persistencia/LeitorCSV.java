package jogo.persistencia;

import jogo.modelo.Jogador;
import jogo.modelo.Peca;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê os dados iniciais dos jogadores de um arquivo CSV.
 * Repassa IOException (cláusula throws, sem try-catch interno).
 */
public class LeitorCSV {

    /**
     * Lê lista de jogadores do arquivo CSV.
     * Formato esperado: nome,cor  (ex: "Alice,BRANCA")
     *
     * Repassa IOException sem capturar.
     */
    public static List<Jogador> lerJogadores(String caminhoArquivo)
            throws IOException {

        List<Jogador> jogadores = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo));
        String linha;
        boolean primeiraLinha = true;

        while ((linha = br.readLine()) != null) {
            if (primeiraLinha) { primeiraLinha = false; continue; } // pula cabeçalho
            linha = linha.trim();
            if (linha.isEmpty()) continue;

            String[] partes = linha.split(",");
            if (partes.length >= 2) {
                String nome = partes[0].trim();
                Peca.Cor cor = Peca.Cor.valueOf(partes[1].trim().toUpperCase());
                jogadores.add(new Jogador(nome, cor));
            }
        }
        br.close();
        return jogadores;
    }
}
