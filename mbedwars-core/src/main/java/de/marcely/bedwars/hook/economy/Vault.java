package de.marcely.bedwars.hook.economy;

import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class Vault extends PluginHook {
   private Economy economy = null;
   private Permission permission = null;
   private Chat chat = null;

   @Override
   public HookTarget getTarget() {
      return HookTarget.Vault;
   }

   @Override
   public void onEnable(Plugin var1) {
      if (Bukkit.getServer().getServicesManager().getRegistration(Economy.class) != null) {
         this.economy = (Economy)Bukkit.getServer().getServicesManager().getRegistration(Economy.class).getProvider();
      }

      if (Bukkit.getServer().getServicesManager().getRegistration(Permission.class) != null) {
         this.permission = (Permission)Bukkit.getServer().getServicesManager().getRegistration(Permission.class).getProvider();
      }

      if (Bukkit.getServer().getServicesManager().getRegistration(Chat.class) != null) {
         this.chat = (Chat)Bukkit.getServer().getServicesManager().getRegistration(Chat.class).getProvider();
      }
   }

   @Override
   public void onDisable() {
   }

   public boolean hasEconomy() {
      return this.economy != null && this.economy.isEnabled();
   }

   public boolean hasPermissions() {
      return this.permission != null && this.permission.isEnabled();
   }

   public boolean hasChat() {
      return this.chat != null && this.chat.isEnabled();
   }

   public Double getBalance(Player var1) {
      return !this.hasEconomy() ? null : this.economy.getBalance(var1);
   }

   public void deposit(Player var1, double var2) {
      if (this.hasEconomy()) {
         try {
            this.economy.depositPlayer(var1, var2);
         } catch (Exception var5) {
            Console.warn("=== YOUR ECONOMY PLUGIN IS BROKEN:");
            var5.printStackTrace();
         }
      }
   }

   public Boolean hasPermission(Player var1, String var2) {
      return !this.hasPermissions() ? null : this.permission.has(var1, var2);
   }

   public String getPlayerPrefix(Player var1) {
      return this.hasChat() ? null : this.chat.getPlayerPrefix(var1);
   }
}
