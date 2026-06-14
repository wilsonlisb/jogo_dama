package jogo;

import jogo.modelo.Jogador;
import jogo.modelo.Partida;
import jogo.modelo.Peca;
import jogo.persistencia.GerenciadorArquivo;
import jogo.persistencia.LeitorCSV;

import java.io.IOException;
import java.util.List;

/**
 * PROGRAMA P1 — Cria os objetos iniciais da partida a partir do arquivo CSV
 * e os salva em formato binário para uso posterior pelo P2.
 *
 * Execução: java jogo.P1
 */
public class P1 {

    public static void main(String[] args) {
        System.out.println("=== Jogo de Damas — P1: Criação de Objetos Iniciais ===\n");

        try {
            // 1. Lê jogadores do arquivo CSV
            List<Jogador> jogadores = LeitorCSV.lerJogadores("dados/jogadores.csv");

            if (jogadores.size() < 2) {
                System.err.println("Erro: o arquivo deve conter ao menos 2 jogadores.");
                return;
            }

            // Garante que temos um jogador branco e um preto
            Jogador jogadorBranco = null;
            Jogador jogadorPreto  = null;

            for (Jogador j : jogadores) {
                if (j.getCor() == Peca.Cor.BRANCA && jogadorBranco == null)
                    jogadorBranco = j;
                if (j.getCor() == Peca.Cor.PRETA && jogadorPreto == null)
                    jogadorPreto = j;
            }

            if (jogadorBranco == null || jogadorPreto == null) {
                System.err.println("Erro: é necessário um jogador BRANCA e um PRETA no CSV.");
                return;
            }

            System.out.println("Jogadores carregados:");
            System.out.println("  " + jogadorBranco);
            System.out.println("  " + jogadorPreto);

            // 2. Cria a partida (inicializa o tabuleiro automaticamente)
            Partida partida = new Partida(jogadorBranco, jogadorPreto);
            System.out.println("\nTabuleiro inicializado com configuração padrão.");
            System.out.println("Peças brancas: " + partida.getTabuleiro().contarPecas(Peca.Cor.BRANCA));
            System.out.println("Peças pretas:  " + partida.getTabuleiro().contarPecas(Peca.Cor.PRETA));

            // 3. Salva em formato binário
            GerenciadorArquivo.salvarPartida(partida);
            System.out.println("\nP1 concluído com sucesso! Execute P2 para jogar.");

        } catch (IOException e) {
            System.err.println("Erro ao ler/salvar arquivos: " + e.getMessage());
        }
    }
}
