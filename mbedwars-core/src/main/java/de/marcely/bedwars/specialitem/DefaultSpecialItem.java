package de.marcely.bedwars.specialitem;

import de.marcely.bedwars.api.GameAPI;
import de.marcely.bedwars.api.event.player.PlayerUseSpecialItemEvent;
import de.marcely.bedwars.api.game.specialitem.SpecialItem;
import de.marcely.bedwars.api.game.specialitem.SpecialItemType;
import de.marcely.bedwars.api.game.specialitem.SpecialItemUseHandler;
import de.marcely.bedwars.tools.Validate;
import java.util.function.Function;
import java.util.function.Supplier;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.item.ImplCustomSpecialItem;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.upgrade.handler.MagicMilkHandler;
import de.marcely.bedwars.shop.upgrade.handler.MagnetShoesHandler;
import de.marcely.bedwars.shop.upgrade.trap.TrapUseHandler;

public final class DefaultSpecialItem implements SpecialItem {
   private final SpecialItemType type;
   private final Message nameMessage;
   private final Supplier<ItemStack> itemSupplier;
   private final SpecialItemUseHandler handler;

   public DefaultSpecialItem(
      SpecialItemType var1, Messages var2, Supplier<ItemStack> var3, Function<PlayerUseSpecialItemEvent, DefaultSpecialItemUseSession> var4
   ) {
      this.type = var1;
      this.nameMessage = Message.of(var2);
      this.itemSupplier = var3;
      this.handler = new DefaultSpecialItemUseHandler(var4);
   }

   public String getId() {
      return this.type.getId();
   }

   public String getName(CommandSender var1) {
      return this.nameMessage.done(var1, false);
   }

   public ItemStack getItemStack() {
      return ImplCustomSpecialItem.tagItemStack(this.getOriginalItemStack(), this.getId());
   }

   public ItemStack getOriginalItemStack() {
      return this.itemSupplier.get().clone();
   }

   public boolean isSpecialItem(ItemStack var1) {
      Validate.notNull(var1, "itemStack");
      return var1.getType() == this.itemSupplier.get().getType() && GameAPI.get().getSpecialItem(var1) == this;
   }

   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public SpecialItemUseHandler getHandler() {
      return this.handler;
   }

   public void setHandler(SpecialItemUseHandler var1) {
      throw new IllegalStateException("Can't override the handler of a default special item");
   }

   public static void initDefaults() {
      registerItem(new DefaultSpecialItem(SpecialItemType.TELEPORTER, Messages.Shop_Item_Teleporter, () -> ConfigValue.teleporter_item, TeleporterUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.MINI_SHOP, Messages.Shop_Item_Minishop, () -> ConfigValue.minishop_item, MiniShopUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.RESCUE_PLATFORM, Messages.Shop_Item_Rescueplatform, () -> ConfigValue.rescueplatform_item, RescuePlatformUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.TNT_SHEEP, Messages.Shop_Item_Tntsheep, () -> ConfigValue.tntsheep_item, TNTSheepUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.MAGNETIC_SHOES, Messages.Shop_Item_MagnetShoes, () -> ConfigValue.magneticshoes_item, MagnetShoesHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.TRAP, Messages.Shop_Item_Trap, () -> ConfigValue.trap_item, TrapUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.BRIDGE, Messages.Shop_Item_Bridge, () -> ConfigValue.bridge_item, BridgeUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.GUARD_DOG, Messages.Shop_Item_GuardDog, () -> ConfigValue.guarddog_item, GuardDogUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.TRACKER, Messages.Shop_Item_Tracker, () -> new ItemStack(Material.COMPASS), TrackerUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.FIREBALL, Messages.Shop_Item_Fireball, () -> ConfigValue.fireball_item.clone(), FireballUseHandler::new));
      registerItem(new DefaultSpecialItem(SpecialItemType.MAGIC_MILK, Messages.Shop_Item_MagicMilk, () -> ConfigValue.magic_milk_item.clone(), MagicMilkHandler::new));
   }

   private static void registerItem(DefaultSpecialItem var0) {
      if (!GameAPI.get().registerSpecialItem(var0)) {
         throw new RuntimeException("Failed to register default item " + var0.getId());
      }
   }

   @Generated
   public SpecialItemType getType() {
      return this.type;
   }
}
