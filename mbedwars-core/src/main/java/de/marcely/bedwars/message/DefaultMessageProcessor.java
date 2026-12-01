package de.marcely.bedwars.message;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.message.MessageProcessor;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;

public final class DefaultMessageProcessor extends MessageProcessor {
   @Override
   public String process(String var1, Message var2, @Nullable String var3) {
      return this.processInternal((de.marcely.bedwars.message.Message)var2, var3);
   }

   public String processInternal(de.marcely.bedwars.message.Message var1, @Nullable String var2) {
      MessageConstruct var3 = var1.getConstruct(var2);
      String var4 = var3 != null ? var3.render(var1) : var1.getFallbackString();
      if (var1.hasPrefix()) {
         if (var4.isEmpty()) {
            return var4;
         }

         MessageConstruct var5 = Messages.getLocalesPack().getConstruct(var2, Messages.Prefix);
         if (var5 != null) {
            String var6 = var5.render(var1);
            if (!var6.isEmpty()) {
               var4 = var6 + " " + var4;
            }
         }
      }

      return var4;
   }

   @Override
   public Plugin getPlugin() {
      return MBedwars.instance;
   }
}
