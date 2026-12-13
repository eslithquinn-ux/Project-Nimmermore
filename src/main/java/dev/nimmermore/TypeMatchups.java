package dev.nimmermore;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

/** The preview uses Mega Showdown's chart, except for Nimmermore's neutral types. */
public final class TypeMatchups {
    private TypeMatchups() {}

    public static boolean neutral(String type) {
        return "glitch".equalsIgnoreCase(type) || "soul".equalsIgnoreCase(type);
    }

    public static <T> List<T> alignMaxMoves(List<T> moves, List<Boolean> omitted) {
        if (moves.size() >= omitted.size()) return moves;
        var aligned = new ArrayList<T>(omitted.size());
        var available = moves.iterator();
        for (boolean missing : omitted) {
            aligned.add(missing || !available.hasNext() ? null : available.next());
        }
        return aligned;
    }

    public static <T> double effectiveness(String attack, List<T> types,
            Function<T, String> name, ToDoubleFunction<String> lookup) {
        if (neutral(attack)) return 1;
        double result = 1;
        for (T type : types) {
            String id = name.apply(type);
            if (neutral(id)) continue;
            double multiplier = lookup.applyAsDouble(id);
            if (multiplier < 0) return multiplier; // Unknown chart entry
            result *= multiplier;
        }
        return result;
    }
}
