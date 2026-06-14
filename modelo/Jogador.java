package jogo.modelo;

import java.io.Serializable;

/**
 * Representa um jogador do jogo de damas.
 * Implementa Registravel para que suas informações possam ser logadas.
 */
public class Jogador implements Serializable, Registravel {

    private static final long serialVersionUID = 1L;

    private String nome;
    private Peca.Cor cor;
    private int vitorias;
    private int derrotas;

    public Jogador(String nome, Peca.Cor cor) {
        this.nome     = nome;
        this.cor      = cor;
        this.vitorias = 0;
        this.derrotas = 0;
    }

    public String getNome()    { return nome; }
    public Peca.Cor getCor()   { return cor; }
    public int getVitorias()   { return vitorias; }
    public int getDerrotas()   { return derrotas; }

    public void registrarVitoria() { vitorias++; }
    public void registrarDerrota() { derrotas++; }

    @Override
    public String gerarRegistro() {
        return "Jogador: " + nome
             + " | Cor: " + cor
             + " | Vitórias: " + vitorias
             + " | Derrotas: " + derrotas;
    }

    @Override
    public String toString() {
        return nome + " (" + cor + ")";
    }
}
