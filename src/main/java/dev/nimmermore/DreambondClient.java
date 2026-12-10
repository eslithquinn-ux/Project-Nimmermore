package dev.nimmermore;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.pokemon.interaction.PokemonInteractionGUICreationEvent;
import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;
import kotlin.Unit;
import java.util.function.Consumer;
@EventBusSubscriber(modid="nimmermore", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
public final class DreambondClient {
 @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
  event.enqueueWork(() -> {
   dev.nimmermore.client.FaceUvModels.register();
   CobblemonEvents.POKEMON_INTERACTION_GUI_CREATION.subscribe(Priority.LOWEST, (Consumer<PokemonInteractionGUICreationEvent>) DreambondClient::wheel);
   com.mojang.logging.LogUtils.getLogger().info("Nimmermore Dreambond wheel listener registered");
  });
 }
 private static void wheel(PokemonInteractionGUICreationEvent event) {
  var party = CobblemonClient.INSTANCE.getStorage().getParty();
  // The wheel event identifies the spawned entity, not the stored Pokemon.
  var slots = party.getSlots();
  int slot = -1;
  for (int i = 0; i < slots.size(); i++) {
   var candidate = slots.get(i);
   if (candidate != null && candidate.getEntity() != null && candidate.getEntity().getUUID().equals(event.getPokemonID())) {
    slot = i;
    break;
   }
  }
  if (slot < 0 || slot >= 6) return;
  var p = slots.get(slot);
  final int commandSlot = slot + 1;
  com.mojang.logging.LogUtils.getLogger().info("Dreambond wheel species: {}", p.getSpecies().getResourceIdentifier());
  // Client species data need not include the full server-side form definition.
  // Keep the exact species allowlist; the server still validates all requirements.
  if (!"nimmermore:dreambond_test".equals(p.getSpecies().getResourceIdentifier().toString())) return;
  event.getOptions().values().removeIf(option -> option.getTooltipText().equals("mega_showdown.ui.mega_evolve"));
  boolean active = p.getAspects().contains("nimmermore-dreambound") || Dreambond.awakened(p);
  event.addFillingOption(new InteractWheelOption(ResourceLocation.fromNamespaceAndPath("nimmermore","textures/gui/interact/dreambond_wheel.png"), null, true, active ? "nimmermore.ui.revert" : "nimmermore.ui.dreambond", () -> new Vector3f(0.718f,0.608f,0.980f), () -> {
   var mc = Minecraft.getInstance();
   if (mc.getConnection()!=null) mc.getConnection().sendCommand("dreambond " + commandSlot);
   mc.setScreen(null);
   return Unit.INSTANCE;
  }));
 }
}
