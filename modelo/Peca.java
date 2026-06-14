package jogo.modelo;

import java.io.Serializable;

/**
 * Classe abstrata que representa uma peça do jogo de damas.
 * Aplica generalização/especialização: PecaNormal e PecaDama herdam desta.
 */
public abstract class Peca implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Cor { BRANCA, PRETA }

    private Cor cor;
    private int linha;
    private int coluna;

    public Peca(Cor cor, int linha, int coluna) {
        this.cor = cor;
        this.linha = linha;
        this.coluna = coluna;
    }

    // Método abstrato — obriga subclasses a definir seu tipo
    public abstract String getTipo();

    // Método abstrato — polimorfismo: cada peça sabe seus movimentos válidos
    public abstract boolean podeMoverPara(int destLinha, int destColuna, Tabuleiro tabuleiro);

    public Cor getCor() { return cor; }
    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }

    public void setPosicao(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    @Override
    public String toString() {
        return getTipo() + "(" + cor + ") em [" + linha + "," + coluna + "]";
    }
}
