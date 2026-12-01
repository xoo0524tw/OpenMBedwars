package de.marcely.bedwars.api.unsafe;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;

@Deprecated
public interface TeamWrapper {
   ChatColor getChatColor();

   void setChatColor(ChatColor var1);

   DyeColor getDyeColor();

   void setDyeColor(DyeColor var1);

   Color getBukkitColor();

   void setBukkitColor(Color var1);

   String getInitials();

   String getDisplayName();

   String getDisplayName(@Nullable CommandSender var1);

   Message getNameAsMessage();

   ItemStack newItemInstance(@Nullable CommandSender var1);

   void setEnforcedInitials(@Nullable String var1);

   @Nullable
   String getEnforcedInitials();

   void setConfigName(String var1);

   String getConfigName();
}
