package de.marcely.bedwars.hook.replay;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.arena.ArenaStatusChangeEvent;
import java.time.LocalDateTime;
import java.util.IdentityHashMap;
import java.util.Map;
import me.jumper251.replay.api.ReplayAPI;
import me.jumper251.replay.replaysystem.Replay;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.util.StringUtil;
import de.marcely.bedwars.hook.HookTarget;
import de.marcely.bedwars.hook.PluginHook;

public final class AdvancedReplay extends PluginHook implements Listener {
   private final Map<Arena, Replay> activeReplays = new IdentityHashMap<>();

   @Override
   public HookTarget getTarget() {
      return HookTarget.AdvancedReplay;
   }

   @Override
   public void onEnable(Plugin var1) {
      Bukkit.getServer().getPluginManager().registerEvents(this, MBedwars.instance);
   }

   @Override
   public void onDisable() {
      HandlerList.unregisterAll(this);

      for (Replay var2 : this.activeReplays.values()) {
         if (var2.isRecording()) {
            var2.getRecorder().stop(true);
         }
      }

      this.activeReplays.clear();
   }

   @EventHandler
   public void onArenaStatusChange(ArenaStatusChangeEvent var1) {
      Arena var2 = (Arena)var1.getArena().getNative();
      this.stopRecording(var2);
      if (var1.getNewStatus() == ArenaStatus.RUNNING && var2.getCloneInfo().isRoot()) {
         this.startRecording(var2);
      }
   }

   private void startRecording(Arena var1) {
      if (var1.getPlayersCount() != 0) {
         LocalDateTime var2 = LocalDateTime.now();
         String var3 = "mbw_" + var1.getName() + "_" + StringUtil.formatDate(var2) + "_" + var2.getHour() + ":" + var2.getMinute();
         Replay var4 = ReplayAPI.getInstance()
            .recordReplay(var3, (CommandSender)var1.getPlayersHandler().getAll().iterator().next(), var1.getPlayersHandler().getAll().stream().toArray(Player[]::new));
         this.activeReplays.put(var1, var4);
      }
   }

   private void stopRecording(Arena var1) {
      Replay var2 = this.activeReplays.get(var1);
      if (var2 != null) {
         if (var2.isRecording()) {
            var2.getRecorder().stop(true);
         }

         this.activeReplays.remove(var1);
      }
   }
}
