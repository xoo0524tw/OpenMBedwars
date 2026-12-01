package de.marcely.bedwars.api.impl.player;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public final class ImplCustomPlayerAchievement implements PlayerAchievement {
   private final String He;
   private final Plugin Hf;
   private final Message Hg;
   private final Message Hh;
   private boolean enabled = true;

   public String getName(@Nullable CommandSender var1) {
      return this.Hg.done(var1, false);
   }

   public String getDescription(@Nullable CommandSender var1) {
      return this.Hh.done(var1, false);
   }

   @Generated
   public ImplCustomPlayerAchievement(String var1, Plugin var2, Message var3, Message var4) {
      this.He = var1;
      this.Hf = var2;
      this.Hg = var3;
      this.Hh = var4;
   }

   @Generated
   public String getId() {
      return this.He;
   }

   @Generated
   public Plugin getPlugin() {
      return this.Hf;
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }

   @Generated
   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }
}
