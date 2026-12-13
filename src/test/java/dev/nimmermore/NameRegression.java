package dev.nimmermore;

import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Real Minecraft components. The game-level checklist covers Cobblemon's nickname branch. */
public final class NameRegression {
    private static void check(boolean ok, String scenario) {
        if (!ok) throw new AssertionError(scenario);
    }

    public static void main(String[] args) {
        var base = Component.translatable("example.species.name");
        for (String species : new String[]{"Jirachi", "Absol", "New Species"}) {
            for (var aspects : java.util.List.of(Set.<String>of(), Set.of("shiny"), Set.of("mega", "shiny"),
                    Set.of("nimmermore-dreambound"), Set.of("nonastral"))) {
                check(DisplayNames.fromAspects(base, species, aspects) == base, "standard " + aspects);
            }
            var astral = DisplayNames.fromAspects(base, species, Set.of("astral"));
            var lucid = DisplayNames.fromAspects(base, species, Set.of("astral", "shiny", "mega"));
            check(astral.getString().equals("Astral " + species), "missing translation fallback");
            check(lucid.getString().equals("Lucid " + species), "shiny fallback");
            check(DisplayNames.format(astral, species, false) == astral, "duplicate prefix");
            var text = (TranslatableContents) lucid.getContents();
            check(text.getKey().equals("nimmermore.name.lucid"), "format key");
            var nested = (Component) text.getArgs()[0];
            check(((TranslatableContents) nested.getContents()).getKey().equals("example.species.name"),
                "client translation key preserved");
            check(base.getString().equals("example.species.name"), "original component unchanged");
        }
        check(DisplayNames.formLabel(false).getString().equals("Astral"), "dex normal");
        check(DisplayNames.formLabel(true).getString().equals("Lucid"), "dex shiny");
        System.out.println("Name components passed for standard, shiny, Astral, Lucid, transformations and fallback.");
    }
}
