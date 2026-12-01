package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;

@Deprecated
public interface ArenaStatusWrapper {
   String getSignName(@Nullable CommandSender var1);
}
