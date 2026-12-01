package de.marcely.bedwars.gui.editor.page;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.GUIItem;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.compat.material.MaterialDyeGroup;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.gui.editor.SetupPage;

public final class ArenaEditorTeamSubPage extends ArenaEditorSubPage {
   private final Arena arena;
   private final Team team;

   public ArenaEditorTeamSubPage(Player var1, Arena var2, @Nullable SetupPage var3, Team var4) {
      super(var1, var2.getApiArena(), var3, var4.getDisplayName(var1));
      this.arena = var2;
      this.team = var4;
   }

   @Override
   protected int getPageHeight() {
      return 3;
   }

   @Override
   public boolean isValid() {
      return super.isValid() && this.arena.getTeamsHandler().getEnabledTeams().contains(this.team);
   }

   @Override
   protected void draw() {
      ItemStack var1 = MaterialDyeGroup.WOOL.createBuilder(this.team.getDyeColor()).name(this.team.getBungeeChatColor() + this.team.getDisplayName(this.player)).build();
      this.setItem(var1, 8, 0);
      if (this.arena.getTeamsHandler().getSpawnLocations().containsKey(this.team)) {
         var1 = ItemBuilder.of(XMaterial.ENDER_PEARL)
            .name(Message.of(Messages.SetupGUI_TeamButton_TeleportSpawn).withPlaceholder("team", this.team.getBungeeChatColor() + this.team.getDisplayName(this.player)).done(this.player))
            .build();
         this.setItem(var1, 1, 2, (var1x, var2x, var3x) -> {
            Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
            this.runArenaCommand(this.arena.getName(), "team tpspawn", "%s", this.team.name());
         });
      } else {
         this.setItem((GUIItem)null, 1, 2);
      }

      var1 = ItemBuilder.of(MaterialUtil.toItemMaterial(ConfigValue.bed_block.getMaterial()))
         .dye(this.team)
         .friendlyDescription(Message.of(Messages.SetupGUI_TeamButton_ObtainBed).withPlaceholder("team", this.team.getBungeeChatColor() + this.team.getDisplayName(this.player)).done(this.player), ChatColor.GRAY)
         .build();
      this.setItem(var1, 4, 2, (var1x, var2x, var3x) -> {
         Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
         this.runArenaCommand(this.arena.getName(), "team getbed", this.team.name());
      });
      var1 = ItemBuilder.of(XMaterial.SHEEP_SPAWN_EGG)
         .friendlyDescription(Message.of(Messages.SetupGUI_TeamButton_SetSpawn).withPlaceholder("team", this.team.getBungeeChatColor() + this.team.getDisplayName(this.player)).done(this.player), ChatColor.GRAY)
         .build();
      this.setItem(var1, 7, 2, (var1x, var2x, var3x) -> {
         if (this.arena.getGameWorld() == null) {
            Sounds.SETUPGUI_FAILURE.play(this.player);
            this.arena.sendWorldProblemHint(this.player);
         } else {
            List var4x = Service.arenasContainer.getArenasAt(this.player.getLocation());
            if (var4x.size() == 1 && var4x.get(0) == this.arena) {
               Sounds.SETUPGUI_CLICK_PRIMARY.play(this.player);
               this.runArenaCommand(this.arena.getName(), "team setspawn", this.team.name());
            } else {
               Sounds.SETUPGUI_FAILURE.play(this.player);
               Message.of(Messages.NotInsideArena).withPlaceholder("arena", this.arena.getName()).send(this.player);
            }
         }
      });
   }

   @Override
   public void onArenaUpdate(RemoteArena var1, de.marcely.bedwars.event.ArenaUpdateListener.UpdateType var2) {
      super.onArenaUpdate(var1, var2);
      if (super.remoteArena == var1 && var2 == de.marcely.bedwars.event.ArenaUpdateListener.UpdateType.TEAM_SPAWN_SET) {
         this.draw();
      }
   }
}
