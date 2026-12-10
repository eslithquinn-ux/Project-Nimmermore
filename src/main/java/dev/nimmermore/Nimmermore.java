package dev.nimmermore;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
@Mod("nimmermore")
public final class Nimmermore {
    public Nimmermore() { Dreambond.init(); NeoForge.EVENT_BUS.addListener(Dreambond::commands); }
}
