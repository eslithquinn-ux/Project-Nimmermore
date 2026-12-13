package dev.nimmermore;

import dev.nimmermore.DreambondRules.Animation;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.abilities.Ability;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.events.pokemon.PokemonRecallEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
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
    private static final String ORIGINAL = "nimmermore_original_ability";
    private static final String DREAMBOUND = "dreambound";
    private static final WeakHashMap<Pokemon, Animation> animations = new WeakHashMap<>();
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
        CobblemonEvents.POKEMON_RECALL_POST.subscribe(Priority.LOWEST,
            (Consumer<PokemonRecallEvent.Post>) event -> animations.remove(event.getPokemon()));
        CobblemonEvents.POKEMON_FAINTED.subscribe(Priority.LOWEST,
            (Consumer<PokemonFaintedEvent>) event -> revertFainted(event.getPokemon(), !event.getPokemon().isBattleClone(), 0));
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
            animations.remove(p);
            if (awakened(p)) revert(p);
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
    // loadFromNBT mutates its receiver even when it is the live ability. Decode a fresh
    // object to keep the original intact and let Cobblemon detect the ability change.
    private static Ability decodeOriginal(CompoundTag tag) {
        return Ability.getCODEC().parse(NbtOps.INSTANCE, tag).result()
            .filter(a -> !DREAMBOUND.equals(a.getName()) && Abilities.get(a.getName()) != null)
            .orElse(null);
    }

    private record Awakening(Pokemon pokemon, CompoundTag original, Ability replacement) {
        boolean apply() {
            if (replacement == null) return true; // Already awake with valid recovery data.
            pokemon.getPersistentData().put(ORIGINAL, original);
            var aspects = new HashSet<>(pokemon.getForcedAspects());
            aspects.add(ASPECT);
            pokemon.setForcedAspects(aspects);
            pokemon.updateAbility(replacement);
            if (awakened(pokemon) && DREAMBOUND.equals(pokemon.getAbility().getName())) return true;
            revert(pokemon);
            return false;
        }
    }

    private static Awakening prepare(Pokemon p) {
        var template = Abilities.get(DREAMBOUND);
        if (!eligible(p) || template == null || p.getCurrentHealth() <= 0) return null;
        var data = p.getPersistentData();
        boolean hasDreambound = DREAMBOUND.equals(p.getAbility().getName());
        if (awakened(p)) {
            return hasDreambound && decodeOriginal(data.getCompound(ORIGINAL)) != null
                ? new Awakening(p, null, null) : null;
        }
        // Never overwrite an orphaned backup with a new ability.
        if (hasDreambound || data.contains(ORIGINAL)) return null;
        var saved = p.getAbility().saveToNBT(new CompoundTag());
        var decoded = decodeOriginal(saved);
        if (decoded == null || !decoded.getName().equals(p.getAbility().getName())) return null;
        return new Awakening(p, saved, template.create(true, Priority.NORMAL));
    }

    private static boolean revert(Pokemon p) {
        var data = p.getPersistentData();
        var original = decodeOriginal(data.getCompound(ORIGINAL));
        var aspects = new HashSet<>(p.getForcedAspects());
        aspects.remove(ASPECT);
        p.setForcedAspects(aspects);
        if (original != null) {
            // The snapshot already contains its exact priority, slot and forced flag.
            p.setAbility$common(original);
            if (awakened(p) || !original.getName().equals(p.getAbility().getName())) return false;
            data.remove(ORIGINAL);
            return true;
        }

        // Preserve unreadable data for recovery. Never leave a forced battle ability
        // on a traded or fainted base form when the original cannot be recovered.
        com.mojang.logging.LogUtils.getLogger().warn("Missing or invalid Dreambond ability backup for {}", p.getUuid());
        if (DREAMBOUND.equals(p.getAbility().getName()) && TEST.equals(p.getSpecies().getResourceIdentifier().toString())) {
            for (var name : List.of("runaway", "adaptability")) {
                var fallback = Abilities.get(name);
                if (fallback != null) {
                    p.updateAbility(fallback.create(false, Priority.NORMAL));
                    break;
                }
            }
        }
        return false;
    }

    private static void revertFainted(Pokemon p, boolean announce, int remainingHp) {
        animations.remove(p);
        if (!eligible(p) || !awakened(p)) return;
        var owner = p.getOwnerPlayer();
        var name = p.getDisplayName(false).getString();
        boolean restored = revert(p);
        if (p.getCurrentHealth() != remainingHp) p.setCurrentHealth(remainingHp);
        if (!announce || owner == null) return;
        if (!restored) {
            owner.sendSystemMessage(Component.literal("Dreambond could not restore the original ability. Please contact an administrator."));
            return;
        }
        owner.sendSystemMessage(
            Component.literal("✧ Exhausted from battle, " + name + " has returned to its original form!")
                .withStyle(style -> style.withColor(0xB79BFA)));
    }
    private static void battleFainted(BattleFaintedEvent event) {
        var original = event.getKilled().getOriginalPokemon();
        var effected = event.getKilled().getEffectedPokemon();
        // An isolated battle copy can faint while the stored Pokémon is still healthy.
        revertFainted(original, true, original == effected ? 0 : original.getCurrentHealth());
        if (effected != original) revertFainted(effected, false, 0);
    }
    public static void awakenLeads(PokemonBattle battle) {
        int slots = battle.getFormat().getBattleType().getSlotsPerActor();
        for (var actor : battle.getActors()) {
            if (battle.getPlayers().stream().noneMatch(p -> p.getUUID().equals(actor.getUuid()))) continue;
            // packTeam consumes this exact order. Active slots are still empty here.
            var roster = actor.getPokemonList();
            var leads = DreambondRules.leads(roster, slots);
            for (var reserve : roster.subList(leads.size(), roster.size()))
                animations.remove(reserve.getOriginalPokemon());
            for (var member : leads) {
                var original = member.getOriginalPokemon();
                var pending = animations.remove(original);
                var effected = member.getEffectedPokemon();
                if (!DreambondRules.canAwaken(eligible(original), actor.getUuid().equals(original.getOwnerUUID()),
                        original.getFriendship(), original.getCurrentHealth())) continue;
                var stored = prepare(original);
                var copy = effected == original ? stored : prepare(effected);
                if (stored == null || copy == null) continue;
                boolean wasAwakened = awakened(original);
                if (!stored.apply()) continue;
                if (copy != stored && !copy.apply()) {
                    if (!wasAwakened) revert(original);
                    continue;
                }
                if (!wasAwakened) {
                    var entity = original.getEntity();
                    if (entity != null && (pending == null || !pending.suppressesBattleEffect(entity.level().getGameTime())))
                        awakeningEffect(entity);
                    var text = Component.literal("✧ Through its unbreakable bond with its trainer, " + original.getDisplayName(false).getString() + " has awakened its true potential!").withStyle(style -> style.withColor(0xB79BFA));
                    for (var player : battle.getPlayers()) player.sendSystemMessage(text);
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
        if (!awakened(p) && Abilities.get(DREAMBOUND) == null) return message(player,"Dreambound ability not loaded.",0);
        var entity = p.getEntity();
        if (entity == null || !entity.isAlive()) return message(player,"Send out your Pokemon first.",0);
        long now = player.serverLevel().getGameTime();
        var current = animations.get(p);
        if (current != null && current.until() > now) return message(player,"Dreambond animation is still playing.",0);
        if (awakened(p)) {
            if (entity.isBattling() || p.getCurrentHealth() <= 0) return message(player,"Cannot revert Dreambond right now.",0);
            if (decodeOriginal(p.getPersistentData().getCompound(ORIGINAL)) == null)
                return message(player,"Dreambond cannot safely restore the original ability.",0);
            if (!revert(p)) return message(player,"Dreambond ability restoration failed.",0);
            animations.put(p, new Animation(now + 20L, false));
            reversionEffect(entity);
            return message(player,"Dreambond reverted.",1);
        }
        if (p.getFriendship() < 255) return message(player,"Dreambond requires 255 friendship. Current: " + p.getFriendship(),0);
        if (p.getCurrentHealth() <= 0) return message(player,"This Pokemon has fainted.",0);
        if (entity.isBattling() || prepare(p) == null)
            return message(player,"Dreambond cannot safely awaken this Pokemon.",0);
        var animation = new Animation(now + 206L, true);
        animations.put(p, animation);
        awakeningEffect(entity);
        entity.after(AWAKEN_FORM_SECONDS, () -> {
            if (animations.get(p) != animation) return Unit.INSTANCE;
            if (!stillValid(player, p, entity, animation) || awakened(p)) {
                animations.remove(p);
                return Unit.INSTANCE;
            }
            var transition = prepare(p);
            if (transition != null && transition.apply()) {
                message(player,"Dreambond awakened!",1);
            } else {
                animations.remove(p);
                message(player,"Dreambond awakening failed.",0);
            }
            return Unit.INSTANCE;
        });
        entity.after(AWAKEN_CRY_SECONDS, () -> {
            if (awakened(p) && stillValid(player, p, entity, animation))
                entity.playAnimation("cry", List.of());
            return Unit.INSTANCE;
        });
        return message(player,"Dreambond awakening...",1);
    }
    private static boolean stillValid(ServerPlayer player, Pokemon p, PokemonEntity entity, Animation animation) {
        return player.isAlive() && !player.hasDisconnected() && entity.isAlive() && p.getEntity() == entity
            && entity.level() == player.serverLevel() && animation.current(animations.get(p), player.serverLevel().getGameTime())
            && !entity.isBattling() && BattleRegistry.getBattleByParticipatingPlayer(player) == null
            && player.getUUID().equals(p.getOwnerUUID()) && p.getFriendship() >= 255 && p.getCurrentHealth() > 0;
    }
    private static int message(ServerPlayer player,String text,int result) { player.sendSystemMessage(Component.literal(text)); return result; }
}
