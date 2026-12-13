package dev.nimmermore;

import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.Set;

/** Presentation only. Never assign the returned text to a Pokémon or registry entry. */
public final class DisplayNames {
    private DisplayNames() {}

    public static boolean astral(Pokemon pokemon) {
        return pokemon.getAspects().contains("astral") || AstralForms.isAstral(pokemon.getForm());
    }

    public static boolean unnamed(Pokemon pokemon) {
        var nickname = pokemon.getNickname();
        return nickname == null || PlainTextContents.EMPTY.equals(nickname.getContents());
    }

    public static MutableComponent automatic(Pokemon pokemon, MutableComponent base) {
        if (!astral(pokemon)) return base;
        // A rendered entity may have the synchronized aspects before the full party state.
        return format(base, pokemon.getSpecies().getName(), pokemon.getShiny() || pokemon.getAspects().contains("shiny"));
    }

    public static MutableComponent fromAspects(MutableComponent base, String fallback, Set<String> aspects) {
        return aspects.contains("astral") ? format(base, fallback, aspects.contains("shiny")) : base;
    }

    static MutableComponent format(MutableComponent base, String fallback, boolean shiny) {
        // Keep both translations unresolved for the receiving client's language.
        if (base.getContents() instanceof TranslatableContents text) {
            if (text.getKey().equals("nimmermore.name.astral") || text.getKey().equals("nimmermore.name.lucid"))
                return base;
            if (text.getFallback() == null && text.getArgs().length == 0 && base.getSiblings().isEmpty())
                base = Component.translatableWithFallback(text.getKey(), fallback).setStyle(base.getStyle());
        }
        return shiny ? Component.translatableWithFallback("nimmermore.name.lucid", "Lucid %s", base)
                     : Component.translatableWithFallback("nimmermore.name.astral", "Astral %s", base);
    }

    public static MutableComponent formLabel(boolean shiny) {
        return shiny ? Component.translatableWithFallback("nimmermore.form.lucid", "Lucid")
                     : Component.translatableWithFallback("nimmermore.form.astral", "Astral");
    }
}
