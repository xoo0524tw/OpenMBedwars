package de.marcely.bedwars.message;

import de.marcely.bedwars.api.Permissions;
import de.marcely.bedwars.api.message.MessageAPI;
import de.marcely.bedwars.api.remote.RemotePlayer;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.wrapper.Wrappers;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.hook.placeholder.PlaceholderHook;
import de.marcely.bedwars.util.collection.Pool;
import de.marcely.bedwars.util.StringUtil;

public final class Message implements de.marcely.bedwars.api.message.Message, de.marcely.bedwars.util.collection.Pool.Poolable {
   private static final Pool<Message> POOL = new Pool(() -> new Message(true));
   private final boolean pooled;
   private final Message.MessageSource source = new Message.MessageSource();
   private Map<String, String> Cv = new HashMap<>(4);
   private boolean Ia = false;
   private Player Ib;

   private Message(boolean var1) {
      this.pooled = var1;
   }

   public void reset() {
      this.Cv.clear();
      this.Ia = false;
      this.Ib = null;
      this.source.Ic = null;
      this.source.Id = null;
      this.source.Ie = null;
      this.source.If = null;
   }

   public String getRawMessage(@Nullable String var1) {
      switch (this.source.Ic) {
         case STRING:
            return this.source.Ie;
         case CONFIG:
         case CUSTOM_CONFIG:
            MessageConstruct var2 = this.getConstruct(var1);
            if (var2 == null) {
               return this.getFallbackString();
            }

            return var2.getRawInput();
         default:
            return null;
      }
   }

   @Nullable
   public MessageConstruct getConstruct(@Nullable String var1) {
      switch (this.source.Ic) {
         case STRING:
            return MessageConstructParser.parse(this.source.Ie, Messages.getLocalesPack(), var1 != null ? Messages.getLocalesPack().getContainerByLocaleCode(var1) : null);
         case CONFIG:
            return Messages.getLocalesPack().getConstruct(var1, this.source.Id);
         case CUSTOM_CONFIG:
            return Messages.getLocalesPack().getConstruct(var1, this.source.Ie);
         default:
            return null;
      }
   }

   @Nullable
   public String getFallbackString() {
      switch (this.source.Ic) {
         case STRING:
            return this.source.Ie;
         case CONFIG:
            return "%" + this.source.Id.getId() + "%";
         case CUSTOM_CONFIG:
            return this.source.If;
         default:
            return null;
      }
   }

   public String getInputString() {
      switch (this.source.Ic) {
         case STRING:
            return this.source.Ie;
         case CONFIG:
            return "%" + this.source.Id.getId() + "%";
         case CUSTOM_CONFIG:
            return "%" + this.source.Ie + "%";
         default:
            return null;
      }
   }

   @Nullable
   public String getDefaultString() {
      switch (this.source.Ic) {
         case CONFIG:
         case CUSTOM_CONFIG:
            return this.source.If;
         default:
            return null;
      }
   }

   @Override
   public de.marcely.bedwars.api.message.Message placeholder(String var1, String var2) {
      return this.withPlaceholder(var1, var2);
   }

   @Override
   public de.marcely.bedwars.api.message.Message placeholder(String var1, Object var2) {
      return this.withPlaceholder(var1, var2);
   }

   public Message withPlaceholder(String var1, String var2) {
      this.Cv.put(var1, var2 != null ? var2 : "null");
      return this;
   }

   public Message withPlaceholder(String var1, Object var2) {
      return this.withPlaceholder(var1, var2.toString());
   }

   @Nullable
   public String getPlaceholder(String var1) {
      return this.Cv.get(var1);
   }

   public void clearPlaceholders() {
      this.Cv.clear();
   }

   public boolean hasPrefix() {
      return this.Ia;
   }

   public Message withPrefix() {
      this.Ia = true;
      return this;
   }

   public Message withPlaceholderPlayer(Player var1) {
      this.Ib = var1;
      return this;
   }

   public boolean isFreed() {
      return this.source.Ic == null;
   }

   public de.marcely.bedwars.api.message.Message cloneNonUpcyable() {
      Message var1 = new Message(false);
      var1.source.Ic = this.source.Ic;
      var1.source.Id = this.source.Id;
      var1.source.Ie = this.source.Ie;
      var1.source.If = this.source.If;
      var1.Cv.putAll(this.Cv);
      var1.Ia = this.Ia;
      var1.Ib = this.Ib;
      return var1;
   }

   public de.marcely.bedwars.api.message.Message clone() {
      Message var1 = (Message)POOL.acquire();
      var1.source.Ic = this.source.Ic;
      var1.source.Id = this.source.Id;
      var1.source.Ie = this.source.Ie;
      var1.source.If = this.source.If;
      var1.Cv.putAll(this.Cv);
      var1.Ia = this.Ia;
      var1.Ib = this.Ib;
      return var1;
   }

