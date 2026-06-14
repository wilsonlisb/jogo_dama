package jogo.modelo;

/**
 * Peça normal do jogo de damas. Move-se apenas para frente (diagonalmente).
 * Ao chegar na última linha, deve ser promovida a PecaDama.
 */
public class PecaNormal extends Peca {

    private static final long serialVersionUID = 1L;

    public PecaNormal(Cor cor, int linha, int coluna) {
        super(cor, linha, coluna);
    }

    @Override
    public String getTipo() {
        return "Normal";
    }

    /**
     * Peça normal só move para frente (brancas sobem = linha decresce,
     * pretas descem = linha cresce), em diagonal, 1 casa.
     * Capturas (saltos) são verificadas separadamente no Tabuleiro.
     */
    @Override
    public boolean podeMoverPara(int destLinha, int destColuna, Tabuleiro tabuleiro) {
        int difLinha = destLinha - getLinha();
        int difColuna = Math.abs(destColuna - getColuna());

        // Movimento simples: 1 casa diagonal para frente
        if (difColuna == 1) {
            if (getCor() == Cor.BRANCA && difLinha == -1) {
                return tabuleiro.getCasaVazia(destLinha, destColuna);
            }
            if (getCor() == Cor.PRETA && difLinha == 1) {
                return tabuleiro.getCasaVazia(destLinha, destColuna);
            }
        }

        // Captura: 2 casas diagonal para frente
        if (difColuna == 2) {
            int meiLinha  = (getLinha() + destLinha) / 2;
            int meiColuna = (getColuna() + destColuna) / 2;
            if (getCor() == Cor.BRANCA && difLinha == -2) {
                return tabuleiro.temPecaAdversaria(meiLinha, meiColuna, getCor())
                        && tabuleiro.getCasaVazia(destLinha, destColuna);
            }
            if (getCor() == Cor.PRETA && difLinha == 2) {
                return tabuleiro.temPecaAdversaria(meiLinha, meiColuna, getCor())
                        && tabuleiro.getCasaVazia(destLinha, destColuna);
            }
        }

        return false;
    }
}
