package jogo;

import jogo.gui.JanelaPrincipal;
import jogo.modelo.Partida;
import jogo.persistencia.GerenciadorArquivo;

import javax.swing.*;

/**
 * PROGRAMA P2 — Restaura a partida salva pelo P1 e inicia o jogo com GUI.
 *
 * Execução: java jogo.P2
 */
public class P2 {

    public static void main(String[] args) {
        System.out.println("=== Jogo de Damas — P2: Iniciando Interface Gráfica ===\n");

        try {
            // Tenta carregar a partida salva pelo P1
            if (!GerenciadorArquivo.existeArquivoSalvo()) {
                JOptionPane.showMessageDialog(null,
                        "Arquivo de partida não encontrado!\nExecute P1 primeiro para criar os objetos iniciais.",
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Partida partida = GerenciadorArquivo.carregarPartida();
            System.out.println("Partida carregada com sucesso!");
            System.out.println("Jogadores: "
                    + partida.getJogadorBranco().getNome()
                    + " vs " + partida.getJogadorPreto().getNome());

            // Usa look-and-feel do sistema
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Inicia GUI na Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                JanelaPrincipal janela = new JanelaPrincipal(partida);
                janela.setVisible(true);
            });

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro de compatibilidade ao carregar a partida: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao iniciar o jogo: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
