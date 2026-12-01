package de.marcely.bedwars.gui.item.handler;

import de.marcely.bedwars.util.collection.WeakMetadataStore.Key;
import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.arena.RegenerationType;
import de.marcely.bedwars.api.event.arena.ArenaVotingPoolUpdateEvent;
import de.marcely.bedwars.api.event.player.PlayerArenaVoteEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent;
import de.marcely.bedwars.api.event.player.PlayerQuitArenaEvent;
import de.marcely.bedwars.api.event.player.PlayerOpenUIEvent.UIType;
import de.marcely.bedwars.api.game.lobby.LobbyItem;
import de.marcely.bedwars.api.game.lobby.LobbyItemHandlerType;
import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import de.marcely.bedwars.tools.ItemBuilder;
import de.marcely.bedwars.tools.gui.CenterFormat;
import de.marcely.bedwars.tools.gui.GUI;
import de.marcely.bedwars.tools.gui.type.ChestGUI;
import java.util.Collection;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class VoteArenaItemHandler extends DefaultLobbyItemHandler implements Listener {
   public VoteArenaItemHandler() {
      super(LobbyItemHandlerType.VOTE_ARENA);
      Bukkit.getPluginManager().registerEvents(this, MBedwars.instance);
   }

   @Override
   public void handleUse(Player var1, Arena var2, LobbyItem var3) {
      Sounds.LOBBY_VOTEARENA_OPEN.play(var1);
      this.openVoteGUI(var2, var1);
   }

   @Override
   public boolean isVisible(Player var1, Arena var2, LobbyItem var3) {
      de.marcely.bedwars.arena.Arena var4 = (de.marcely.bedwars.arena.Arena)var2.getNative();
      return var4.getRegenerationType() == RegenerationType.VOTING;
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void onPlayerQuitArena(PlayerQuitArenaEvent var1) {
      Arena var2 = var1.getArena();
      if (var2.getStatus() == ArenaStatus.LOBBY && var2.getVoting() != null) {
         if (var2.getVoting().getChoice(var1.getPlayer()) != null) {
            this.refreshOpenGUIs(var2);
         }
      }
   }

   @EventHandler
   public void onVotingPoolUpdate(ArenaVotingPoolUpdateEvent var1) {
      Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.refreshOpenGUIs(var1.getArena()), 1L);
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onPlayerVote(PlayerArenaVoteEvent var1) {
      Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> this.refreshOpenGUIs(var1.getArena()), 1L);
   }

   private void openVoteGUI(Arena var1, Player var2) {
      ChestGUI var3 = new ChestGUI(1, Message.of(Messages.GUI_VoteArena_Title).done(var2));
      Arena var4 = var1.getVoting().getChoice(var2);
      if (BukkitUtil.hasRegisteredListeners(PlayerOpenUIEvent.getHandlerList())) {
         PlayerOpenUIEvent var5 = new PlayerOpenUIEvent(var2, var3, UIType.LOBBY_VOTE_ARENA);
         Bukkit.getPluginManager().callEvent(var5);
         if (var5.isCancelled()) {
            return;
         }
      }

      new VoteArenaItemHandler.VoteArenaGUI(var2).populate(var1, var2, var4).open(var2);
   }

   private void refreshOpenGUIs(Arena var1) {
      for (Player var3 : var1.getPlayers()) {
         GUI var4 = (GUI)Service.weakMetadataStore.get(var3, Key.OPEN_GUI);
         if (var4 instanceof VoteArenaItemHandler.VoteArenaGUI) {
            this.openVoteGUI(var1, var3);
         }
      }
   }

   public static final class VoteArenaGUI extends ChestGUI {
      public VoteArenaGUI(Player var1) {
         super(1, Message.of(Messages.GUI_VoteArena_Title).done(var1));
      }

      public VoteArenaItemHandler.VoteArenaGUI populate(Arena var1, Player var2, Arena var3) {
         Collection<Arena> var4 = var1.getVoting().getActivePool();
         int var5 = Math.max(var4.size(), ConfigValue.arenavoting_maxarenas);

         for (Arena var7 : var4) {
            Collection var8 = var1.getVoting().getVoters(var7);
            ItemBuilder var9 = ItemBuilder.of(var7.getIcon())
               .addLore("" + ChatColor.YELLOW + var7.getEnabledTeams().size() + ChatColor.GOLD + "x" + ChatColor.YELLOW + var7.getPlayersPerTeam())
               .addLore(ChatColor.GOLD + Message.of(Messages.ArenaVoting_MinPlayers).done(var2) + " " + ChatColor.YELLOW + var7.getMinPlayers())
               .addEmptyLore()
               .addLore(Message.of(Messages.GUI_VoteArena_Votes).withPlaceholder("number", "" + var8.size()).done(var2));
            if (var3 == var7) {
               var9.glowing();
            }

            this.addItem(var9.build(), (var4x, var5x, var6) -> {
               if (var7 == var3) {
                  Sounds.LOBBY_VOTEARENA_ALREADYVOTED.play(var2);
               } else if (var1.getVoting().setChoice(var2, var7)) {
                  Sounds.LOBBY_VOTEARENA_VOTE.play(var2);
               }
            });
         }

         for (int var10 = 0; var10 < ConfigValue.arenavoting_maxarenas - var5; var10++) {
            ItemStack var11 = ItemBuilder.of(XMaterial.RED_STAINED_GLASS_PANE).name(ChatColor.RED + "乂").build();
            this.addItem(var11, (var1x, var2x, var3x) -> Sounds.LOBBY_VOTEARENA_NOTVOTEABLE.play(var2));
         }

         this.formatAnyRow(CenterFormat.ALIGNED);
         this.fillSpace(ItemBuilder.of(XMaterial.WHITE_STAINED_GLASS_PANE).emptyName().build());
         return this;
      }
   }
}
