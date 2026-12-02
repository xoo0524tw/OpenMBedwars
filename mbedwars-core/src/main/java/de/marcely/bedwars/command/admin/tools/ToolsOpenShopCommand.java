package de.marcely.bedwars.command.admin.tools;

import de.marcely.bedwars.core.Registry.PluginEntry;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.game.shop.ShopOpenCause;
import de.marcely.bedwars.api.game.shop.layout.ShopLayout;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.shop.Shop;

public final class ToolsOpenShopCommand extends BaseCommandHandler {
   private SubCommand subCommand;

   @Override
   public void onRegister(SubCommand var1) {
      super.onRegister(var1);
      this.subCommand = var1;
   }

   public void onFire(CommandSender var1, String var2, String[] var3) {
      if (var3.length == 0 && !(var1 instanceof Player)) {
         Message.of(Messages.Usage).withPlaceholder("usage", this.subCommand.getFullName(this.getBukkitLabel(var2)) + " <player> [layout name]").send(var1);
      } else {
         Player var4;
         if (var3.length == 0) {
            var4 = (Player)var1;
         } else {
            var4 = BukkitUtil.getPlayerByRealName(var3[0]);
            if (var4 == null) {
               Message.of(Messages.NotFound_Player).withPlaceholder("player", var3[0]).send(var1);
               return;
            }
         }

         if (var3.length <= 1) {
            Shop.open(var4, ShopOpenCause.COMMAND);
         } else {
            Optional var5 = Registry.SHOP_LAYOUT.get(var3[1]);
            if (!var5.isPresent()) {
               Message.of(Messages.Unknown_Layout).withPlaceholder("layout", var3[1]).send(var1);
            } else {
               Shop.open(var4, (ShopLayout)((PluginEntry)var5.get()).get(), ShopOpenCause.COMMAND);
            }
         }
      }
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      if (var2.length == 0) {
         return this.completePlayers();
      } else if (var2.length == 1) {
         return this.completePlayers(var2[0]);
      } else {
         return var2.length == 2 ? this.completeOptions(var2[1], Registry.SHOP_LAYOUT.getKeys().stream().toArray(String[]::new)) : Collections.emptyList();
      }
   }
}
