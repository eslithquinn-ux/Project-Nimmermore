package dev.nimmermore;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.HashSet;
import java.util.function.Consumer;

public final class Dreambond {
    private static final String ASPECT = "nimmermore-dreambound";
    private static final String TEST = "nimmermore:dreambond_test";
    private Dreambond() {}
    public static void init() {
        CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.LOWEST,
            (Consumer<BattleStartedEvent.Pre>) Dreambond::beforeBattle);
    }
    // Explicit allowlist. Add future species/form pairs here; never match ordinary species alone.
    private static boolean eligible(Pokemon p) {
        return TEST.equals(p.getSpecies().getResourceIdentifier().toString())
            && p.getSpecies().getForms().stream().anyMatch(f -> f.getAspects().contains(ASPECT));
    }
    private static boolean awakened(Pokemon p) { return p.getForcedAspects().contains(ASPECT); }
    private static void set(Pokemon p, boolean on) {
        if (!eligible(p) || awakened(p) == on) return;
        var aspects = new HashSet<>(p.getForcedAspects());
        if (on) aspects.add(ASPECT); else aspects.remove(ASPECT);
        p.setForcedAspects(aspects);
    }
    private static void beforeBattle(BattleStartedEvent.Pre event) {
        if (event.isCanceled()) return;
        for (var actor : event.getBattle().getActors()) {
            if (event.getBattle().getPlayers().stream().noneMatch(p -> p.getUUID().equals(actor.getUuid()))) continue;
            for (var member : actor.getPokemonList()) {
                var original = member.getOriginalPokemon();
                if (!eligible(original) || !actor.getUuid().equals(original.getOwnerUUID()) || original.getFriendship() < 255 || original.getCurrentHealth() <= 0) continue;
                set(original, true);
                set(member.getEffectedPokemon(), true);
            }
        }
    }
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dreambond")
            .then(Commands.argument("slot", IntegerArgumentType.integer(1,6))
                .executes(ctx -> toggle(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx,"slot")))));
    }
    private static int toggle(ServerPlayer player, int slot) {
        if (BattleRegistry.getBattleByParticipatingPlayer(player) != null) return message(player,"Cannot toggle Dreambond during battle.",0);
        var p = Cobblemon.INSTANCE.getStorage().getParty(player).get(slot-1);
        if (p == null || !eligible(p) || !player.getUUID().equals(p.getOwnerUUID())) return message(player,"This Pokemon is not eligible for Dreambond.",0);
        if (awakened(p)) { set(p,false); return message(player,"Dreambond reverted.",1); }
        if (p.getFriendship() < 255) return message(player,"Dreambond requires 255 friendship. Current: " + p.getFriendship(),0);
        if (p.getCurrentHealth() <= 0) return message(player,"This Pokemon has fainted.",0);
        set(p,true);
        return message(player,"Dreambond awakened!",1);
    }
    private static int message(ServerPlayer player,String text,int result) { player.sendSystemMessage(Component.literal(text)); return result; }
}
