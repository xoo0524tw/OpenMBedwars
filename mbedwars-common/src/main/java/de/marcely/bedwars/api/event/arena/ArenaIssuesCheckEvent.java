package de.marcely.bedwars.api.event.arena;

import de.marcely.bedwars.api.arena.Arena;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import de.marcely.bedwars.tools.Validate;
import java.util.Set;
import lombok.Generated;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ArenaIssuesCheckEvent extends Event implements ArenaEvent {
   private static final HandlerList HANDLERS = new HandlerList();
   private final Arena arena;
   private final Set<ArenaIssuesCheckEvent.Issue> issues;
   private final CommandSender sender;
   private final CommandSenderWrapper senderWrapped;

   public ArenaIssuesCheckEvent(Arena var1, Set<ArenaIssuesCheckEvent.Issue> var2, @Nullable CommandSenderWrapper var3) {
      this.arena = var1;
      this.issues = var2;
      this.sender = var3 != null ? var3.getCommandSender() : null;
      this.senderWrapped = var3;
   }

   public boolean hasIssues() {
      return !this.issues.isEmpty();
   }

   public Set<ArenaIssuesCheckEvent.Issue> getIssues() {
      return this.issues;
   }

   public void addIssue(ArenaIssuesCheckEvent.Issue var1) {
      Validate.notNull(var1, "issue");
      this.issues.add(var1);
   }

   public boolean removeIssue(ArenaIssuesCheckEvent.Issue var1) {
      Validate.notNull(var1, "issue");
      return this.issues.remove(var1);
   }

   public void removeIssues() {
      this.issues.clear();
   }

   @Nullable
   public CommandSender getSender() {
      return this.sender;
   }

   @Nullable
   public CommandSenderWrapper getSenderWrapped() {
      return this.senderWrapped;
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

   public static class Issue {
      private final String message;
      private final String detail;
      private final ArenaIssuesCheckEvent.IssueType type;

      public Issue(String var1, @Nullable String var2) {
         this(var1, var2, null);
      }

      public Issue(String var1, @Nullable ArenaIssuesCheckEvent.IssueType var2) {
         this(var1, null, var2);
      }

      public Issue(String var1, @Nullable String var2, @Nullable ArenaIssuesCheckEvent.IssueType var3) {
         this.message = var1;
         this.detail = var2;
         this.type = var3 != null ? var3 : ArenaIssuesCheckEvent.IssueType.PLUGIN;
      }

      public String getMessage() {
         return this.message;
      }

      @Nullable
      public String getDetail() {
         return this.detail;
      }

      public ArenaIssuesCheckEvent.IssueType getType() {
         return this.type;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof ArenaIssuesCheckEvent.Issue)) {
            return false;
         }

         ArenaIssuesCheckEvent.Issue var2 = (ArenaIssuesCheckEvent.Issue)var1;
         if (!var2.canEqual(this)) {
            return false;
         }

         String var3 = this.getMessage();
         String var4 = var2.getMessage();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            String var5 = this.getDetail();
            String var6 = var2.getDetail();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               ArenaIssuesCheckEvent.IssueType var7 = this.getType();
               ArenaIssuesCheckEvent.IssueType var8 = var2.getType();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      @Generated
      protected boolean canEqual(Object var1) {
         return var1 instanceof ArenaIssuesCheckEvent.Issue;
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         String var3 = this.getMessage();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         String var4 = this.getDetail();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         ArenaIssuesCheckEvent.IssueType var5 = this.getType();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }
   }

   public enum IssueType {
      MISSING_TEAM_BED,
      MISSING_TEAM_SPAWN,
      MISSING_LOBBY,
      MISSING_GAME_DONE_LOCATION,
      MISSING_GAME_WORLD,
      MISSING_CORNERS,
      REGION_GREATER_THAN_WORLD_MAX_HEIGHT,
      REGION_LESS_THAN_WORLD_MIN_HEIGHT,
      GAME_WORLD_IS_MAIN_WORLD,
      GAME_WORLD_NOT_LOADED,
      MATCH_AREA_COLLIDES,
      MATCH_AREA_INTERFERES_GAME_DONE_LOCATION,
      PLUGIN;

      @Nullable
      public Message getMessage() {
         switch (this) {
            case MISSING_TEAM_BED:
               return Message.buildByKey("CrashMessage_MissingBed");
            case MISSING_TEAM_SPAWN:
               return Message.buildByKey("CrashMessage_MissingTeamSpawn");
            case MISSING_LOBBY:
               return Message.buildByKey("CrashMessage_MissingLobbyLocation");
            case MISSING_GAME_DONE_LOCATION:
               return Message.buildByKey("CrashMessage_MissingGameDoneLocation");
            case MISSING_GAME_WORLD:
               return Message.buildByKey("CrashMessage_MissingGameWorld");
            case MISSING_CORNERS:
               return Message.buildByKey("CrashMessage_MissingCorners");
            case REGION_GREATER_THAN_WORLD_MAX_HEIGHT:
               return Message.buildByKey("CrashMessage_UpperCornerOutOfBounds");
            case REGION_LESS_THAN_WORLD_MIN_HEIGHT:
               return Message.buildByKey("CrashMessage_LowerCornerOutOfBounds");
            case GAME_WORLD_IS_MAIN_WORLD:
               return Message.buildByKey("CrashMessage_WorldTypeArenaInMainWorld");
            case GAME_WORLD_NOT_LOADED:
               return Message.buildByKey("CrashMessage_NotLoadedGameWorld");
            case MATCH_AREA_COLLIDES:
               return Message.buildByKey("CrashMessage_MatchAreaColliding");
            case MATCH_AREA_INTERFERES_GAME_DONE_LOCATION:
               return Message.buildByKey("CrashMessage_GameDoneLocationInterfering");
            default:
               return null;
         }
      }

      public ArenaIssuesCheckEvent.Issue construct(@Nullable CommandSenderWrapper var1) {
         return this.construct(var1, null);
      }

      public ArenaIssuesCheckEvent.Issue construct(@Nullable CommandSenderWrapper var1, @Nullable String var2) {
         Message var3 = this.getMessage();
         if (var3 == null) {
            throw new IllegalStateException("You may not construct an issue for " + this.name() + " using this method");
         } else {
            return new ArenaIssuesCheckEvent.Issue(this.getMessage().done(var1), var2, this);
         }
      }
   }
}
