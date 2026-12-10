package dev.nimmermore;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.api.types.ElementalTypes;
import java.util.ArrayList;
import java.util.List;

public final class SoulbondTypes {
    private SoulbondTypes() {}
    public static boolean eligible(Species species) {
        return species != null && "nimmermore".equals(species.getResourceIdentifier().getNamespace())
            && species.getLabels().contains("soulbond");
    }
    public static Iterable<ElementalType> append(Species species, Iterable<ElementalType> original) {
        if (!eligible(species)) return original;
        ElementalType soul = ElementalTypes.get("soul");
        if (soul == null) return original;
        List<ElementalType> result = new ArrayList<>();
        for (ElementalType type : original) if (type != soul) result.add(type);
        result.add(soul);
        return List.copyOf(result);
    }
}
