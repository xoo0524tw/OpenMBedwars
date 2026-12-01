package de.marcely.bedwars.gui.setup;

import de.marcely.bedwars.gui.setup.SetupToolSession.HotbarItem.a_;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUIItem;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.MaterialDye;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SetupToolComponentTeamSelection extends SetupToolComponent {
   private Team Yi;

   public SetupToolComponentTeamSelection(SetupToolSession var1) {
      super(var1);
   }

   @Override
   public void onRegister() {
      this.updateItems();
   }

   private void updateItems() {
      Team var1 = this.Yi != null ? this.Yi : Team.WHITE;
      DyeColor var2 = var1.getDyeColor();
      ItemBuilder var3 = MaterialDyeGroup.WOOL.createBuilder(var2);
      if (this.Yi == null) {
         var3.glowing();
      }

      this.setSlot(3, new a_().item(var3.build()).name(Message.of(Messages.SetupTool_SelectTeam)).useListener(this::onInteract));
      if (this.Yi == null) {
         for (int var4 = 4; var4 <= 6; var4++) {
            this.setSlot(var4, this.createSpacerBuilder());
         }
      } else {
         new SetupToolComponentTeam(this.Yd, this.Yi).onRegister();
         new SetupToolComponentDealer(this.Yd).onRegister();
      }
   }

   private void onInteract(PlayerInteractEvent var1) {
      if (var1.getAction() == Action.RIGHT_CLICK_BLOCK || var1.getAction() == Action.RIGHT_CLICK_AIR) {
         Player var2 = this.Yd.getPlayer();
         Arena var3 = this.Yd.getArena();
         List var4 = Arrays.stream(Team.VALUES).filter(var1x -> var3.getTeamsHandler().isTeamEnabled(var1x)).collect(Collectors.toList());
         int var5 = var4.size() > 7 ? 2 : 1;
         int var6 = var5 == 1 ? 4 : 5;
         int var7 = var5 == 1 ? 1 : 0;
         ChestGUI var8 = new ChestGUI(var6, Message.of(Messages.SetupTool_SelectTeam).done(var2));

         for (int var9 = 0; var9 < var4.size(); var9++) {
            Team var10 = (Team)var4.get(var9);
            int var11 = var9 >= 7 ? 2 : 1;
            int var12 = var7 + (var11 == 2 ? 3 : 0);
            int var13 = var9 - (var11 - 1) * 7 + 1;
            GUIItem var14 = new GUIItem(this.buildTeamIcon(var10), (var2x, var3x, var4x) -> this.selectTeam(var10));
            var8.setItem(var14, var13, var12);
            var8.setItem(this.buildTeamStatusIcon(var10), var13, var12 + 1);
         }

         if (var5 == 1) {
            var8.formatRow(1, CenterFormat.CENTRALIZED_EVEN, 1, 7);
            var8.formatRow(2, CenterFormat.CENTRALIZED_EVEN, 1, 7);
         }

         if (var4.size() == 15) {
            var8.formatRow(3, CenterFormat.CENTRALIZED_EVEN);
            var8.formatRow(4, CenterFormat.CENTRALIZED_EVEN);
         }

         Sounds.SETUPGUI_CLICK_PRIMARY.play(var2);
         var8.open(var2);
      }
   }

   private void selectTeam(Team var1) {
      this.Yi = var1;
      this.Yd.getPlayer().closeInventory();
      this.updateItems();
      Sounds.SETUPGUI_CLICK_SWITCH.play(this.Yd.getPlayer());
   }

   private ItemStack buildTeamIcon(Team var1) {
      Player var2 = this.Yd.getPlayer();
      ItemStack var3 = var1.newItemInstance();
      String var5 = "";
      boolean var6 = MaterialDye.isDyeable(var3);
      if (Version.getInfo().getMajorVersion() <= 12 && MaterialUtil.isBed(var3.getType(), false)) {
         var6 = false;
      }

      ItemBuilder var4;
      if (!var6) {
         var4 = MaterialDyeGroup.WOOL.createBuilder(var1.getDyeColor());
      } else {
         var4 = ItemBuilder.of(var3);
      }

      if (this.Yi == var1) {
         var4.glowing();
         var5 = ChatColor.UNDERLINE.toString();
      }

      return var4.name(var1.getBungeeChatColor() + var5 + var1.getDisplayName(var2)).build();
   }

   private ItemStack buildTeamStatusIcon(Team var1) {
      Player var2 = this.Yd.getPlayer();
      Arena var3 = this.Yd.getArena();
      Map<Messages, Boolean> var4 = this.Yd.getManager().getTeamSetupStatus(var3, var1);
      int var5 = (int)var4.values().stream().filter(var0 -> var0).count();
      SkullTexture var6;
      if (var5 == 0) {
         var6 = SkullTexture.RED_BALL;
      } else if (var5 == var4.size()) {
         var6 = SkullTexture.GREEN_BALL;
      } else {
         var6 = SkullTexture.YELLOW_BALL;
      }

      ItemBuilder var7 = var6.createItemBuilder().name("" + ChatColor.DARK_GREEN + var5 + " / " + var4.size());

      for (Entry var9 : var4.entrySet()) {
         StringBuilder var10 = new StringBuilder();
         if ((Boolean)var9.getValue()) {
            var10.append(ChatColor.DARK_GREEN).append("✔ ").append(ChatColor.GREEN);
         } else {
            var10.append(ChatColor.DARK_RED).append("✘ ").append(ChatColor.RED);
         }

         var10.append(Message.of((Messages)var9.getKey()).done(var2));
         var7.addLore(var10.toString());
      }

      return var7.build();
   }
}
