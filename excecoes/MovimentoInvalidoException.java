package jogo.excecoes;

/**
 * Exceção lançada quando um movimento de peça é inválido segundo
 * as regras do jogo de damas.
 */
public class MovimentoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int oriLinha, oriColuna, destLinha, destColuna;

    public MovimentoInvalidoException(int oriLinha, int oriColuna,
                                      int destLinha, int destColuna) {
        super("Movimento inválido: [" + oriLinha + "," + oriColuna
            + "] → [" + destLinha + "," + destColuna + "]");
        this.oriLinha   = oriLinha;
        this.oriColuna  = oriColuna;
        this.destLinha  = destLinha;
        this.destColuna = destColuna;
    }

    public int getOriLinha()   { return oriLinha; }
    public int getOriColuna()  { return oriColuna; }
    public int getDestLinha()  { return destLinha; }
    public int getDestColuna() { return destColuna; }
}