   public boolean free() {
      if (!this.isFreed() && this.pooled) {
         POOL.release(this);
         return true;
      } else {
         return false;
      }
   }

   public void send(CommandSender var1, boolean var2) {
      this.sendLines(var1x -> Wrappers.world().sendMessage(var1, var1x), var1, var2);
   }

   public void send(CommandSenderWrapper var1, boolean var2) {
      this.sendLines(var1::sendMessage, var1.getCommandSender(), var2);
   }

   public void send(RemotePlayer var1, boolean var2) {
      RemotePlayer var3 = var1;
      this.sendLines(var1x -> var3.sendMessage(new String[]{var1x}), null, var2);
   }

   private void sendLines(Consumer<String> var1, @Nullable CommandSender var2, boolean var3) {
      String var4 = this.done(var2, var3);
      if (var4 == null) {
         throw new RuntimeException("Computed message shouldn't be null");
      }

      if (!var4.isEmpty()) {
         String[] var5 = StringUtil.splitNewlines(var4);

         for (String var9 : var5) {
            if (!var9.trim().isEmpty()) {
               var1.accept(var9);
            }
         }
      }
   }

   public String done(@Nullable CommandSenderWrapper var1) {
      return this.done(var1 != null ? var1.getCommandSender() : null, true);
   }

   public String done(@Nullable CommandSenderWrapper var1, boolean var2) {
      return this.done(var1 != null ? var1.getCommandSender() : null, var2);
   }

   public String done(@Nullable RemotePlayer var1) {
      return this.done((CommandSender)null, true);
   }

   public String done(@Nullable RemotePlayer var1, boolean var2) {
      return this.done((CommandSender)null, var2);
   }

   public String done(@Nullable CommandSender var1) {
      return this.done(var1, true);
   }

   public String done(@Nullable CommandSender var1, boolean var2) {
      if (this.isFreed()) {
         throw new IllegalStateException("Instance is already freed");
      }

      String var3 = "ERROR";

      try {
         boolean var4 = var1 != null && ConfigValue.language_per_user_requires_permission && !Permissions.LANGUAGE_PER_USER.has(var1);
         var3 = MessageAPI.get().getProcessor().process(var1, this, var4);
      } catch (Throwable var7) {
         var7.printStackTrace();
      }

      Player var8 = this.Ib;
      if (var8 == null && var1 instanceof Player) {
         var8 = (Player)var1;
      }

      if (var8 != null) {
         for (PlaceholderHook var6 : Service.hookManager.getHooks(PlaceholderHook.class)) {
            var3 = var6.replacePlaceholders(var8, var3);
         }
      }

      if (var2) {
         this.free();
      }

      return var3;
   }

   public String done(String var1, boolean var2) {
      Validate.notNull(var1, "locale");
      if (this.isFreed()) {
         throw new IllegalStateException("Instance is already freed");
      }

      String var3 = "ERROR";

      try {
         var3 = MessageAPI.get().getProcessor().process(this.getRawMessage(var1), this, var1);
      } catch (Throwable var5) {
         var5.printStackTrace();
      }

      if (var2) {
         this.free();
      }

      return var3;
   }

   public static Message of(Messages var0) {
      Validate.notNull(var0, "message");
      Message var1 = (Message)POOL.acquire();
      var1.source.Ic = Message.MessageSource.a_.CONFIG;
      var1.source.Id = var0;
      var1.Ia = ConfigValue.messages_with_prefix.contains(var0);
      return var1;
   }

   public static Message ofCustom(String var0, String var1) {
      Validate.notNull(var0, "messageKey");
      Validate.notNull(var1, "defValue");
      Messages var2 = Messages.byId(var0);
      if (var2 != null) {
         return of(var2);
      }

      Message var3 = (Message)POOL.acquire();
      var3.source.Ic = Message.MessageSource.a_.CUSTOM_CONFIG;
      var3.source.Ie = var0;
      var3.source.If = var1;
      return var3;
   }

   public static Message ofString(String var0) {
      Validate.notNull(var0, "message");
      Message var1 = (Message)POOL.acquire();
      var1.source.Ic = Message.MessageSource.a_.STRING;
      var1.source.Ie = var0;
      return var1;
   }

   public static Message ofLines(List<String> var0) {
      return ofString(String.join("\\n", var0));
   }

   @Generated
   public Map<String, String> getPlaceholders() {
      return this.Cv;
   }

   public static final class MessageSource {
      public Message.MessageSource.a_ Ic;
      public Messages Id;
      public String Ie;
      public String If;

      private MessageSource() {
      }

      public enum a_ {
         STRING,
         CONFIG,
         CUSTOM_CONFIG;
      }
   }
}
