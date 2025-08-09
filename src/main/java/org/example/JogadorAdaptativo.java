package org.example;

import io.github.guisso.jankenpon.AbstractPlayer;
import io.github.guisso.jankenpon.Move;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JogadorAdaptativo extends AbstractPlayer {

    private enum FaseDaEstrategia {
        SONDAGEM,  // Fase inicial, para coletar dados do oponente.
        ANALISE,   // Fase de processar os dados e classificar o oponente.
        EXPLORACAO // Fase de usar a melhor contra-estratégia.
    }

    private enum EstrategiaDoOponente {
        DESCONHECIDA,           // Ainda não sabemos.
        ANALISE_DE_FREQUENCIA,  // Oponente que tem uma jogada favorita (viciado em Pedra, por ex).
        REATIVO                 // Oponente que joga o que ganha da nossa última jogada.
    }

    private FaseDaEstrategia faseAtual;
    private EstrategiaDoOponente estrategiaDetectada;
    private int contadorDeTurno;

    private final List<Move> historicoJogadasOponente;
    private final List<Move> historicoMinhasJogadas;

    public JogadorAdaptativo() {
        this.historicoJogadasOponente = new ArrayList<>();
        this.historicoMinhasJogadas = new ArrayList<>();
        reiniciarEstrategia();
    }

    @Override
    public String getDeveloperName() {
        return "Dijalmir Junior";
    }

    @Override
    public Move makeMyMove(Move jogadaAnteriorOponente) {
        if (jogadaAnteriorOponente == Move.NONE && contadorDeTurno > 0) {
            reiniciarEstrategia();
        }
        contadorDeTurno++;
        // Guarda a jogada do oponente para análise futura.
        if (jogadaAnteriorOponente != Move.NONE) {
            historicoJogadasOponente.add(jogadaAnteriorOponente);
        }
        Move minhaJogada;
        if (faseAtual == FaseDaEstrategia.SONDAGEM) {
            minhaJogada = fazerJogadaDeSondagem();
            if (contadorDeTurno >= 30) {
                faseAtual = FaseDaEstrategia.ANALISE;
            }
        } else if (faseAtual == FaseDaEstrategia.ANALISE) {
            analisarOponente();
            faseAtual = FaseDaEstrategia.EXPLORACAO;
            minhaJogada = explorarOponente();
        } else {
            minhaJogada = explorarOponente();
        }

        historicoMinhasJogadas.add(minhaJogada);
        return minhaJogada;
    }

    private Move fazerJogadaDeSondagem() {
        return Move.values()[(contadorDeTurno % 3)+1];
    }

    private void analisarOponente() {
        if (pareceReativo()) {
            this.estrategiaDetectada = EstrategiaDoOponente.REATIVO;
        } else {
            this.estrategiaDetectada = EstrategiaDoOponente.ANALISE_DE_FREQUENCIA;
        }
        System.out.println("Análise completa. Estratégia do oponente detectada: " + this.estrategiaDetectada);
    }

    private Move explorarOponente() {
        switch (this.estrategiaDetectada) {
            case REATIVO:
                Move minhaUltimaJogada = historicoMinhasJogadas.get(historicoMinhasJogadas.size() - 1);
                Move jogadaPrevistaOponente = oQueGanhaDe(minhaUltimaJogada);
                return oQueGanhaDe(jogadaPrevistaOponente);

            case ANALISE_DE_FREQUENCIA:
            default:
                return contraAtaquePorFrequencia();
        }
    }

    private boolean pareceReativo() {
        if (historicoMinhasJogadas.size() < 5) {
            return false;
        }
        // Verifica as últimas 5 jogadas.
        for (int i = 1; i <= 5; i++) {
            Move jogadaDoOponente = historicoJogadasOponente.get(historicoJogadasOponente.size() - i);
            Move minhaJogadaAnterior = historicoMinhasJogadas.get(historicoMinhasJogadas.size() - i);
            if (!eContraJogada(jogadaDoOponente, minhaJogadaAnterior)) {
                return false;
            }
        }
        return true;
    }
    private Move contraAtaquePorFrequencia() {
        Map<Move, Integer> contagem = new HashMap<>();
        contagem.put(Move.ROCK, 0);
        contagem.put(Move.PAPER, 0);
        contagem.put(Move.SCISSORS, 0);

        for (Move jogada : historicoJogadasOponente) {
            contagem.put(jogada, contagem.get(jogada) + 1);
        }

        // Encontra qual jogada o oponente mais usou.
        Move maisFrequente = contagem.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Move.ROCK);

        return oQueGanhaDe(maisFrequente);
    }
    private boolean eContraJogada(Move jogadaA, Move jogadaB) {
        return (jogadaA == Move.ROCK && jogadaB == Move.SCISSORS) ||
                (jogadaA == Move.PAPER && jogadaB == Move.ROCK) ||
                (jogadaA == Move.SCISSORS && jogadaB == Move.PAPER);
    }
    private Move oQueGanhaDe(Move jogada) {
        if (jogada == Move.ROCK) return Move.PAPER;
        if (jogada == Move.PAPER) return Move.SCISSORS;
        return Move.ROCK;
    }

    private void reiniciarEstrategia() {
        this.faseAtual = FaseDaEstrategia.SONDAGEM;
        this.estrategiaDetectada = EstrategiaDoOponente.DESCONHECIDA;
        this.contadorDeTurno = 0;
        this.historicoJogadasOponente.clear();
        this.historicoMinhasJogadas.clear();
    }
}