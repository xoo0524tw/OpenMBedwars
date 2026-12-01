package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.Arrays;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.spawner.DropType;
import de.marcely.bedwars.arena.spawner.Spawner;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.gui.editor.SetupPage;

public final class ArenaEditorSpawnerSubPage extends ArenaEditorSubPage {
   private final Arena arena;
   private final DropType dropType;

   public ArenaEditorSpawnerSubPage(Player var1, Arena var2, @Nullable SetupPage var3, DropType var4) {
      super(var1, var2.getApiArena(), var3, var4.getName(var1));
      this.arena = var2;
      this.dropType = var4;
   }

   @Override
   protected int getPageHeight() {
      return 3;
   }

   @Override
   public boolean isValid() {
      return super.isValid() && Registry.DROP_TYPE.containsValue(this.dropType);
   }

   @Override
   protected void draw() {
      this.setItem(ItemBuilder.of(this.dropType.getIcon()).name(this.dropType.getName(this.player)).build(), 8, 0);
      byte var1 = 10;
      ItemStack var2 = ItemBuilder.of(XMaterial.DROPPER)
         .name(Message.of(Messages.SetupGUI_SpawnerButton_ObtainItems).withPlaceholder("amount", 10).withPlaceholder("spawner", this.dropType.getName(this.player)).done(this.player))
         .build();
      this.setItem(var2, 1, 2, (var1x, var2x, var3x) -> this.runArenaCommand(this.arena.getName(), "spawner give", this.dropType.getId(), "10"));
      ItemStack var4 = SkullTexture.GREEN_PLUS
         .createItemBuilder()
         .friendlyDescription(Message.of(Messages.SetupGUI_SpawnerButton_Add).withPlaceholder("spawner", this.dropType.getName(this.player)).done(this.player), ChatColor.GRAY)
         .build();
      this.setItem(var4, 3, 2, (var1x, var2x, var3x) -> {
         if (this.arena.getGameWorld() == null) {
            Sounds.SETUPGUI_FAILURE.play(this.player);
            this.arena.sendWorldProblemHint(this.player);
         } else {
            List var4x = Service.arenasContainer.getArenasAt(this.player.getLocation());
            if (var4x.size() == 1 && var4x.get(0) == this.arena) {
               Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
               this.runArenaCommand(this.arena.getName(), "spawner add", this.dropType.getId());
            } else {
               Sounds.SETUPGUI_FAILURE.play(this.player);
               Message.of(Messages.NotInsideArena).withPlaceholder("arena", this.arena.getName()).send(this.player);
            }
         }
      });
      var1 = 5;
      byte var7 = 2;
      ItemStack var3 = SkullTexture.RED_MINUS
         .createItemBuilder()
         .friendlyDescription(Message.of(Messages.SetupGUI_SpawnerButton_RemoveNearbySpawners).withPlaceholder("spawner", this.dropType.getName(this.player)).done(this.player), ChatColor.GRAY)
         .build();
      this.setItem(var3, 5, 2, (var1x, var2x, var3x) -> {
         GUIItem var4x = this.getItem(5, 2);
         this.requestConfirmation("SP2", var4x.getItem(), var2xx -> this.setItem(new GUIItem(var2xx, var4x.getListener()), 5, 2), () -> {
            Spawner[] var1xx = this.arena.getSpawnersAt(this.player.getLocation());
            Arrays.stream(var1xx).filter(var1xxx -> var1xxx.getInternalDropType().equals(this.dropType)).forEach(var0 -> var0.remove());
            this.arena.save();
            Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
            Message.of(Messages.Removed_Spawners).withPlaceholder("number", StringUtil.formatNumber(var1xx.length)).withPlaceholder("arena", this.arena.getName()).send(this.player);
         });
      });
      var1 = 7;
      byte var8 = 2;
      var3 = ItemBuilder.of(XMaterial.BARRIER).name(Message.of(Messages.SetupGUI_SpawnerButton_RemoveAll).withPlaceholder("spawner", this.dropType.getName(this.player)).done(this.player)).build();
      this.setItem(
         var3,
         7,
         2,
         (var1x, var2x, var3x) -> {
            GUIItem var4x = this.getItem(7, 2);
            this.requestConfirmation(
               "SP1",
               var4x.getItem(),
               var2xx -> this.setItem(new GUIItem(var2xx, var4x.getListener()), 7, 2),
               () -> this.runArenaCommand(this.arena.getName(), "spawner removeall", "%s", this.dropType.getId())
            );
         }
      );
   }
}
