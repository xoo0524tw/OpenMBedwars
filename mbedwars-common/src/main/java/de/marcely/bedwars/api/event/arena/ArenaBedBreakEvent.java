package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.arena.BedDestructionInfo.Cause;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.marcely.bedwars.tools.location.ImmutableLocation;
import java.util.function.Function;
import lombok.Generated;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaBedBreakEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Player player;
   private final Team team;
   private final ImmutableLocation bedLocation;
   private final Cause cause;
   private String altDisplayName;
   private ArenaBedBreakEvent.Result result;
   private boolean playSound;
   private boolean sendTitle;
   private boolean sendMessage;
   private Function<Player, Message> messageFunction;

   public ArenaBedBreakEvent(
      Arena var1,
      @Nullable Player var2,
      String var3,
      Team var4,
      Location var5,
      Cause var6,
      ArenaBedBreakEvent.Result var7,
      boolean var8,
      boolean var9,
      boolean var10,
      Function<Player, Message> var11
   ) {
      this.arena = var1;
      this.player = var2;
      this.altDisplayName = var3;
      this.team = var4;
      this.bedLocation = new ImmutableLocation(var5);
      this.cause = var6;
      this.result = var7;
      this.playSound = var8;
      this.sendTitle = var9;
      this.sendMessage = var10;
      this.messageFunction = var11;
   }

   public Team getTeam() {
      return this.team;
   }

   public ImmutableLocation getBedLocation() {
      return this.bedLocation;
   }

   public Cause getCause() {
      return this.cause;
   }

   public ArenaBedBreakEvent.Result getResult() {
      return this.result;
   }

   public void setResult(ArenaBedBreakEvent.Result var1) {
      Validate.notNull(var1, "result");
      this.result = var1;
   }

   public boolean isSendingChatMessage() {
      return this.sendMessage;
   }

   public void setSendingChatMessage(boolean var1) {
      this.sendMessage = var1;
   }

   public Function<Player, Message> getChatMessageFunction() {
      return this.messageFunction;
   }

   public void setChatMessageFunction(Function<Player, Message> var1) {
      Validate.notNull(var1, "functcion");
      this.messageFunction = var1;
   }

   public void setChatMessage(Message var1) {
      Validate.notNull(var1, "message");
      Message var2 = var1.cloneNonUpcyable();
      this.messageFunction = var1x -> var2;
   }

   public boolean isSendingTitle() {
      return this.sendTitle;
   }

   public void setSendingTitle(boolean var1) {
      this.sendTitle = var1;
   }

   public boolean isPlayingSound() {
      return this.playSound;
   }

   public void setPlayingSound(boolean var1) {
      this.playSound = var1;
   }

   public boolean isPlayerCaused() {
      return this.player != null;
   }

   @Nullable
   public Player getPlayer() {
      return this.player;
   }

   public String getAltDisplayName() {
      return this.altDisplayName;
   }

   public void setAltDisplayName(String var1) {
      Validate.notNull(var1, "altDisplayName");
      this.altDisplayName = var1;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public Arena getArena() {
      return this.arena;
   }

   public enum Result {
      DONT_CANCEL,
      IGNORE_STATE_UPDATE,
      CANCEL;
   }
}
