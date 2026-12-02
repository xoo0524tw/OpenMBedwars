package de.marcely.bedwars.tools;

import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.remote.RemoteServer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.UUID;
import lombok.Generated;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permission;

public interface CommandSenderWrapper {
   String getName();

   @Nullable
   UUID getUniqueId();

   boolean isBukkitPlayer();

   boolean isRemotePlayer();

   boolean isConsole();

   boolean isPlayer();

   boolean isLocal();

   boolean isRemote();

   Object getReference();

   CommandSender getCommandSender();

   @Nullable
   Player getBukkitPlayer();

   @Nullable
   RemotePlayer getRemotePlayer();

   void sendMessage(String var1);

   void sendMessage(String... var1);

   void sendMessage(BaseComponent... var1);

   boolean hasPermission(String var1);

   boolean hasPermission(Permission var1);

   static CommandSenderWrapper wrap(CommandSender var0) {
      return wrap(var0, false);
   }

   static CommandSenderWrapper wrap(CommandSender var0, boolean var1) {
      Validate.notNull(var0, "sender");
      return new CommandSenderWrapper.BukkitWrapper(var0, var1);
   }

   static CommandSenderWrapper wrap(RemotePlayer var0) {
      Validate.notNull(var0, "player");
      return var0.isLocal() && var0.asBukkit().isOnline() ? wrap(var0.asBukkit()) : new CommandSenderWrapper.RemotePlayerWrapper(var0);
   }

   static CommandSenderWrapper wrapConsole(RemoteServer var0) {
      Validate.notNull(var0, "server");
      return new CommandSenderWrapper.RemoteConsoleWrapper(var0);
   }

   class BukkitWrapper implements CommandSenderWrapper {
      private final CommandSender sender;
      private final boolean hasOP;

      @Override
      public String getName() {
         return this.sender.getName();
      }

      @Override
      public UUID getUniqueId() {
         if (this.isBukkitPlayer()) {
            return this.getBukkitPlayer().getUniqueId();
         } else {
            return this.isRemotePlayer() ? this.getRemotePlayer().getUniqueId() : null;
         }
      }

      @Override
      public boolean isBukkitPlayer() {
         return this.sender instanceof Player;
      }

      @Override
      public boolean isRemotePlayer() {
         return false;
      }

      @Override
      public boolean isConsole() {
         return this.sender instanceof ConsoleCommandSender;
      }

      @Override
      public boolean isPlayer() {
         return this.sender instanceof Player;
      }

      @Override
      public boolean isLocal() {
         return true;
      }

      @Override
      public boolean isRemote() {
         return false;
      }

      @Override
      public Object getReference() {
         return this.sender;
      }

      @Override
      public CommandSender getCommandSender() {
         return this.sender;
      }

      @Nullable
      @Override
      public Player getBukkitPlayer() {
         return this.isBukkitPlayer() ? (Player)this.sender : null;
      }

      @Nullable
      @Override
      public RemotePlayer getRemotePlayer() {
         return null;
      }

      @Override
      public void sendMessage(String var1) {
         this.sender.sendMessage(var1);
      }

      @Override
      public void sendMessage(String... var1) {
         this.sender.sendMessage(var1);
      }

      @Override
      public void sendMessage(BaseComponent... var1) {
         Validate.notNull(var1, "components");
         if (var1.length != 0) {
            if (this.isBukkitPlayer()) {
               this.getBukkitPlayer().spigot().sendMessage(var1);
            } else {
               this.sender.sendMessage(TextComponent.toLegacyText(var1));
            }
         }
      }

      @Override
      public boolean hasPermission(String var1) {
         return this.hasOP || this.sender.hasPermission(var1);
      }

      @Override
      public boolean hasPermission(Permission var1) {
         return this.hasOP || this.sender.hasPermission(var1);
      }

      @Override
      public boolean equals(Object var1) {
         if (var1 == null) {
            return false;
         } else if (!(var1 instanceof CommandSenderWrapper.BukkitWrapper)) {
            return var1 instanceof CommandSender ? this.sender.equals(var1) : false;
         } else {
            return this == var1 || this.sender.equals(((CommandSenderWrapper.BukkitWrapper)var1).sender);
         }
      }

