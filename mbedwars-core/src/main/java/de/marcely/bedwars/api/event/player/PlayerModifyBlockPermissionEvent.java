package de.marcely.bedwars.api.event.player;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.event.arena.ArenaEvent;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerEvent;

public class PlayerModifyBlockPermissionEvent extends PlayerEvent implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Block block;
   private final BlockEvent bukkitEvent;
   private byte bitset = 0;

   public PlayerModifyBlockPermissionEvent(Player var1, Arena var2, Block var3, @Nullable BlockEvent var4) {
      super(var1);
      this.arena = var2;
      this.block = var3;
      this.bukkitEvent = var4;
   }

   public Arena getArena() {
      return this.arena;
   }

   @Nullable
   public BlockEvent getBukkitEvent() {
      return this.bukkitEvent;
   }

   public Block getBlock() {
      return this.block;
   }

   public boolean isPlaceEvent() {
      return this.bukkitEvent instanceof BlockPlaceEvent;
   }

   public boolean isBreakEvent() {
      return this.bukkitEvent instanceof BlockBreakEvent;
   }

   public boolean isIssuePresent(PlayerModifyBlockPermissionEvent.Issue var1) {
      Validate.notNull(var1, "issue");
      return (this.bitset & 1 << var1.ordinal()) != 0;
   }

   public void setIssuePresent(PlayerModifyBlockPermissionEvent.Issue var1, boolean var2) {
      Validate.notNull(var1, "issue");
      if (var2) {
         this.bitset = (byte)(this.bitset | 1 << var1.ordinal());
      } else {
         this.bitset = (byte)(this.bitset & ~(1 << var1.ordinal()));
      }
   }

   public boolean hasIssues() {
      return this.bitset != 0;
   }

   public void removeIssues() {
      this.bitset = 0;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   public enum Issue {
      INSIDE_NON_BUILD_RADIUS,
      NON_PLAYER_PLACED,
      BLACKLISTED_MATERIAL,
      OUTSIDE_ARENA,
      PLUGIN;
   }
}
