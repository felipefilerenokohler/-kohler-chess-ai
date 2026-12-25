package com.kohler.chessai.engine;

import java.util.List;
import java.util.Locale;

/** Turns Stockfish MultiPV output into concise Portuguese coaching prompts.
 * The engine remains the source of chess evaluation; this class does not invent tactics.
 */
public final class MoveCoach {
    private MoveCoach() {}

    public static String explain(List<StockfishEngine.Pv> lines) {
        if (lines == null || lines.isEmpty()) return "Não encontrei uma jogada legal.";
        StockfishEngine.Pv best = lines.get(0);
        StringBuilder out = new StringBuilder("Melhor lance: ");
        out.append(squareMove(best.uci)).append(". ");
        if (best.mate) {
            int mate = Math.abs(best.cp);
            out.append("O motor encontrou uma sequência de mate. ");
        } else {
            double score = best.cp / 100.0;
            if (score > 1.5) out.append("A avaliação favorece claramente você. ");
            else if (score > 0.35) out.append("Você está um pouco melhor. ");
            else if (score < -1.5) out.append("A posição está difícil; procure reduzir os riscos. ");
            else if (score < -0.35) out.append("O adversário tem vantagem; priorize defesa e segurança do rei. ");
            else out.append("A posição está aproximadamente equilibrada. ");
        }
        if (lines.size() > 1) {
            out.append("Alternativa: ").append(squareMove(lines.get(1).uci)).append(". ");
        }
        if (lines.size() > 2) {
            out.append("Outra opção: ").append(squareMove(lines.get(2).uci)).append(".");
        }
        return out.toString();
    }

    private static String squareMove(String uci) {
        if (uci == null || uci.length() < 4) return "lance indicado na seta";
        String s = "de " + uci.substring(0, 2) + " para " + uci.substring(2, 4);
        if (uci.length() > 4) s += ", promovendo";
        return s;
    }
}
