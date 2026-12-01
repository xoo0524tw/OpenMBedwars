package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.arena.team.ArenaAutoTeamDetection;
import de.marcely.bedwars.compat.material.MMaterial;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.config.SkullTexture;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.util.Util;
import de.marcely.bedwars.gui.editor.SetupPage;

public abstract class NormalArenaConfigurePage extends ArenaConfigurePage {
   private int Xg = 2;
   private int Xh = 1;
   private final Set<Team> Xi;
   private final ArenaAutoTeamDetection Xj;

   public NormalArenaConfigurePage(Player var1, Arena var2, @Nullable SetupPage var3, boolean var4) {
      super(var1, var2, var3, var4);
      this.Xg = var2.getPlayersPerTeam();
      this.Xh = var2.getMinPlayers();
      this.Xi = Util.toEnumSet(Team.class, var2.getTeamsHandler().getEnabledTeams());
      this.Xj = new ArenaAutoTeamDetection(var1.getLocation(), this::applyDetectedTeams);
      if (this.Xi.size() < 2) {
         this.Xi.add(Team.RED);
         this.Xi.add(Team.BLUE);
      }
   }

   @Override
   public int getPageHeight() {
      return 5;
   }

   @Override
   public void applyChanges() {
      this.Xb.setPlayersPerTeam(this.Xg);
      this.Xb.setMinPlayers(this.Xh);
      this.Xb.getTeamsHandler().setEnabledTeams(this.Xi);
   }

   @Override
   public void open(Player var1) {
      super.open(var1);
      if (!this.Xj.hasStarted() && this.Xd) {
         this.Xj.run();
      }
   }

   @Override
   public void onClose(Player var1) {
      super.onClose(var1);
      this.Xj.cancel();
   }

   @Override
   protected void draw() {
      this.setItem(SkullTexture.GREEN_PLUS.createItemBuilder().name(ChatColor.GREEN + "+1").build(), 0, 2, (var1, var2, var3) -> this.setPlayersPerTeam(this.Xg + 1, true));
      this.setPlayersPerTeam(this.Xg, false);
      this.setItem(SkullTexture.RED_MINUS.createItemBuilder().name(ChatColor.RED + "-1").build(), 0, 4, (var1, var2, var3) -> this.setPlayersPerTeam(this.Xg - 1, true));
      this.setItem(SkullTexture.GREEN_PLUS.createItemBuilder().name(ChatColor.GREEN + "+1").build(), 2, 2, (var1, var2, var3) -> this.setMinPlayers(this.Xh + 1, true));
      this.setMinPlayers(this.Xh, false);
      this.setItem(SkullTexture.RED_MINUS.createItemBuilder().name(ChatColor.RED + "-1").build(), 2, 4, (var1, var2, var3) -> this.setMinPlayers(this.Xh - 1, true));

      for (Team var4 : Team.VALUES) {
         this.setTeamEnabled(var4, this.Xi.contains(var4), false);
      }
   }

   private void setPlayersPerTeam(int var1, boolean var2) {
      if (var1 >= 1 && var1 <= 64) {
         this.Xg = var1;
         if (this.Xh > this.Xi.size() * var1) {
            this.setMinPlayers(this.Xi.size() * var1, var2);
         }

         Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
         ItemStack var3 = MMaterial.OAK_SIGN_ITEM
            .toBuilder()
            .maxStackLimit()
            .amount(var1)
            .friendlyDescription(Message.of(Messages.SetupGUI_Configure_PlayersPerTeam2).withPlaceholder("total-max-players", var1 * this.Xi.size()).withPlaceholder("amount", var1).done(this.player), ChatColor.WHITE)
            .build();
         this.setItem(var3, 0, 3);
         if (var2) {
            this.Xj.cancel();
         }
      } else {
         Sounds.SETUPGUI_FAILURE.play(this.player);
      }
   }

   private void setMinPlayers(int var1, boolean var2) {
      if (var1 >= 1 && var1 <= this.Xg * this.Xi.size()) {
         Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
         ItemBuilder var3 = MMaterial.OAK_SIGN_ITEM
            .toBuilder()
            .maxStackLimit()
            .amount(this.Xh = var1)
            .friendlyDescription(Message.of(Messages.SetupGUI_Configure_MinPlayers).withPlaceholder("amount", var1).done(this.player), ChatColor.WHITE);
         if (var1 == 1) {
            var3.name(var3.name() + ChatColor.DARK_RED + ChatColor.BOLD + " !!")
               .addEmptyLore()
               .addLore(StringUtil.wrapLines(StringUtil.splitNewlines(Message.of(Messages.SetupGUI_Configure_MinPlayers_TooLow).done(this.player)), ChatColor.RED))
               .glowing();
         }

         if (var2) {
            this.Xj.cancel();
         }

         this.setItem(var3.build(), 2, 3);
      } else {
         Sounds.SETUPGUI_FAILURE.play(this.player);
      }
   }

