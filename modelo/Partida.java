package jogo.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa uma partida completa de damas entre dois jogadores.
 * Implementa Registravel para gerar log dos eventos.
 */
public class Partida implements Serializable, Registravel {

    private static final long serialVersionUID = 1L;

    private Jogador jogadorBranco;
    private Jogador jogadorPreto;
    private Tabuleiro tabuleiro;
    private Peca.Cor vezAtual;
    private List<String> logMovimentos;
    private boolean encerrada;
    private Jogador vencedor;
    private LocalDateTime dataInicio;

    public Partida(Jogador jogadorBranco, Jogador jogadorPreto) {
        this.jogadorBranco  = jogadorBranco;
        this.jogadorPreto   = jogadorPreto;
        this.tabuleiro      = new Tabuleiro();
        this.vezAtual       = Peca.Cor.BRANCA; // brancas começam
        this.logMovimentos  = new ArrayList<>();
        this.encerrada      = false;
        this.vencedor       = null;
        this.dataInicio     = LocalDateTime.now();
        tabuleiro.inicializar();
    }

    public Jogador getJogadorAtual() {
        return vezAtual == Peca.Cor.BRANCA ? jogadorBranco : jogadorPreto;
    }

    public Tabuleiro getTabuleiro()   { return tabuleiro; }
    public Peca.Cor getVezAtual()     { return vezAtual; }
    public List<String> getLog()      { return logMovimentos; }
    public boolean isEncerrada()      { return encerrada; }
    public Jogador getVencedor()      { return vencedor; }
    public Jogador getJogadorBranco() { return jogadorBranco; }
    public Jogador getJogadorPreto()  { return jogadorPreto; }

    /** Registra um movimento no log com timestamp. */
    public void registrarMovimento(String descricao) {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        logMovimentos.add("[" + ts + "] " + descricao);
    }

    /** Passa a vez para o próximo jogador. */
    public void alternarVez() {
        vezAtual = (vezAtual == Peca.Cor.BRANCA) ? Peca.Cor.PRETA : Peca.Cor.BRANCA;
    }

    /** Verifica se a partida terminou e define o vencedor. */
    public void verificarFimDeJogo() {
        if (tabuleiro.contarPecas(Peca.Cor.BRANCA) == 0
                || !tabuleiro.temMovimentoDisponivel(Peca.Cor.BRANCA)) {
            encerrada = true;
            vencedor  = jogadorPreto;
            jogadorPreto.registrarVitoria();
            jogadorBranco.registrarDerrota();
            registrarMovimento("FIM DE JOGO — Vencedor: " + vencedor.getNome());

        } else if (tabuleiro.contarPecas(Peca.Cor.PRETA) == 0
                || !tabuleiro.temMovimentoDisponivel(Peca.Cor.PRETA)) {
            encerrada = true;
            vencedor  = jogadorBranco;
            jogadorBranco.registrarVitoria();
            jogadorPreto.registrarDerrota();
            registrarMovimento("FIM DE JOGO — Vencedor: " + vencedor.getNome());
        }
    }

    @Override
    public String gerarRegistro() {
        return "=== PARTIDA ===\n"
             + "Data início: " + dataInicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n"
             + jogadorBranco.gerarRegistro() + "\n"
             + jogadorPreto.gerarRegistro()  + "\n"
             + "Situação: " + (encerrada
                    ? "Encerrada — Vencedor: " + vencedor.getNome()
                    : "Em andamento") + "\n"
             + "Total de movimentos: " + logMovimentos.size();
    }
}
