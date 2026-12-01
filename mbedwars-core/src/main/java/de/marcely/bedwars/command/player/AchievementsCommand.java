package de.marcely.bedwars.command.player;

import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent.UIType;
import de.marcely.bedwars.api.player.PlayerAchievement;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.command.BaseCommandHandler;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;

public final class AchievementsCommand extends BaseCommandHandler {
   public void onFire(CommandSender var1, String var2, String[] var3) {
      Player var4 = (Player)var1;
      openAchievementsGUI(var4);
   }

   @Nullable
   public List<String> onAutocomplete(CommandSender var1, String[] var2) {
      return Collections.emptyList();
   }

   public static void openAchievementsGUI(Player var0) {
      Service.playerAchievementsStorage.getOrLoad(var0.getUniqueId(), var1 -> Service.asyncSpontaneousProcessor.supplyAsync(() -> {
         ChestGUI var2 = new ChestGUI(1, Message.of(Messages.GUI_Achievements_Title).done(var0));

         for (PlayerAchievement var4 : Registry.PLAYER_ACHIEVEMENT.getValues()) {
            if (var4.isEnabled()) {
               OffsetDateTime var5 = var1.getEarnDate(var4);
               boolean var6 = var5 != null;
               ItemStack var7 = (var6 ? ConfigValue.gui_achievements_material_earned : ConfigValue.gui_achievements_material_unearned).clone();
               List<String> var8 = var6 ? ConfigValue.gui_achievements_text_earned : ConfigValue.gui_achievements_text_unearned;
               String var9 = var4.getName(var0);
               String var10 = var4.getDescription(var0);
               String var11 = var6 ? StringUtil.formatDate(var5) : "";
               UnaryOperator<String> var12 = var4x -> ChatColor.WHITE + Message.ofString(var4x).withPlaceholder("name", var9).withPlaceholder("description", var10).withPlaceholder("earn-date", var11).done(var0);
               if (!var8.isEmpty()) {
                  ItemBuilder var13 = ItemBuilder.of(var7);
                  var13.name((String)var12.apply((String)var8.get(0)));
                  if (var8.size() >= 2) {
                     var13.lore(var8.stream().skip(1L).map(var12).collect(Collectors.toList()));
                  }

                  var13.build();
               }

               var2.addItem(var7, (var1xx, var2x, var3) -> Sounds.LOBBY_ACHIEVEMENTS_CLICK.play(var0));
            }
         }

         if (ConfigValue.gui_achievements_centered) {
            var2.formatAnyRow(CenterFormat.CENTRALIZED_EVEN);
         }

         ItemStack var14 = ItemBuilder.of(ConfigValue.gui_achievements_backgroundmaterial).cloned().emptyName().build();
         var2.fillSpace(var14);
         return var2;
      }, var1x -> {
         if (BukkitUtil.hasRegisteredListeners(PlayerOpenUIEvent.getHandlerList())) {
            PlayerOpenUIEvent var2 = new PlayerOpenUIEvent(var0, var1x, UIType.ACHIEVEMENTS);
            Bukkit.getPluginManager().callEvent(var2);
            if (var2.isCancelled()) {
               return;
            }
         }

         var1x.open(var0);
      }));
   }
}
