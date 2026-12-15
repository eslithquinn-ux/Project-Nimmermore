package dev.nimmermore;

import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import net.minecraft.network.chat.Component;

public final class DreamboundSurvival {
    private DreamboundSurvival() {}

    public static boolean matches(BattleMessage message) {
        return "-ability".equals(message.getId()) && "Dreambound".equals(message.argumentAt(1))
            && message.hasOptionalArgument("nimmersurvival");
    }

    public static Component notification(Component name) {
        return Component.translatable("nimmermore.dreambond.survival", name).withColor(0xB79BFA);
    }
}
