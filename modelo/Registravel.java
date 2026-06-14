package jogo.modelo;

/**
 * Interface que define o contrato para objetos cujos eventos
 * podem ser registrados em log. Implementada por Jogador e Partida.
 */
public interface Registravel {

    /**
     * Retorna uma descrição textual do estado atual do objeto,
     * adequada para ser gravada em arquivo de log.
     */
    String gerarRegistro();
}
