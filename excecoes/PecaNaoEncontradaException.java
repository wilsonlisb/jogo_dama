package jogo.excecoes;

/**
 * Exceção lançada quando se tenta mover uma peça de uma posição
 * que está vazia no tabuleiro.
 */
public class PecaNaoEncontradaException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int linha;
    private final int coluna;

    public PecaNaoEncontradaException(int linha, int coluna) {
        super("Nenhuma peça encontrada na posição [" + linha + "," + coluna + "]");
        this.linha  = linha;
        this.coluna = coluna;
    }

    public int getLinha()  { return linha; }
    public int getColuna() { return coluna; }
}
