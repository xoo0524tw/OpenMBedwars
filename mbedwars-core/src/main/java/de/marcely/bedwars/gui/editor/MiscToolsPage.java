package de.marcely.bedwars.gui.editor;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.regen.region.RegionEdit;
import de.marcely.bedwars.arena.regen.region.RegionEditPlayer;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class MiscToolsPage extends MainPage.TabPage {
   public MiscToolsPage(MainPage var1, Player var2) {
      super(var1, var2);
   }

   @Override
   public void render() {
      this.Yb.setHeight(5);
      this.Yb
         .setItem(
            ItemBuilder.of(XMaterial.VILLAGER_SPAWN_EGG).friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_Spawn_Dealer).done(this.Yc), ChatColor.GRAY).build(),
            1,
            3,
            (var1x, var2, var3) -> this.Yb.runCommand("spawn dealer")
         );
      this.Yb
         .setItem(
            ItemBuilder.of(XMaterial.COW_SPAWN_EGG).friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_Spawn_UpgradeDealer).done(this.Yc), ChatColor.GRAY).build(),
            2,
            3,
            (var1x, var2, var3) -> this.Yb.runCommand("spawn upgradedealer")
         );
      this.Yb
         .setItem(
            ItemBuilder.of(XMaterial.CHEST).friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_SetupTool).done(this.Yc), ChatColor.GRAY).build(),
            4,
            3,
            (var1x, var2, var3) -> {
               this.Yb.runCommand("arena setuptool");
               this.Yc.closeInventory();
            }
         );
      this.Yb
         .setItem(
            ItemBuilder.of(XMaterial.COMPASS).friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_DisplayArenasAtPos).done(this.Yc), ChatColor.GRAY).build(),
            4,
            4,
            (var1x, var2, var3) -> {
               String var4 = Service.arenasContainer.getArenasAt(this.Yc.getLocation()).stream().<CharSequence>map(Arena::getName).collect(Collectors.joining(", "));
               if (var4.isEmpty()) {
                  Sounds.SETUPGUI_FAILURE.play(this.Yc);
                  Message.of(Messages.IdentifyArena_None).send(this.Yc);
               } else {
                  Sounds.SETUPGUI_SUCCESS.play(this.Yc);
                  Message.of(Messages.IdentifyArena_Found).withPlaceholder("arena", var4).send(this.Yc);
               }
            }
         );
      Consumer<Integer> var1 = var1x -> {
         Location var2 = this.Yc.getLocation();
         RegionEditPlayer var3 = ((RegionEdit)Service.hookManager.getHook(RegionEdit.class)).getPlayerSelection(this.Yc);
         if (var1x == 1) {
            var3.setPos1(var2);
         } else {
            var3.setPos2(var2);
         }

         Sounds.SETUPGUI_CLICK_PRIMARY.play(this.Yc);
         Message.of(Messages.WorldEdit_Changed).withPlaceholder("id", var1x).withPlaceholder("x", "" + var2.getBlockX()).withPlaceholder("y", "" + var2.getBlockY()).withPlaceholder("z", "" + var2.getBlockZ()).send(this.Yc);
      };
      this.Yb
         .setItem(
            SkullTexture.NUMBER_SLICK_1.createItemBuilder().friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_SetCorner_1).done(this.Yc), ChatColor.GRAY).build(),
            6,
            3,
            (var1x, var2, var3) -> var1.accept(1)
         );
      this.Yb
         .setItem(
            SkullTexture.NUMBER_SLICK_2.createItemBuilder().friendlyDescription(ChatColor.WHITE + Message.of(Messages.SetupGUI_MiscTools_SetCorner_2).done(this.Yc), ChatColor.GRAY).build(),
            7,
            3,
            (var1x, var2, var3) -> var1.accept(2)
         );
   }
}
