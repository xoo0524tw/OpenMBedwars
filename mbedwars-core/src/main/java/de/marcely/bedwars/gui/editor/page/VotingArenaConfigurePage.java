package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.ScrollableItems;
import de.marcely.bedwars.tools.gui.ClickListener.Silent;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.handler.ArenaVotingHandler;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.SetupPage;

public abstract class VotingArenaConfigurePage extends ArenaConfigurePage {
   private int maxPlayers;
   private final ScrollableItems Xk = new ScrollableItems(this, 0, 8, 5, 5);

   public VotingArenaConfigurePage(Player var1, Arena var2, @Nullable SetupPage var3, boolean var4) {
      super(var1, var2, var3, var4);
      this.maxPlayers = var2.getPlayersPerTeam();
      this.Xk.setDefaultPageChangeItems(var1);
   }

   @Override
   protected int getPageHeight() {
      return 6;
   }

   @Override
   public void applyChanges() {
      this.Xb.setPlayersPerTeam(this.maxPlayers);
   }

   @Override
   protected void draw() {
      this.setItem(SkullTexture.GREEN_PLUS.createItemBuilder().name(ChatColor.GREEN + "+1").build(), 5, 3, (var1x, var2x, var3x) -> this.setMaxPlayers(this.maxPlayers + 1));
      this.setItem(SkullTexture.RED_MINUS.createItemBuilder().name(ChatColor.RED + "-1").build(), 3, 3, (var1x, var2x, var3x) -> this.setMaxPlayers(Math.max(this.maxPlayers - 1, 2)));
      int var1 = this.maxPlayers;
      this.maxPlayers = -1;
      this.setMaxPlayers(var1);
      ItemStack var2 = ItemBuilder.of(XMaterial.GRAY_STAINED_GLASS_PANE).emptyName().build();

      for (int var3 = 0; var3 < 9; var3++) {
         if (var3 != 4) {
            this.setItem(var2, var3, 4);
         }
      }

      this.setItem(ItemBuilder.of(XMaterial.HOPPER).name(Message.of(Messages.SetupGUI_Configure_ArenasBelowInPool).done(this.player)).build(), 4, 4);
   }

   private void setMaxPlayers(int var1) {
      if (this.maxPlayers != var1) {
         this.maxPlayers = var1;
         Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
         ItemStack var2 = MMaterial.OAK_SIGN_ITEM.toBuilder().name(Message.of(Messages.SetupGUI_Configure_TotalPlayers).withPlaceholder("amount", var1).done(this.player)).maxStackLimit().amount(var1).build();
         this.setItem(var2, 4, 3);
         this.refreshPoolPreview();
      }
   }

   private void refreshPoolPreview() {
      List<Arena> var1 = ArenaVotingHandler.getArenasWithMaxPlayers(this.maxPlayers).stream().map(var0 -> (Arena)var0.getNative()).collect(Collectors.toList());
      this.Xk.disableRedraw();
      this.Xk.getItems().clear();
      this.Xk
         .getItems()
         .addAll(
            var1.stream()
               .map(var0 -> ItemBuilder.of(var0.getIcon()).name(ChatColor.WHITE + var0.getName()).build())
               .map(var0 -> new GUIItem(var0, Silent.INSTANCE))
               .collect(Collectors.toList())
         );
      this.Xk.draw();
      if (var1.isEmpty()) {
         ItemStack var2 = ItemBuilder.of(XMaterial.BARRIER).name(Message.of(Messages.SetupGUI_Configure_NoArenasInPool).done(this.player)).build();
         this.setItem(var2, 4, 5);
      }
   }
}
