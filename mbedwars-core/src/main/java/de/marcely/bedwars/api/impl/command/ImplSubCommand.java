package de.marcely.bedwars.api.impl.command;

import de.marcely.bedwars.api.command.CommandHandler;
import de.marcely.bedwars.api.command.CommandsCollection;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.command.CommandHandler.Silent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;

public class ImplSubCommand implements SubCommand {
   private final String name;
   private final CommandsCollection parent;
   private String[] aliases = new String[0];
   private String permission = null;
   private String usage = "";
   private CommandHandler handler;
   private boolean onlyForPlayers = false;
   private boolean visible = true;
   private boolean hasContentAmount = false;

   public ImplSubCommand(String var1, @Nullable CommandsCollection var2) {
      this.name = var1;
      this.parent = var2;
   }

   public String getName() {
      return this.name;
   }

   @Nullable
   public CommandsCollection getParent() {
      return this.parent;
   }

   public void setAliases(String... var1) {
      Validate.notNullDeep(var1, "aliases");
      this.aliases = var1;
   }

   public String getUsage(CommandSenderWrapper var1) {
      if (var1 == null) {
         return this.usage;
      }

      String var2 = this.handler.getOverridingUsage(var1);
      return var2 != null ? var2 : this.usage;
   }

   public void setUsage(String var1) {
      Validate.notNull(var1, "usage");
      this.usage = var1;
   }

   public CommandHandler getHandler() {
      if (this.handler == null || !this.handler.getPlugin().isEnabled()) {
         this.handler = Silent.INSTANCE;
      }

      return this.handler;
   }

   public void setHandler(CommandHandler var1) {
      Validate.notNull(var1, "handler");

      try {
         var1.onRegister(this);
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      this.handler = var1;
   }

   public boolean hasContentAmount() {
      return this.hasContentAmount;
   }

   @Generated
   public String[] getAliases() {
      return this.aliases;
   }

   @Generated
   public String getPermission() {
      return this.permission;
   }

   @Generated
   public void setPermission(String var1) {
      this.permission = var1;
   }

   @Generated
   public boolean isOnlyForPlayers() {
      return this.onlyForPlayers;
   }

   @Generated
   public boolean isVisible() {
      return this.visible;
   }

   @Generated
   public boolean isHasContentAmount() {
      return this.hasContentAmount;
   }

   @Generated
   public void setOnlyForPlayers(boolean var1) {
      this.onlyForPlayers = var1;
   }

   @Generated
   public void setVisible(boolean var1) {
      this.visible = var1;
   }

   @Generated
   public void setHasContentAmount(boolean var1) {
      this.hasContentAmount = var1;
   }
}