   private void setTeamEnabled(Team var1, boolean var2, boolean var3) {
      if (var2) {
         this.Xi.add(var1);
      } else {
         this.Xi.remove(var1);
      }

      if (this.Xh > this.Xi.size() * this.Xg) {
         this.setMinPlayers(this.Xi.size() * this.Xg, var3);
      }

      int var4 = this.countVisibleEnabledTeams();
      int var5 = var1.ordinal();
      int var6;
      int var7;
      if (!var1.isHidden()) {
         var6 = var5 % 5 + 4;
         var7 = var5 / 5 + 2;
         if (var2 && var4 == 15) {
            this.toggleHiddenTeams(false);
         } else if (!var2 && var4 == 14) {
            this.toggleHiddenTeams(true);
         }
      } else {
         List var8 = getHiddenTeams();
         var6 = 3;
         var7 = 4 - var8.indexOf(var1);
      }

      if (var2) {
         ItemStack var9 = MaterialDyeGroup.WOOL
            .createBuilder(var1.getDyeColor())
            .name(
               ""
                  + var1.getBungeeChatColor()
                  + ChatColor.BOLD
                  + var1.getDisplayName(this.player)
                  + ChatColor.WHITE
                  + " ("
                  + ChatColor.GREEN
                  + Message.of(Messages.Enabled).done(this.player)
                  + ChatColor.WHITE
                  + ")"
            )
            .build();
         this.setItem(var9, var6, var7, (var2x, var3x, var4x) -> {
            if (this.Xi.size() <= 2) {
               Sounds.SETUPGUI_FAILURE.play(this.player);
            } else {
               Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
               this.setTeamEnabled(var1, false, true);
            }
         });
      } else {
         if (var1.isHidden() && var4 <= 14) {
            this.setItem((GUIItem)null, var6, var7);
            return;
         }

         ItemStack var10 = ItemBuilder.of(XMaterial.BARRIER)
            .name(
               ""
                  + var1.getBungeeChatColor()
                  + ChatColor.BOLD
                  + var1.getDisplayName(this.player)
                  + ChatColor.WHITE
                  + " ("
                  + ChatColor.RED
                  + Message.of(Messages.Disabled).done(this.player)
                  + ChatColor.WHITE
                  + ")"
            )
            .build();
         this.setItem(var10, var6, var7, (var2x, var3x, var4x) -> {
            Sounds.SETUPGUI_CLICK_SWITCH.play(this.player);
            this.setTeamEnabled(var1, true, true);
         });
      }

      if (var3) {
         this.Xj.cancel();
      }
   }

   private void toggleHiddenTeams(boolean var1) {
      if (var1) {
         List var5 = getHiddenTeams();

         for (int var6 = 0; var6 < var5.size(); var6++) {
            Team var4 = (Team)var5.get(var6);
            if (!this.Xi.contains(var4)) {
               this.setItem((GUIItem)null, 3, 4 - var6);
            }
         }
      } else {
         for (Team var3 : getHiddenTeams()) {
            this.setTeamEnabled(var3, this.Xi.contains(var3), false);
         }
      }
   }

   private int countVisibleEnabledTeams() {
      return (int)this.Xi.stream().filter(var0 -> !var0.isHidden()).count();
   }

   private void applyDetectedTeams(Set<Team> var1) {
      for (Team var3 : var1) {
         this.setTeamEnabled(var3, true, false);
      }

      for (Team var5 : this.Xi) {
         if (!var1.contains(var5)) {
            this.setTeamEnabled(var5, false, false);
         }
      }

      Message.of(Messages.SetupGUI_Configure_Auto_Detect_Teams_Complete).withPlaceholder("amount", var1.size()).send(this.player);
   }

   private static List<Team> getHiddenTeams() {
      return Arrays.stream(Team.VALUES).filter(Team::isHidden).collect(Collectors.toList());
   }
}
