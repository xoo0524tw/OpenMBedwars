package de.marcely.bedwars.api.message;

import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.api.unsafe.BedwarsAPILayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;

public interface Message extends Cloneable {
   String getRawMessage(@Nullable String var1);

   String getInputString();

   @Nullable
   String getDefaultString();

   Message placeholder(String var1, String var2);

   default Message placeholder(String var1, Object var2) {
      return this.placeholder(var1, var2.toString());
   }

   @Nullable
   String getPlaceholder(String var1);

   void clearPlaceholders();

   String done(@Nullable CommandSender var1, boolean var2);

   default String done(@Nullable CommandSender var1) {
      return this.done(var1, true);
   }

   String done(@Nullable RemotePlayer var1, boolean var2);

   default String done(@Nullable RemotePlayer var1) {
      return this.done(var1, true);
   }

   String done(@Nullable CommandSenderWrapper var1, boolean var2);

   default String done(@Nullable CommandSenderWrapper var1) {
      return this.done(var1, true);
   }

   String done(String var1, boolean var2);

   default String done(String var1) {
      return this.done(var1, true);
   }

   default String done(boolean var1) {
      return this.done((CommandSender)null, var1);
   }

   default String done() {
      return this.done((CommandSender)null, true);
   }

   default void send(CommandSender var1) {
      this.send(var1, true);
   }

   default void send(CommandSenderWrapper var1) {
      this.send(var1, true);
   }

   default void send(RemotePlayer var1) {
      this.send(var1, true);
   }

   void send(CommandSender var1, boolean var2);

   void send(CommandSenderWrapper var1, boolean var2);

   void send(RemotePlayer var1, boolean var2);

   boolean free();

   boolean isFreed();

   Message cloneNonUpcyable();

   Message clone();

   static Message build(String var0) {
      return BedwarsAPILayer.INSTANCE.newMessageInstance(var0);
   }

   static Message build(String... var0) {
      return build(Arrays.asList(var0));
   }

   static Message build(List<String> var0) {
      return BedwarsAPILayer.INSTANCE.newMessageInstance(var0);
   }

   static Message buildByKey(String var0, String var1) {
      return BedwarsAPILayer.INSTANCE.newMessageInstance(var0, var1);
   }

   static Message buildByKey(String var0) {
      return buildByKey(var0, var0);
   }
}
