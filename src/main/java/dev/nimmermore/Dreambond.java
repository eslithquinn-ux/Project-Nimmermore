package dev.nimmermore;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleFaintedEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonFaintedEvent;
import com.cobblemon.mod.common.api.events.pokemon.FriendshipUpdatedEvent;
import com.cobblemon.mod.common.api.events.pokemon.TradeEvent;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.HashSet;
import java.util.List;
import java.util.WeakHashMap;
import kotlin.Unit;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.client.effect.SpawnSnowstormEntityParticlePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Consumer;

public final class Dreambond {
    private static final String ASPECT = "nimmermore-dreambound";
    private static final String TEST = "nimmermore:dreambond_test";
    // Match Mega Showdown 1.4's mega_evolution effect timing.
    private static final float AWAKEN_FORM_SECONDS = 6.3f;
    private static final float AWAKEN_CRY_SECONDS = 7.9f;
    private static final WeakHashMap<Pokemon, Long> animationUntil = new WeakHashMap<>();
    private static final java.util.Set<java.util.UUID> tradeResets = new HashSet<>();
    private Dreambond() {}
    private static void awakeningEffect(PokemonEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        var id = ResourceLocation.fromNamespaceAndPath("cobblemon", "nimmermore_dreambond");
        new SpawnSnowstormEntityParticlePacket(id, entity.getId(), List.of("root"), null, List.of())
            .sendToPlayersAround(entity.getX(), entity.getY(), entity.getZ(), 64.0, level.dimension(), player -> false);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("mega_showdown", "mega")),
            SoundSource.NEUTRAL, 0.3f, 0.55f);
    }
    private static void reversionEffect(PokemonEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight()/2,
            entity.getZ(), 35, 0.4, 0.4, 0.4, 0.06);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.0f, 1.0f);
    }
    public static void init() {
        CobblemonEvents.TRADE_EVENT_POST.subscribe(Priority.LOWEST,
            (Consumer<TradeEvent.Post>) Dreambond::afterTrade);
        CobblemonEvents.FRIENDSHIP_UPDATED.subscribe(Priority.LOWEST,
            (Consumer<FriendshipUpdatedEvent>) Dreambond::lockFriendship);
        CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.LOWEST,
            (Consumer<BattleStartedEvent.Pre>) Dreambond::beforeBattle);
        CobblemonEvents.POKEMON_FAINTED.subscribe(Priority.LOWEST,
            (Consumer<PokemonFaintedEvent>) event -> revertFainted(event.getPokemon(), true));
        CobblemonEvents.BATTLE_FAINTED.subscribe(Priority.LOWEST,
            (Consumer<BattleFaintedEvent>) Dreambond::battleFainted);
    }
    // Nimmermore species are owned by this namespace. Regional variants of
    // canonical species must be explicitly registered as species/aspect pairs.
    private static final java.util.Map<String, String> ASTRAL_FRIENDSHIP_FORMS = java.util.Map.of();
    private static boolean friendshipEligible(Pokemon p) {
        var id = p.getSpecies().getResourceIdentifier();
        if ("nimmermore".equals(id.getNamespace())) return true;
        var aspect = ASTRAL_FRIENDSHIP_FORMS.get(id.toString());
        return aspect != null && p.getAspects().contains(aspect);
    }
    private static void lockFriendship(FriendshipUpdatedEvent event) {
        var p = event.getPokemon();
        if (tradeResets.contains(p.getUuid())) {
            event.setNewFriendship(0);
            return;
        }
        if (friendshipEligible(p) && p.getFriendship() >= 255 && event.getNewFriendship() < 255)
            event.setNewFriendship(255);
    }
    private static void afterTrade(TradeEvent.Post event) {
        resetTradedPokemon(event.getTradeParticipant1Pokemon());
        resetTradedPokemon(event.getTradeParticipant2Pokemon());
    }
    private static void resetTradedPokemon(Pokemon p) {
        if (!friendshipEligible(p)) return;
        tradeResets.add(p.getUuid());
        try {
            animationUntil.remove(p);
            if (awakened(p)) set(p, false);
            p.setOriginalTrainerFriendship$common(null);
            p.setFriendship(0, true);
        } finally {
            tradeResets.remove(p.getUuid());
        }
    }
    // Explicit allowlist. Add future species/form pairs here; never match ordinary species alone.
    static boolean eligible(Pokemon p) {
        return TEST.equals(p.getSpecies().getResourceIdentifier().toString())
            && p.getSpecies().getForms().stream().anyMatch(f -> f.getAspects().contains(ASPECT));
    }
    static boolean awakened(Pokemon p) { return p.getForcedAspects().contains(ASPECT); }
    private static void set(Pokemon p, boolean on) {
        if (!eligible(p) || awakened(p) == on) return;
        var data = p.getPersistentData();
        var template = com.cobblemon.mod.common.api.abilities.Abilities.get("dreambound");
        if (on && template == null) return;
        if (on && !p.getAbility().getName().equals("dreambound"))
            data.put("nimmermore_original_ability", p.getAbility().saveToNBT(new net.minecraft.nbt.CompoundTag()));
        var aspects = new HashSet<>(p.getForcedAspects());
        if (on) aspects.add(ASPECT); else aspects.remove(ASPECT);
        p.setForcedAspects(aspects);
        if (on) p.updateAbility(template.create(true, Priority.NORMAL));
        else if (data.contains("nimmermore_original_ability")) {
            var saved = data.getCompound("nimmermore_original_ability");
            p.updateAbility(p.getAbility().loadFromNBT(saved));
            data.remove("nimmermore_original_ability");
        }
    }
    private static void revertFainted(Pokemon p, boolean announce) {
        if (!eligible(p) || !awakened(p)) return;
        var owner = p.getOwnerPlayer();
        var name = p.getDisplayName(false).getString();
        set(p, false);
        animationUntil.remove(p);
        if (p.getCurrentHealth() != 0) p.setCurrentHealth(0);
        if (announce && owner != null) owner.sendSystemMessage(
            Component.literal("✧ Exhausted from battle, " + name + " has returned to its original form!")
                .withStyle(style -> style.withColor(0xB79BFA)));
    }
    private static void battleFainted(BattleFaintedEvent event) {
        var original = event.getKilled().getOriginalPokemon();
        var effected = event.getKilled().getEffectedPokemon();
        revertFainted(original, true);
        if (effected != original) revertFainted(effected, false);
    }
    private static void beforeBattle(BattleStartedEvent.Pre event) {
        if (event.isCanceled()) return;
        for (var actor : event.getBattle().getActors()) {
            if (event.getBattle().getPlayers().stream().noneMatch(p -> p.getUUID().equals(actor.getUuid()))) continue;
            for (var member : actor.getPokemonList()) {
                var original = member.getOriginalPokemon();
                if (!eligible(original) || !actor.getUuid().equals(original.getOwnerUUID()) || original.getFriendship() < 255 || original.getCurrentHealth() <= 0) continue;
                boolean wasAwakened = awakened(original);
                if (!wasAwakened && original.getEntity() != null) awakeningEffect(original.getEntity());
                set(original, true);
                set(member.getEffectedPokemon(), true);
                if (!wasAwakened && awakened(original)) {
                    var text = Component.literal("✧ Through its unbreakable bond with its trainer, " + original.getDisplayName(false).getString() + " has awakened its true potential!").withStyle(style -> style.withColor(0xB79BFA));
                    for (var player : event.getBattle().getPlayers()) player.sendSystemMessage(text);
                }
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
        if (!awakened(p) && com.cobblemon.mod.common.api.abilities.Abilities.get("dreambound") == null) return message(player,"Dreambound ability not loaded.",0);
        var entity = p.getEntity();
        if (entity == null || !entity.isAlive()) return message(player,"Send out your Pokemon first.",0);
        long now = player.serverLevel().getGameTime();
        if (animationUntil.getOrDefault(p, 0L) > now) return message(player,"Dreambond animation is still playing.",0);
        if (awakened(p)) {
            animationUntil.put(p, now + 20L);
            reversionEffect(entity);
            entity.after(1.0f, () -> {
                if (p.getEntity() == entity && entity.isAlive() && !entity.isBattling()
                    && player.getUUID().equals(p.getOwnerUUID()) && p.getCurrentHealth() > 0 && awakened(p)) {
                    set(p,false);
                    message(player,"Dreambond reverted.",1);
                }
                return Unit.INSTANCE;
            });
            return message(player,"Dreambond reverting...",1);
        }
        if (p.getFriendship() < 255) return message(player,"Dreambond requires 255 friendship. Current: " + p.getFriendship(),0);
        if (p.getCurrentHealth() <= 0) return message(player,"This Pokemon has fainted.",0);
        animationUntil.put(p, now + 206L);
        awakeningEffect(entity);
        entity.after(AWAKEN_FORM_SECONDS, () -> {
            if (p.getEntity() == entity && entity.isAlive() && !entity.isBattling()
                && player.getUUID().equals(p.getOwnerUUID()) && p.getFriendship() >= 255 && p.getCurrentHealth() > 0) {
                set(p,true);
                message(player,"Dreambond awakened!",1);
            }
            return Unit.INSTANCE;
        });
        entity.after(AWAKEN_CRY_SECONDS, () -> {
            if (p.getEntity() == entity && entity.isAlive() && awakened(p) && !entity.isBattling())
                entity.playAnimation("cry", List.of());
            return Unit.INSTANCE;
        });
        return message(player,"Dreambond awakening...",1);
    }
    private static int message(ServerPlayer player,String text,int result) { player.sendSystemMessage(Component.literal(text)); return result; }
}
