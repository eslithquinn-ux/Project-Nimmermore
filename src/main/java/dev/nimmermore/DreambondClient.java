package dev.nimmermore;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.interaction.PokemonInteractionGUICreationEvent;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import dev.nimmermore.client.FaceUvModels;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;

import java.util.function.Consumer;

@EventBusSubscriber(modid = "nimmermore", value = Dist.CLIENT)
public final class DreambondClient {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            FaceUvModels.register();
            CobblemonEvents.POKEMON_INTERACTION_GUI_CREATION.subscribe(Priority.LOWEST,
                (Consumer<PokemonInteractionGUICreationEvent>) DreambondClient::wheel);
        });
    }

    private static void wheel(PokemonInteractionGUICreationEvent event) {
        // The wheel identifies the deployed entity, not the stored Pokémon.
        var party = CobblemonClient.INSTANCE.getStorage().getParty();
        var slots = party.getSlots();
        for (int i = 0; i < Math.min(slots.size(), 6); i++) {
            var p = slots.get(i);
            if (p == null || p.getEntity() == null || !p.getEntity().getUUID().equals(event.getPokemonID())) continue;
            if (!Dreambond.eligible(p)) return;
            final int slot = i;
            // Keep the prototype's original replacement behavior. Don't hide
            // another mod's option on new species that may have a Mega form.
            if ("nimmermore:dreambond_test".equals(p.getSpecies().getResourceIdentifier().toString()))
                event.getOptions().values().removeIf(option -> "mega_showdown.ui.mega_evolve".equals(option.getTooltipText()));
            boolean active = p.getAspects().contains(DreambondRules.ASPECT) || Dreambond.awakened(p);
            event.addFillingOption(new InteractWheelOption(
                ResourceLocation.fromNamespaceAndPath("nimmermore", "textures/gui/interact/dreambond_wheel.png"),
                null, true, active ? "nimmermore.ui.revert" : "nimmermore.ui.dreambond",
                () -> new Vector3f(0.718f, 0.608f, 0.980f), () -> {
                    var mc = Minecraft.getInstance();
                    if (mc.getConnection() != null && slot < party.getSlots().size() && party.getSlots().get(slot) == p
                            && p.getEntity() != null && p.getEntity().getUUID().equals(event.getPokemonID()))
                        mc.getConnection().sendCommand("dreambond " + (slot + 1));
                    mc.setScreen(null);
                    return Unit.INSTANCE;
                }));
            return;
        }
    }
}
