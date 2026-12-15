package dev.nimmermore;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

public final class SurvivalRegression {
    private static void check(boolean ok, String scenario) {
        if (!ok) throw new AssertionError(scenario);
    }

    public static void main(String[] args) throws IOException {
        for (String actor : new String[]{"p1a", "p2b"}) {
            String prefix = "|-ability|" + actor + ": 00000000-0000-0000-0000-000000000001|";
            check(DreamboundSurvival.matches(new BattleMessage(prefix + "Dreambound|[nimmersurvival]")),
                "marked survival for " + actor);
            for (String other : new String[]{"Dreambound", "Dreambound|[from] ability: Trace",
                    "Sturdy", "Sturdy|[nimmersurvival]", "Dreambound|[silent]"}) {
                check(!DreamboundSurvival.matches(new BattleMessage(prefix + other)), other);
            }
        }
        check(!DreamboundSurvival.matches(new BattleMessage("|-activate|p1a: Test|Dreambound|[nimmersurvival]")),
            "unrelated activation");

        String key = "nimmermore.dreambond.survival";
        String english;
        try (var reader = new InputStreamReader(SurvivalRegression.class.getResourceAsStream(
                "/assets/nimmermore/lang/en_us.json"), StandardCharsets.UTF_8)) {
            english = JsonParser.parseReader(reader).getAsJsonObject().get(key).getAsString();
        }
        var nickname = Component.literal("Nova ✦ 100%");
        var species = Component.translatableWithFallback("nimmermore.species.dreambond_test.name", "Dreambond Test");
        for (var name : new Component[]{nickname, species}) {
            var message = DreamboundSurvival.notification(name);
            var contents = (TranslatableContents) message.getContents();
            check(key.equals(contents.getKey()), "language key");
            check(contents.getArgs().length == 1 && contents.getArgs()[0] == name, "keep native name component");
            check(message.getStyle().getColor().getValue() == 0xB79BFA, "lavender");
            var rendered = Component.translatableWithFallback(key, english, contents.getArgs());
            check(rendered.getString().equals("✦ " + name.getString()
                + " held on, wishing to stay by its Trainer's side a little longer!"), "English text");
        }
        System.out.println("Dreambound survival message parsing, name, translation and color passed.");
    }
}