      @Generated
      @Override
      public String toString() {
         return "CommandSenderWrapper.BukkitWrapper(sender=" + this.sender + ", hasOP=" + this.hasOP + ")";
      }

      @Generated
      public BukkitWrapper(CommandSender var1, boolean var2) {
         this.sender = var1;
         this.hasOP = var2;
      }
   }

   class RemoteConsoleWrapper implements CommandSenderWrapper {
      private final RemoteServer server;

      @Override
      public String getName() {
         return "Console";
      }

      @Nullable
      @Override
      public UUID getUniqueId() {
         return null;
      }

      @Override
      public boolean isBukkitPlayer() {
         return false;
      }

      @Override
      public boolean isRemotePlayer() {
         return false;
      }

      @Override
      public boolean isConsole() {
         return true;
      }

      @Override
      public boolean isPlayer() {
         return false;
      }

      @Override
      public boolean isLocal() {
         return false;
      }

      @Override
      public boolean isRemote() {
         return true;
      }

      @Override
      public Object getReference() {
         return null;
      }

      @Override
      public CommandSender getCommandSender() {
         return null;
      }

      @Nullable
      @Override
      public Player getBukkitPlayer() {
         return null;
      }

      @Nullable
      @Override
      public RemotePlayer getRemotePlayer() {
         return null;
      }

      @Override
      public void sendMessage(String var1) {
         this.server.sendConsoleMessage(new String[]{var1});
      }

      @Override
      public void sendMessage(String... var1) {
         this.server.sendConsoleMessage(var1);
      }

      @Override
      public void sendMessage(BaseComponent... var1) {
         this.server.sendConsoleMessage(new String[]{TextComponent.toLegacyText(var1)});
      }

      @Override
      public boolean hasPermission(String var1) {
         return true;
      }

      @Override
      public boolean hasPermission(Permission var1) {
         return true;
      }

      @Generated
      @Override
      public String toString() {
         return "CommandSenderWrapper.RemoteConsoleWrapper(server=" + this.server + ")";
      }

      @Generated
      public RemoteConsoleWrapper(RemoteServer var1) {
         this.server = var1;
      }
   }

   class RemotePlayerWrapper implements CommandSenderWrapper {
      private final RemotePlayer player;

      @Override
      public String getName() {
         return this.player.getName();
      }

      @Nullable
      @Override
      public UUID getUniqueId() {
         return this.player.getUniqueId();
      }

      @Override
      public boolean isBukkitPlayer() {
         return false;
      }

      @Override
      public boolean isRemotePlayer() {
         return true;
      }

      @Override
      public boolean isConsole() {
         return false;
      }

      @Override
      public boolean isPlayer() {
         return true;
      }

      @Override
      public boolean isLocal() {
         return false;
      }

      @Override
      public boolean isRemote() {
         return true;
      }

      @Override
      public Object getReference() {
         return this.player;
      }

      @Override
      public CommandSender getCommandSender() {
         return null;
      }

      @Nullable
      @Override
      public Player getBukkitPlayer() {
         return null;
      }

      @Nullable
      @Override
      public RemotePlayer getRemotePlayer() {
         return this.player;
      }

      @Override
      public void sendMessage(String var1) {
         this.player.sendMessage(new String[]{var1});
      }

      @Override
      public void sendMessage(String... var1) {
         this.player.sendMessage(var1);
      }

      @Override
      public void sendMessage(BaseComponent... var1) {
         this.player.sendMessage(var1);
      }

      @Override
      public boolean hasPermission(String var1) {
         return true;
      }

      @Override
      public boolean hasPermission(Permission var1) {
         return true;
      }

      @Override
      public boolean equals(Object var1) {
         if (var1 == null) {
            return false;
         } else if (!(var1 instanceof CommandSenderWrapper.RemotePlayerWrapper)) {
            return var1 instanceof RemotePlayer ? this.player.equals(var1) : false;
         } else {
            return this == var1 || ((CommandSenderWrapper.RemotePlayerWrapper)var1).player.equals(this.player);
         }
      }

      @Generated
      @Override
      public String toString() {
         return "CommandSenderWrapper.RemotePlayerWrapper(player=" + this.player + ")";
      }

      @Generated
      public RemotePlayerWrapper(RemotePlayer var1) {
         this.player = var1;
      }
   }
}
