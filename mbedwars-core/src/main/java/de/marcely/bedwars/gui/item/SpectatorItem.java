package de.marcely.bedwars.gui.item;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandler;
import de.marcely.bedwars.api.game.spectator.SpectatorItemHandlerType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;

public final class SpectatorItem implements de.marcely.bedwars.api.game.spectator.SpectatorItem {
   private final String id;
   private final int slot;
   private ItemStack item;
   private String handlerId;
   private SpectatorItemHandler handler;
   private String configName;
   private final List<String> commands = new ArrayList<>(0);
   private boolean commandsAsConsole;

   public SpectatorItem(String var1, int var2, ItemStack var3, String var4) {
      Validate.notNull(var1, "id");
      Validate.notNull(var3, "item");
      Validate.notNull(var4, "configName");
      Validate.isTrue(var2 >= 0 && var2 <= 8, "slot out of bounds (must be between 0 and 8)");
      this.id = var1;
      this.slot = var2;
      this.item = var3;
      this.configName = var4;
   }

   public SpectatorItem(String var1, int var2, ItemStack var3, String var4, @Nullable SpectatorItemHandlerType var5) {
      this(var1, var2, var3, var4);
      String var6 = var5 != null ? var5.getId() : null;
      if (var6 != null) {
         this.setHandlerId(var6);
      } else {
         this.handlerId = null;
         this.handler = null;
      }
   }

   public String getName(CommandSender var1) {
      return Message.ofString(this.configName).done(var1);
   }

   public void setConfigName(String var1) {
      Validate.notNull(var1, "name");
      this.configName = var1;
   }

   public void setItem(ItemStack var1) {
      Validate.notNull(var1, "is");
      this.item = var1;
   }

   public void setHandler(@Nullable SpectatorItemHandler var1) {
      if (var1 == null) {
         this.handler = null;
         this.handlerId = null;
      } else {
         Optional var2 = Registry.SPECTATOR_ITEM_HANDLER.get(var1.getId());
         if (!var2.isPresent() || ((SpectatorItemHandler)((PluginEntry)var2.get()).get()).equals(var1)) {
            this.handler = var1;
            this.handlerId = var1.getId();
         }
      }
   }

   public void setHandlerId(@Nullable String var1) {
      if (var1 == null) {
         this.handler = null;
         this.handlerId = null;
      } else {
         Optional var2 = Registry.SPECTATOR_ITEM_HANDLER.get(var1);
         this.handlerId = var1;
         this.handler = var2.isPresent() ? (SpectatorItemHandler)((PluginEntry)var2.get()).get() : null;
      }
   }

   public List<String> getCommands() {
      return Collections.unmodifiableList(this.commands);
   }

   public void addCommand(String var1) {
      this.commands.add(var1);
   }

   public boolean removeCommand(String var1) {
      return this.commands.remove(var1);
   }

   @Generated
   public String getId() {
      return this.id;
   }

   @Generated
   public int getSlot() {
      return this.slot;
   }

   @Generated
   public ItemStack getItem() {
      return this.item;
   }

   @Generated
   public String getHandlerId() {
      return this.handlerId;
   }

   @Generated
   public SpectatorItemHandler getHandler() {
      return this.handler;
   }

   @Generated
   public String getConfigName() {
      return this.configName;
   }

   @Generated
   public boolean isCommandsAsConsole() {
      return this.commandsAsConsole;
   }

   @Generated
   public void setCommandsAsConsole(boolean var1) {
      this.commandsAsConsole = var1;
   }
}
