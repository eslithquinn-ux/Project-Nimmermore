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
   CobblemonEvents.POKEMON_INTERACTION_GUI_CREATION.subscribe(Priority.NORMAL, (Consumer<PokemonInteractionGUICreationEvent>) DreambondClient::wheel);
   com.mojang.logging.LogUtils.getLogger().info("Nimmermore Dreambond wheel listener registered");
  });
 }
 private static void wheel(PokemonInteractionGUICreationEvent event) {
  var party = CobblemonClient.INSTANCE.getStorage().getParty();
  var p = party.findByUUID(event.getPokemonID());
  if (p == null) return;
  com.mojang.logging.LogUtils.getLogger().info("Dreambond wheel species: {}", p.getSpecies().getResourceIdentifier());
  // Client species data need not include the full server-side form definition.
  // Keep the exact species allowlist; the server still validates all requirements.
  if (!"nimmermore:dreambond_test".equals(p.getSpecies().getResourceIdentifier().toString())) return;
  int slot = party.getPosition(event.getPokemonID());
  if (slot < 0 || slot >= 6) return;
  event.getOptions().values().removeIf(option -> option.getTooltipText().equals("mega_showdown.ui.mega_evolve"));
  boolean active = p.getAspects().contains("nimmermore-dreambound") || Dreambond.awakened(p);
  event.addFillingOption(new InteractWheelOption(ResourceLocation.fromNamespaceAndPath("mega_showdown","textures/gui/interact/mega_evolve_wheel.png"), null, true, active ? "nimmermore.ui.revert" : "nimmermore.ui.dreambond", () -> new Vector3f(0.718f,0.608f,0.980f), () -> {
   var mc = Minecraft.getInstance();
   if (mc.getConnection()!=null) mc.getConnection().sendCommand("dreambond " + (slot+1));
   mc.setScreen(null);
   return Unit.INSTANCE;
  }));
 }
}
