package de.marcely.bedwars.api.message;

import de.marcely.bedwars.api.BedwarsAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class MessageProcessor {
   public abstract Plugin getPlugin();

   public final boolean isDefault() {
      return BedwarsAPI.getMessageAPI().getDefaultProcessor() == this;
   }

   public abstract String process(String var1, Message var2, @Nullable String var3);

   public String process(@Nullable CommandSender var1, Message var2, boolean var3) {
      String var4 = null;
      if (!var3 && var1 instanceof Player) {
         var4 = MessageAPI.get().getLocaleFetcher().fetchAsString((Player)var1);
      }

      return this.process(var2.getRawMessage(var4), var2, var4);
   }
}
