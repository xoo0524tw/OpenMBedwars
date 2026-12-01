package de.marcely.bedwars.hook.protocol;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.hook.PluginHook;

public abstract class ProtocolHackHook extends PluginHook {
   @Nullable
   public abstract Version getPlayerVersion(Player var1);
}
