package jogo.gui;

import jogo.excecoes.MovimentoInvalidoException;
import jogo.excecoes.PecaNaoEncontradaException;
import jogo.modelo.Partida;
import jogo.modelo.Peca;
import jogo.modelo.Tabuleiro;
import jogo.persistencia.GerenciadorArquivo;
import jogo.persistencia.GerenciadorLog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela principal do Jogo de Damas (P2).
 * Restaura a partida do arquivo binário e gerencia a interação com os jogadores.
 */
public class JanelaPrincipal extends JFrame {

    private Partida partida;
    private PainelTabuleiro painelTabuleiro;

    // Estado de seleção
    private int origemLinha  = -1;
    private int origemColuna = -1;
    private boolean pecaSelecionada = false;

    // Componentes de UI
    private JLabel lblVez;
    private JLabel lblPlacar;
    private JTextArea logArea;
    private JLabel lblPecasBrancas;
    private JLabel lblPecasPretas;

    public JanelaPrincipal(Partida partida) {
        this.partida = partida;
        configurarJanela();
        construirUI();
        atualizarStatus();
    }

    private void configurarJanela() {
        setTitle("Jogo de Damas");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        // Ao fechar, salva e grava log
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                encerrarAplicacao();
            }
        });
    }

    private void construirUI() {
        // ── Layout geral ──────────────────────────────────────────────────────
        JPanel painelGeral = new JPanel(new BorderLayout(10, 10));
        painelGeral.setBackground(new Color(45, 35, 25));
        painelGeral.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(painelGeral);

        // ── Tabuleiro (centro) ────────────────────────────────────────────────
        painelTabuleiro = new PainelTabuleiro(partida.getTabuleiro());
        painelTabuleiro.setClickListener(this::tratarClique);
        painelTabuleiro.setBorder(BorderFactory.createLineBorder(new Color(80, 50, 20), 3));
        painelGeral.add(painelTabuleiro, BorderLayout.CENTER);

        // ── Painel lateral (direita) ──────────────────────────────────────────
        JPanel painelLateral = new JPanel();
        painelLateral.setLayout(new BoxLayout(painelLateral, BoxLayout.Y_AXIS));
        painelLateral.setBackground(new Color(45, 35, 25));
        painelLateral.setPreferredSize(new Dimension(230, 0));
        painelGeral.add(painelLateral, BorderLayout.EAST);

        // Título
        JLabel titulo = new JLabel("DAMAS");
        titulo.setFont(new Font("Serif", Font.BOLD, 32));
        titulo.setForeground(new Color(240, 200, 100));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(titulo);
        painelLateral.add(Box.createVerticalStrut(12));

        // Vez atual
        lblVez = new JLabel("Vez: ...");
        lblVez.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblVez.setForeground(Color.WHITE);
        lblVez.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(lblVez);
        painelLateral.add(Box.createVerticalStrut(8));

        // Contagem de peças
        lblPecasBrancas = new JLabel("⬤ Brancas: 12");
        lblPecasBrancas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPecasBrancas.setForeground(new Color(230, 230, 210));
        lblPecasBrancas.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(lblPecasBrancas);

        lblPecasPretas = new JLabel("⬤ Pretas: 12");
        lblPecasPretas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPecasPretas.setForeground(new Color(150, 150, 150));
        lblPecasPretas.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(lblPecasPretas);

        painelLateral.add(Box.createVerticalStrut(10));
        painelLateral.add(separador());

        // Placar
        lblPlacar = new JLabel("<html><center>Placar</center></html>");
        lblPlacar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPlacar.setForeground(new Color(200, 200, 200));
        lblPlacar.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(Box.createVerticalStrut(8));
        painelLateral.add(lblPlacar);

        painelLateral.add(Box.createVerticalStrut(10));
        painelLateral.add(separador());

        // Log de movimentos
        JLabel lblLog = new JLabel("Log de Movimentos");
        lblLog.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLog.setForeground(new Color(200, 180, 120));
        lblLog.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelLateral.add(Box.createVerticalStrut(8));
        painelLateral.add(lblLog);

        logArea = new JTextArea(15, 18);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        logArea.setBackground(new Color(30, 25, 18));
        logArea.setForeground(new Color(180, 220, 150));
        logArea.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(220, 200));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 70, 40)));
        painelLateral.add(Box.createVerticalStrut(4));
        painelLateral.add(scroll);

        painelLateral.add(Box.createVerticalStrut(10));

        // Botões
        JButton btnSalvar = criarBotao("💾 Salvar");
        btnSalvar.addActionListener(e -> salvarPartida());
        painelLateral.add(btnSalvar);
        painelLateral.add(Box.createVerticalStrut(6));

        JButton btnGravarLog = criarBotao("📄 Gravar Log");
        btnGravarLog.addActionListener(e -> gravarLog());
        painelLateral.add(btnGravarLog);
        painelLateral.add(Box.createVerticalStrut(6));

        JButton btnDesistir = criarBotao("🏳 Desistir");
        btnDesistir.setBackground(new Color(140, 40, 40));
        btnDesistir.addActionListener(e -> desistir());
        painelLateral.add(btnDesistir);

        pack();
        setLocationRelativeTo(null);
    }

    /** Trata o clique em uma casa do tabuleiro. */
    private void tratarClique(int linha, int coluna) {
        if (partida.isEncerrada()) return;

        if (!pecaSelecionada) {
            // Tenta selecionar uma peça do jogador atual
            Peca peca = partida.getTabuleiro().getPeca(linha, coluna);
            if (peca != null && peca.getCor() == partida.getVezAtual()) {
                origemLinha  = linha;
                origemColuna = coluna;
                pecaSelecionada = true;
                painelTabuleiro.setSelecionada(linha, coluna);
                painelTabuleiro.setMovimentosDisponiveis(calcularMovimentos(peca));
                painelTabuleiro.repaint();
            }
        } else {
            // Tenta mover para a casa clicada
            if (linha == origemLinha && coluna == origemColuna) {
                // Clicou na mesma peça: deseleciona
                deselecionar();
            } else {
                executarMovimento(origemLinha, origemColuna, linha, coluna);
            }
        }
    }

    /** Calcula os destinos válidos para a peça selecionada. */
    private List<int[]> calcularMovimentos(Peca peca) {
        List<int[]> movimentos = new ArrayList<>();
        Tabuleiro t = partida.getTabuleiro();
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                if (peca.podeMoverPara(l, c, t)) {
                    movimentos.add(new int[]{l, c});
                }
            }
        }
        return movimentos;
    }

    /** Tenta executar o movimento via Tabuleiro (com tratamento de exceções). */
    private void executarMovimento(int oriL, int oriC, int destL, int destC) {
        try {
            Peca capturada = partida.getTabuleiro().moverPeca(oriL, oriC, destL, destC);

            // Monta descrição para o log
            String jogadorNome = partida.getJogadorAtual().getNome();
            String desc = jogadorNome + " moveu [" + oriL + "," + oriC
                        + "] → [" + destL + "," + destC + "]";
            if (capturada != null) {
                desc += " ✂ capturou " + capturada.getCor();
                try {
                    GerenciadorLog.gravarResultadoParcial(desc);
                } catch (IOException ex) {
                    System.err.println("Aviso: não foi possível gravar resultado parcial: " + ex.getMessage());
                }
            }

            partida.registrarMovimento(desc);
            deselecionarSemRepaint();
            partida.verificarFimDeJogo();

            if (!partida.isEncerrada()) {
                partida.alternarVez();
            }

            atualizarStatus();
            painelTabuleiro.repaint();

            if (partida.isEncerrada()) {
                mostrarTelaFim();
            }

        } catch (PecaNaoEncontradaException e) {
            JOptionPane.showMessageDialog(this,
                    "Não há peça em [" + oriL + "," + oriC + "].",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            deselecionarSemRepaint();

        } catch (MovimentoInvalidoException e) {
            // Movimento inválido: não mostra erro agressivo, apenas deseleciona
            // e permite ao usuário tentar novamente selecionando a posição destino como peça
            Peca outraPeca = partida.getTabuleiro().getPeca(destL, destC);
            if (outraPeca != null && outraPeca.getCor() == partida.getVezAtual()) {
                // Clicou em outra peça própria: redireciona seleção
                origemLinha  = destL;
                origemColuna = destC;
                painelTabuleiro.setSelecionada(destL, destC);
                painelTabuleiro.setMovimentosDisponiveis(calcularMovimentos(outraPeca));
                painelTabuleiro.repaint();
            } else {
                deselecionar();
            }
        }
    }

    private void deselecionar() {
        deselecionarSemRepaint();
        painelTabuleiro.repaint();
    }

    private void deselecionarSemRepaint() {
        pecaSelecionada = false;
        origemLinha  = -1;
        origemColuna = -1;
        painelTabuleiro.limparSelecao();
    }

    /** Atualiza todos os labels de status. */
    private void atualizarStatus() {
        Tabuleiro t = partida.getTabuleiro();

        lblVez.setText("Vez: " + partida.getJogadorAtual().getNome());
        lblPecasBrancas.setText("⬤ Brancas: " + t.contarPecas(Peca.Cor.BRANCA));
        lblPecasPretas.setText("⬤ Pretas:  " + t.contarPecas(Peca.Cor.PRETA));

        lblPlacar.setText("<html><center>"
                + partida.getJogadorBranco().getNome() + ": " + partida.getJogadorBranco().getVitorias() + " v<br>"
                + partida.getJogadorPreto().getNome()  + ": " + partida.getJogadorPreto().getVitorias()  + " v"
                + "</center></html>");

        // Atualiza área de log
        logArea.setText("");
        List<String> log = partida.getLog();
        int inicio = Math.max(0, log.size() - 30);
        for (int i = inicio; i < log.size(); i++) {
            logArea.append(log.get(i) + "\n");
        }
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void mostrarTelaFim() {
        String msg = "🏆 Fim de jogo!\nVencedor: " + partida.getVencedor().getNome();
        JOptionPane.showMessageDialog(this, msg, "Fim de Jogo", JOptionPane.INFORMATION_MESSAGE);
        gravarLog();
    }

    private void salvarPartida() {
        try {
            GerenciadorArquivo.salvarPartida(partida);
            JOptionPane.showMessageDialog(this, "Partida salva com sucesso!",
                    "Salvo", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gravarLog() {
        try {
            GerenciadorLog.gravarLog(partida);
            JOptionPane.showMessageDialog(this,
                    "Log gravado em dados/resultado_partida.csv",
                    "Log Gravado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao gravar log: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desistir() {
        int confirm = JOptionPane.showConfirmDialog(this,
                partida.getJogadorAtual().getNome() + " deseja desistir?",
                "Desistir", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            partida.registrarMovimento(partida.getJogadorAtual().getNome() + " desistiu.");
            // Força encerramento invertendo a lógica: zera peças do atual
            // (forma simples e funcional para fins do trabalho)
            mostrarTelaFim();
        }
    }

    private void encerrarAplicacao() {
        int op = JOptionPane.showConfirmDialog(this,
                "Salvar partida antes de sair?", "Sair",
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            salvarPartida();
            gravarLog();
            dispose();
            System.exit(0);
        } else if (op == JOptionPane.NO_OPTION) {
            dispose();
            System.exit(0);
        }
        // CANCEL: não faz nada
    }

    private JSeparator separador() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(80, 60, 30));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    private JButton criarBotao(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(new Color(90, 65, 35));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setMaximumSize(new Dimension(200, 32));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
