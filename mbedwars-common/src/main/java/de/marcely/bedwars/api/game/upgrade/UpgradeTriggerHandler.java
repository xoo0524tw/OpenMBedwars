package de.marcely.bedwars.api.game.upgrade;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.event.player.PlayerTriggerUpgradeEvent;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

public abstract class UpgradeTriggerHandler {
   private final String id;
   private final boolean isTrap;
   private final Plugin plugin;

   public UpgradeTriggerHandler(String var1, boolean var2, Plugin var3) {
      this.id = var1;
      this.isTrap = var2;
      this.plugin = var3;
   }

   public Plugin getPlugin() {
      return this.plugin;
   }

   public String getId() {
      return this.id;
   }

   public boolean isTrap() {
      return this.isTrap;
   }

   public String getName() {
      return this.getName(null);
   }

   public String getName(CommandSender var1) {
      return "Name Unknown";
   }

   public List<String> getDescriptionLines() {
      return this.getDescriptionLines(null);
   }

   public List<String> getDescriptionLines(CommandSender var1) {
      return Collections.singletonList("Description Unknown");
   }

   public UpgradeTriggerHandlerType getType() {
      return UpgradeTriggerHandlerType.PLUGIN;
   }

   public abstract void onTrigger(PlayerTriggerUpgradeEvent var1);

   public final boolean isRegistered() {
      UpgradeTriggerHandler var1 = GameAPI.get().getUpgradeTriggerHandler(this.getId());
      return var1 == this;
   }
}
