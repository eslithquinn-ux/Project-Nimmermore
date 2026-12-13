package dev.nimmermore;

import java.util.List;
import java.util.Map;

public final class TypeRegression {
    private static void check(double expected, String attack, Map<String, Double> chart, String... defenders) {
        double value = TypeMatchups.effectiveness(attack, List.of(defenders), s -> s, s -> chart.getOrDefault(s, -99d));
        if (value != expected) throw new AssertionError(attack + " expected " + expected + ", got " + value);
    }

    public static void main(String[] args) {
        check(1, "fighting", Map.of("steel", 2d, "fairy", 0.5), "steel", "fairy", "glitch");
        check(0, "dragon", Map.of("steel", 0.5, "fairy", 0d), "steel", "fairy", "glitch");
        check(1, "glitch", Map.of(), "steel", "fairy", "glitch");
        check(2, "fire", Map.of("steel", 2d, "fairy", 1d), "steel", "fairy", "glitch");
        check(0, "ghost", Map.of("normal", 0d, "fairy", 1d), "normal", "fairy", "soul");
        check(8, "ice", Map.of("dragon", 2d, "flying", 2d, "grass", 2d), "dragon", "flying", "grass");
        check(-99, "ice", Map.of(), "unknown", "soul");
        for (int missing = 0; missing < 4; missing++) {
            var slots = new java.util.ArrayList<>(List.of(false, false, false, false));
            slots.set(missing, true);
            var expected = new java.util.ArrayList<>(List.of("steel", "normal", "guard"));
            expected.add(missing, null);
            var aligned = TypeMatchups.alignMaxMoves(List.of("steel", "normal", "guard"), slots);
            if (!expected.equals(aligned) || TypeMatchups.alignMaxMoves(aligned, slots) != aligned)
                throw new AssertionError("Max move mapping at " + missing);
        }
        System.out.println("Type preview regression checks passed");
    }
}
