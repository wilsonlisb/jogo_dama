package jogo.gui;

import jogo.modelo.Peca;
import jogo.modelo.PecaDama;
import jogo.modelo.Tabuleiro;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente Swing que desenha o tabuleiro de damas e suas peças.
 * Notifica o PainelPrincipal quando o jogador clica em uma casa.
 */
public class PainelTabuleiro extends JPanel {

    private static final int TAMANHO_CASA = 70;
    private static final Color COR_CASA_CLARA  = new Color(240, 217, 181);
    private static final Color COR_CASA_ESCURA = new Color(101,  67,  33);
    private static final Color COR_BRANCA      = new Color(255, 255, 240);
    private static final Color COR_PRETA       = new Color( 30,  30,  30);
    private static final Color COR_SELECIONADA = new Color( 50, 200,  50, 180);
    private static final Color COR_MOVIMENTO   = new Color(100, 200, 255, 160);
    private static final Color COR_DAMA_COROA  = new Color(255, 215,   0);

    private Tabuleiro tabuleiro;
    private int linhaSelecionada = -1;
    private int colunaSelecionada = -1;
    private List<int[]> movimentosDisponiveis = new ArrayList<>();

    private ClickListener clickListener;

    public interface ClickListener {
        void onCasaClicada(int linha, int coluna);
    }

    public PainelTabuleiro(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        setPreferredSize(new Dimension(
                Tabuleiro.TAMANHO * TAMANHO_CASA,
                Tabuleiro.TAMANHO * TAMANHO_CASA));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = e.getX() / TAMANHO_CASA;
                int lin = e.getY() / TAMANHO_CASA;
                if (tabuleiro.posicaoValida(lin, col) && clickListener != null) {
                    clickListener.onCasaClicada(lin, col);
                }
            }
        });
    }

    public void setClickListener(ClickListener l) { this.clickListener = l; }

    public void setSelecionada(int linha, int coluna) {
        this.linhaSelecionada  = linha;
        this.colunaSelecionada = coluna;
    }

    public void setMovimentosDisponiveis(List<int[]> movimentos) {
        this.movimentosDisponiveis = movimentos;
    }

    public void limparSelecao() {
        linhaSelecionada   = -1;
        colunaSelecionada  = -1;
        movimentosDisponiveis.clear();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Desenha casas
        for (int l = 0; l < Tabuleiro.TAMANHO; l++) {
            for (int c = 0; c < Tabuleiro.TAMANHO; c++) {
                int x = c * TAMANHO_CASA;
                int y = l * TAMANHO_CASA;

                // Cor base da casa
                Color corCasa = ((l + c) % 2 == 0) ? COR_CASA_CLARA : COR_CASA_ESCURA;
                g2.setColor(corCasa);
                g2.fillRect(x, y, TAMANHO_CASA, TAMANHO_CASA);

                // Destaque: casa selecionada
                if (l == linhaSelecionada && c == colunaSelecionada) {
                    g2.setColor(COR_SELECIONADA);
                    g2.fillRect(x, y, TAMANHO_CASA, TAMANHO_CASA);
                }

                // Destaque: movimentos disponíveis
                for (int[] mov : movimentosDisponiveis) {
                    if (mov[0] == l && mov[1] == c) {
                        g2.setColor(COR_MOVIMENTO);
                        g2.fillRect(x, y, TAMANHO_CASA, TAMANHO_CASA);
                        // Pontinho central
                        g2.setColor(new Color(30, 120, 200, 200));
                        g2.fillOval(x + TAMANHO_CASA/2 - 8, y + TAMANHO_CASA/2 - 8, 16, 16);
                    }
                }

                // Desenha peça
                Peca peca = tabuleiro.getPeca(l, c);
                if (peca != null) {
                    desenharPeca(g2, peca, x, y);
                }
            }
        }

        // Coordenadas do tabuleiro (a-h, 1-8)
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        for (int i = 0; i < Tabuleiro.TAMANHO; i++) {
            g2.setColor(((i % 2 == 0) ? COR_CASA_ESCURA : COR_CASA_CLARA));
            g2.drawString(String.valueOf((char)('a' + i)),
                    i * TAMANHO_CASA + TAMANHO_CASA - 14,
                    Tabuleiro.TAMANHO * TAMANHO_CASA - 4);
            g2.drawString(String.valueOf(8 - i),
                    3,
                    i * TAMANHO_CASA + 16);
        }
    }

    private void desenharPeca(Graphics2D g2, Peca peca, int x, int y) {
        int margem = 8;
        int diametro = TAMANHO_CASA - 2 * margem;

        Color corPrincipal = (peca.getCor() == Peca.Cor.BRANCA) ? COR_BRANCA : COR_PRETA;
        Color corBorda     = (peca.getCor() == Peca.Cor.BRANCA)
                ? new Color(180, 180, 160) : new Color(80, 80, 80);

        // Sombra
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillOval(x + margem + 3, y + margem + 3, diametro, diametro);

        // Corpo da peça
        g2.setColor(corPrincipal);
        g2.fillOval(x + margem, y + margem, diametro, diametro);

        // Borda
        g2.setColor(corBorda);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x + margem, y + margem, diametro, diametro);

        // Reflexo (brilho)
        g2.setColor(new Color(255, 255, 255, 60));
        g2.fillOval(x + margem + 8, y + margem + 5, diametro / 3, diametro / 4);

        // Coroa para Dama
        if (peca instanceof PecaDama) {
            g2.setColor(COR_DAMA_COROA);
            g2.setFont(new Font("Serif", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            String coroa = "♛";
            int tx = x + (TAMANHO_CASA - fm.stringWidth(coroa)) / 2;
            int ty = y + (TAMANHO_CASA + fm.getAscent() - fm.getDescent()) / 2 - 2;
            g2.drawString(coroa, tx, ty);
        }
    }
}
