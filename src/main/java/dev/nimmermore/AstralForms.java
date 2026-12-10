package dev.nimmermore;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.egg.EggGroup;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.FormData;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public final class AstralForms {
    private static final String THIRD_TYPE_PREFIX = "astral_third_type_";

    private AstralForms() {}

    public static boolean isAstral(FormData form) {
        return form.getAspects().contains("astral");
    }

    public static String configuredThirdType(FormData form) {
        if (!isAstral(form)) return "";
        return form.getLabels().stream()
            .filter(label -> label.startsWith(THIRD_TYPE_PREFIX))
            .sorted()
            .map(label -> label.substring(THIRD_TYPE_PREFIX.length()))
            .filter(type -> !type.equals("soul"))
            .findFirst()
            .orElse("");
    }

    public static Learnset withAffinity(FormData form, Learnset original) {
        var types = new LinkedHashSet<ElementalType>();
        form.getTypes().forEach(types::add);
        List<MoveTemplate> affinity = Moves.INSTANCE.all().stream()
            .filter(move -> types.contains(move.getElementalType()))
            .toList();

        var result = new Learnset();
        original.getLevelUpMoves().forEach((level, moves) ->
            result.getLevelUpMoves().put(level, new ArrayList<>(moves)));
        result.getEvolutionMoves().addAll(original.getEvolutionMoves());
        result.getFormChangeMoves().addAll(original.getFormChangeMoves());
        result.getTutorMoves().addAll(original.getTutorMoves());
        result.getLegacyMoves().addAll(original.getLegacyMoves());
        result.getSpecialMoves().addAll(original.getSpecialMoves());
        appendMoves(result.getTmMoves(), original.getTmMoves(), affinity);
        var eggGroups = form.getEggGroups();
        boolean canBreed = !eggGroups.isEmpty()
            && !eggGroups.contains(EggGroup.UNDISCOVERED) && !eggGroups.contains(EggGroup.DITTO);
        appendMoves(result.getEggMoves(), original.getEggMoves(), canBreed ? affinity : List.of());
        return result;
    }

    private static void appendMoves(List<MoveTemplate> destination, List<MoveTemplate> original,
                                    List<MoveTemplate> affinity) {
        var combined = new LinkedHashSet<>(original);
        combined.addAll(affinity);
        destination.addAll(combined);
    }
}
