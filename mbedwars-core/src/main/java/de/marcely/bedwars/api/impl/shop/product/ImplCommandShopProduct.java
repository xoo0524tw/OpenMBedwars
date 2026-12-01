package de.marcely.bedwars.api.impl.shop.product;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent;
import de.marcely.bedwars.api.event.player.PlayerShopProductGivingDetermineEvent.ExecutableCommand;
import de.marcely.bedwars.api.game.shop.product.CommandShopProduct;
import de.marcely.bedwars.api.game.shop.product.ShopProductType;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.hook.placeholder.PlaceholderReplacer;
import de.marcely.bedwars.shop.AbstractShopProduct;
import de.marcely.bedwars.api.impl.shop.ImplShopItem;

public final class ImplCommandShopProduct extends AbstractShopProduct implements CommandShopProduct {
   public String command;
   public boolean asConsole;

   public ImplCommandShopProduct(ImplShopItem var1) {
      super(var1);
   }

   public ImplCommandShopProduct(ImplShopItem var1, UUID var2) {
      super(var1, var2);
   }

   public ShopProductType getType() {
      return ShopProductType.COMMAND;
   }

   public int getAmount() {
      return 1;
   }

   public boolean setAmount(int var1) {
      return false;
   }

   public String getCommand() {
      return this.command;
   }

   public void setCommand(String var1) {
      Validate.notNull(var1, "command");
      this.command = var1;
   }

   public boolean isAsConsole() {
      return this.asConsole;
   }

   public void setAsConsole(boolean var1) {
      this.asConsole = var1;
   }

   @Override
   protected String getFallbackDisplayName(CommandSender var1) {
      return "A command";
   }

   @Override
   protected PlayerShopProductGivingDetermineEvent fireGivingDetermineEvent(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      ExecutableCommand[] var5;
      if (var4 == 0) {
         var5 = new ExecutableCommand[0];
      } else {
         var5 = new ExecutableCommand[]{new ExecutableCommand(this.formatCommand(var1), this.asConsole)};
      }

      PlayerShopProductGivingDetermineEvent var6 = new PlayerShopProductGivingDetermineEvent(var1, var2, var3, var4, this, new ItemStack[0], var5, null);
      Bukkit.getPluginManager().callEvent(var6);
      return var6;
   }

   @Override
   public void give(Player var1, @Nullable Team var2, @Nullable Arena var3, int var4) {
      String var5 = this.formatCommand(var1);
      if (this.asConsole) {
         for (int var6 = 0; var6 < var4; var6++) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), var5);
         }
      } else {
         for (int var7 = 0; var7 < var4; var7++) {
            Bukkit.dispatchCommand(var1, var5);
         }
      }
   }

   public ImplCommandShopProduct cloneCommandProduct() {
      return (ImplCommandShopProduct)super.cloneProduct();
   }

   private String formatCommand(Player var1) {
      return PlaceholderReplacer.of(this.command)
         .set("name", var1::getName)
         .set("displayname", var1::getDisplayName)
         .set("uuid", () -> var1.getUniqueId().toString())
         .set("entityid", () -> "" + var1.getEntityId())
         .set("itemname", () -> this.getItem().getDisplayName(var1))
         .done();
   }
}
