package dev.nimmermore.mixin;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.tms.TechnicalMachine;
import com.cobblemon.mod.common.api.tms.TechnicalMachineRecipe;
import com.cobblemon.mod.common.api.tms.TechnicalMachines;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.tms.obtain.DefaultObtainMethod;
import dev.nimmermore.AstralForms;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = TechnicalMachines.class, remap = false)
public abstract class TechnicalMachinesMixin {
    @ModifyVariable(method = "reload(Ljava/util/Map;)V", at = @At("HEAD"), argsOnly = true)
    private Map<ResourceLocation, TechnicalMachine> nimmermore$addAffinityTms(
        Map<ResourceLocation, TechnicalMachine> configured
    ) {
        var registry = (TechnicalMachines) (Object) this;
        registry.getTmMap().keySet().removeIf(TechnicalMachinesMixin::nimmermore$isGenerated);
        registry.getMoveToTM().values().removeIf(tm -> nimmermore$isGenerated(tm.getId()));

        var types = new HashSet<ElementalType>();
        for (var species : PokemonSpecies.getSpecies()) {
            for (var form : species.getForms()) {
                if (AstralForms.isAstral(form)) form.getTypes().forEach(types::add);
            }
        }

        var configuredMoves = new HashSet<MoveTemplate>();
        configured.values().forEach(tm -> configuredMoves.add(tm.getMoveName()));
        var entries = new LinkedHashMap<>(configured);
        var recipe = List.of(
            new TechnicalMachineRecipe(Ingredient.of(Items.AMETHYST_SHARD), 8),
            new TechnicalMachineRecipe(Ingredient.of(Items.GLOWSTONE_DUST), 3)
        );
        for (var move : Moves.INSTANCE.all()) {
            var type = move.getElementalType();
            if (types.contains(type) && !configuredMoves.contains(move)) {
                var id = ResourceLocation.fromNamespaceAndPath("nimmermore", "astral_affinity/" + move.getName());
                entries.putIfAbsent(id,
                    new TechnicalMachine(move, recipe, List.of(new DefaultObtainMethod()), type.getShowdownId()));
            }
        }
        return entries;
    }

    private static boolean nimmermore$isGenerated(ResourceLocation id) {
        return id.getNamespace().equals("nimmermore") && id.getPath().startsWith("astral_affinity/");
    }
}
