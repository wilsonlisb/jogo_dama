package jogo.modelo;

/**
 * Peça Dama: move-se em qualquer direção diagonal, qualquer número de casas.
 * Criada quando uma PecaNormal chega à última linha adversária.
 */
public class PecaDama extends Peca {

    private static final long serialVersionUID = 1L;

    public PecaDama(Cor cor, int linha, int coluna) {
        super(cor, linha, coluna);
    }

    @Override
    public String getTipo() {
        return "Dama";
    }

    /**
     * Dama pode mover qualquer número de casas em diagonal (qualquer direção).
     * Verifica se o caminho está livre, ou se há exatamente uma peça adversária
     * seguida de casas livres (captura).
     */
    @Override
    public boolean podeMoverPara(int destLinha, int destColuna, Tabuleiro tabuleiro) {
        int difLinha   = destLinha - getLinha();
        int difColuna  = destColuna - getColuna();

        // Deve ser diagonal
        if (Math.abs(difLinha) != Math.abs(difColuna) || difLinha == 0) return false;

        int stepL = Integer.signum(difLinha);
        int stepC = Integer.signum(difColuna);

        int l = getLinha()   + stepL;
        int c = getColuna()  + stepC;
        int adversariasEncontradas = 0;

        while (l != destLinha || c != destColuna) {
            if (!tabuleiro.getCasaVazia(l, c)) {
                if (tabuleiro.temPecaAdversaria(l, c, getCor())) {
                    adversariasEncontradas++;
                    if (adversariasEncontradas > 1) return false; // bloqueada
                } else {
                    return false; // peça própria no caminho
                }
            }
            l += stepL;
            c += stepC;
        }

        // Destino deve estar vazio
        return tabuleiro.getCasaVazia(destLinha, destColuna);
    }
}
