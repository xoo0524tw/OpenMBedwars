package de.marcely.bedwars.api;

import org.bukkit.command.CommandSender;

public enum Permissions {
   COMMAND_STATS(base() + "cmd.stats"),
   COMMAND_JOIN(base() + "cmd.join"),
   COMMAND_REJOIN(base() + "cmd.rejoin"),
   COMMAND_LEAVE(base() + "cmd.leave"),
   COMMAND_FORCESTART(base() + "cmd.forcestart"),
   COMMAND_KICK(base() + "cmd.kick"),
   COMMAND_LOCATE_PLAYER(base() + "cmd.locateplayer"),
   ADMIN(base() + "admin"),
   TELEPORT_INSIDE_ARENA(base() + "arenatp"),
   BUILD_INSIDE_ARENA(base() + "arenabuild"),
   BETA_USER(base() + "betauser"),
   JOIN_FULL_LOBBIES(base() + "joinfull"),
   BYPASS_BLOCKED_COMANDS(base() + "bypassblockedcommands"),
   CUSTOM_PRICE_IN_SHOP(base() + "shopcustomprice"),
   LANGUAGE_PER_USER(base() + "langperuser"),
   SPECIAL_ITEM_USE(base() + "specialitem.%s"),
   SHOP_ITEM_USE(base() + "shopitem.%s");

   private final String string;

   Permissions(String var3) {
      this.string = var3;
   }

   public String get() {
      return this.string;
   }

   public String get(String... var1) {
      return String.format(this.string, var1);
   }

   public boolean has(CommandSender var1) {
      return this.hasIncludeAdmin(var1) ? true : var1.hasPermission(this.string);
   }

   public boolean has(CommandSender var1, String... var2) {
      return this.hasIncludeAdmin(var1) ? true : var1.hasPermission(String.format(this.string, var2));
   }

   private boolean hasIncludeAdmin(CommandSender var1) {
      return this != BUILD_INSIDE_ARENA && this != TELEPORT_INSIDE_ARENA ? false : var1.hasPermission(ADMIN.string);
   }

   private static String base() {
      return "mbedwars.";
   }
}
