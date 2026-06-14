package jogo.modelo;

import jogo.excecoes.MovimentoInvalidoException;
import jogo.excecoes.PecaNaoEncontradaException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa o tabuleiro 8x8 do jogo de damas.
 * Controla posições, movimentos, capturas e promoções.
 */
public class Tabuleiro implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int TAMANHO = 8;

    // grade[linha][coluna] = peça ou null
    private Peca[][] grade;

    public Tabuleiro() {
        grade = new Peca[TAMANHO][TAMANHO];
    }

    /** Posiciona uma peça no tabuleiro. */
    public void colocarPeca(Peca peca) {
        grade[peca.getLinha()][peca.getColuna()] = peca;
    }

    /** Remove a peça da posição indicada. */
    public void removerPeca(int linha, int coluna) {
        grade[linha][coluna] = null;
    }

    /** Retorna a peça na posição, ou null. */
    public Peca getPeca(int linha, int coluna) {
        if (!posicaoValida(linha, coluna)) return null;
        return grade[linha][coluna];
    }

    /** Verifica se a casa está vazia. */
    public boolean getCasaVazia(int linha, int coluna) {
        if (!posicaoValida(linha, coluna)) return false;
        return grade[linha][coluna] == null;
    }

    /** Verifica se a posição tem peça do adversário. */
    public boolean temPecaAdversaria(int linha, int coluna, Peca.Cor corAtual) {
        Peca p = getPeca(linha, coluna);
        return p != null && p.getCor() != corAtual;
    }

    /** Valida se a posição está dentro do tabuleiro. */
    public boolean posicaoValida(int linha, int coluna) {
        return linha >= 0 && linha < TAMANHO && coluna >= 0 && coluna < TAMANHO;
    }

    /**
     * Executa o movimento de (oriLinha,oriColuna) para (destLinha,destColuna).
     * Lança exceções se o movimento for inválido.
     *
     * @throws PecaNaoEncontradaException se não houver peça na origem
     * @throws MovimentoInvalidoException se o movimento não for permitido
     */
    public Peca moverPeca(int oriLinha, int oriColuna, int destLinha, int destColuna)
            throws PecaNaoEncontradaException, MovimentoInvalidoException {

        Peca peca = getPeca(oriLinha, oriColuna);

        if (peca == null) {
            throw new PecaNaoEncontradaException(oriLinha, oriColuna);
        }

        // Chamada polimórfica: cada peça sabe se pode mover
        if (!peca.podeMoverPara(destLinha, destColuna, this)) {
            throw new MovimentoInvalidoException(oriLinha, oriColuna, destLinha, destColuna);
        }

        // Remove peça capturada (se houver)
        Peca capturada = verificarCaptura(peca, destLinha, destColuna);

        // Realiza o movimento
        grade[oriLinha][oriColuna] = null;
        peca.setPosicao(destLinha, destColuna);
        grade[destLinha][destColuna] = peca;

        // Verifica promoção a Dama
        verificarPromocao(destLinha, destColuna);

        return capturada;
    }

    /** Verifica e remove peça capturada no meio do salto. */
    private Peca verificarCaptura(Peca peca, int destLinha, int destColuna) {
        int difL = Math.abs(destLinha - peca.getLinha());
        // Só há captura quando o salto é de 2 casas (Normal) ou mais (Dama)
        if (difL >= 2) {
            int stepL = Integer.signum(destLinha - peca.getLinha());
            int stepC = Integer.signum(destColuna - peca.getColuna());
            int l = peca.getLinha() + stepL;
            int c = peca.getColuna() + stepC;
            while (l != destLinha || c != destColuna) {
                if (!getCasaVazia(l, c)) {
                    Peca capturada = grade[l][c];
                    grade[l][c] = null;
                    return capturada;
                }
                l += stepL;
                c += stepC;
            }
        }
        return null;
    }

    /** Promove peça normal que chegou à última linha. */
    private void verificarPromocao(int linha, int coluna) {
        Peca p = grade[linha][coluna];
        if (p instanceof PecaNormal) {
            boolean promoveBranca = (p.getCor() == Peca.Cor.BRANCA && linha == 0);
            boolean promovePreta  = (p.getCor() == Peca.Cor.PRETA  && linha == TAMANHO - 1);
            if (promoveBranca || promovePreta) {
                grade[linha][coluna] = new PecaDama(p.getCor(), linha, coluna);
            }
        }
    }

    /** Conta peças de determinada cor ainda no tabuleiro. */
    public int contarPecas(Peca.Cor cor) {
        int count = 0;
        for (int l = 0; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++)
                if (grade[l][c] != null && grade[l][c].getCor() == cor) count++;
        return count;
    }

    /** Retorna lista de todas as peças de uma cor. */
    public List<Peca> getPecas(Peca.Cor cor) {
        List<Peca> lista = new ArrayList<>();
        for (int l = 0; l < TAMANHO; l++)
            for (int c = 0; c < TAMANHO; c++)
                if (grade[l][c] != null && grade[l][c].getCor() == cor)
                    lista.add(grade[l][c]);
        return lista;
    }

    /** Verifica se o jogador da cor indicada tem algum movimento possível. */
    public boolean temMovimentoDisponivel(Peca.Cor cor) {
        for (Peca p : getPecas(cor)) {
            for (int l = 0; l < TAMANHO; l++) {
                for (int c = 0; c < TAMANHO; c++) {
                    if (p.podeMoverPara(l, c, this)) return true;
                }
            }
        }
        return false;
    }

    /** Inicializa o tabuleiro com a configuração padrão do jogo de damas. */
    public void inicializar() {
        grade = new Peca[TAMANHO][TAMANHO];
        // Peças pretas nas 3 primeiras linhas (casas escuras)
        for (int l = 0; l < 3; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                if ((l + c) % 2 == 1) {
                    colocarPeca(new PecaNormal(Peca.Cor.PRETA, l, c));
                }
            }
        }
        // Peças brancas nas 3 últimas linhas (casas escuras)
        for (int l = 5; l < TAMANHO; l++) {
            for (int c = 0; c < TAMANHO; c++) {
                if ((l + c) % 2 == 1) {
                    colocarPeca(new PecaNormal(Peca.Cor.BRANCA, l, c));
                }
            }
        }
    }
}
