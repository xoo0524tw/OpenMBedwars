package de.marcely.bedwars.arena.regen;

import de.marcely.bedwars.api.arena.ArenaStatus;
import de.marcely.bedwars.api.event.arena.ArenaSaveBlocksStopEvent;
import de.marcely.bedwars.tools.CommandSenderWrapper;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import de.marcely.bedwars.arena.Arena;
import de.marcely.bedwars.message.Message;
import de.marcely.bedwars.message.Messages;

public final class SaveBlocksOperation {
   private final Arena arena;
   private final CommandSenderWrapper executor2;
   private final boolean successMessage;
   private final boolean isAuto;
   private final Consumer<SaveBlocksOperation> callback;
   private boolean didEta;
   private Instant start;
   private Regenerator regenerator;
   private SaveBlocksOperation.SaveResult result;

   public void run() {
      if (this.arena.getStatus() != ArenaStatus.STOPPED) {
         this.complete(SaveBlocksOperation.SaveResult.FAILED_NOT_STOPPED);
      } else if (this.arena.isSavingBlocks()) {
         this.complete(SaveBlocksOperation.SaveResult.FAILED_ALREADY_RUNNING);
      } else if (this.arena.getCloneInfo().isClone()) {
         this.complete(SaveBlocksOperation.SaveResult.FAILED_ARENA_IS_CLONED);
      } else {
         this.arena.setSavingBlocks(true);
         this.start = Instant.now();
         this.regenerator = Regenerator.create(this.arena.getRegenerationType(), this.arena, null);
         if (this.regenerator == null) {
            this.complete(SaveBlocksOperation.SaveResult.FAILED_NO_REGENERATOR);
         } else {
            try {
               this.regenerator.saveBlocks(this);
            } catch (Exception var2) {
               var2.printStackTrace();
               this.complete(SaveBlocksOperation.SaveResult.UNKNOWN);
            }
         }
      }
   }

   public void complete(SaveBlocksOperation.SaveResult var1) {
      this.result = var1;
      this.arena.setSavingBlocks(false);
      if (var1 == SaveBlocksOperation.SaveResult.SUCCESS) {
         this.arena.getRegenDurationsHistory().clear();
         this.arena.save();
      }

      Bukkit.getPluginManager()
         .callEvent(
            new ArenaSaveBlocksStopEvent(this.arena.getApiArena(), this.regenerator.getFile(), Duration.between(Instant.now(), this.start), this.executor2, var1 == SaveBlocksOperation.SaveResult.SUCCESS)
         );
      if (this.executor2 != null) {
         this.sendResultMessage();
      }

      if (this.callback != null) {
         this.callback.accept(this);
      }
   }

   private void sendResultMessage() {
      Messages var1 = null;
      switch (this.result) {
         case SUCCESS:
            if (this.successMessage) {
               if (!this.isAuto) {
                  var1 = Messages.Saved_Arena;
               } else {
                  var1 = Messages.Arena_AutoSavedBlocks;
               }
            }
            break;
         case FAILED_WORLDPLAYERS:
            var1 = Messages.SaveBlocks_Fail_Players;
            break;
         case FAILED_NO_REGENERATOR:
         default:
            var1 = Messages.SaveBlocks_Fail_Unknown;
            break;
         case FAILED_ALREADY_RUNNING:
            var1 = Messages.SaveBlocks_Fail_AlreadyRunning;
            break;
         case FAILED_NOT_STOPPED:
            var1 = Messages.SaveBlocks_Fail_NotStopped;
      }

      if (var1 != null) {
         Message.of(var1).withPlaceholder("arena", this.arena.getName()).withPlaceholder("type", this.result.name()).send(this.executor2);
      }
   }

   public void notifyEstimatedTime(long var1) {
      if (this.executor2 != null) {
         if (var1 >= 2000L && !this.didEta) {
            this.didEta = true;
            Message.of(Messages.SaveBlocks_Start).withPlaceholder("arena", this.arena.getName()).withPlaceholder("time", "~" + var1 / 1000L + "s").send(this.executor2);
         }
      }
   }

   @Generated
   public SaveBlocksOperation(
      Arena var1,
      CommandSenderWrapper var2,
      boolean var3,
      boolean var4,
      Consumer<SaveBlocksOperation> var5,
      boolean var6,
      Instant var7,
      Regenerator var8,
      SaveBlocksOperation.SaveResult var9
   ) {
      this.arena = var1;
      this.executor2 = var2;
      this.successMessage = var3;
      this.isAuto = var4;
      this.callback = var5;
      this.didEta = var6;
      this.start = var7;
      this.regenerator = var8;
      this.result = var9;
   }

   @Generated
   public static SaveBlocksOperation.SaveBlocksOperationBuilder builder() {
      return new SaveBlocksOperation.SaveBlocksOperationBuilder();
   }

   @Generated
   public SaveBlocksOperation.SaveResult getResult() {
      return this.result;
   }

   @Generated
   public static class SaveBlocksOperationBuilder {
      @Generated
      private Arena arena;
      @Generated
      private CommandSenderWrapper executor;
      @Generated
      private boolean successMessage;
      @Generated
      private boolean isAuto;
      @Generated
      private Consumer<SaveBlocksOperation> callback;
      @Generated
      private boolean didEta;
      @Generated
      private Instant start;
      @Generated
      private Regenerator regenerator;
      @Generated
      private SaveBlocksOperation.SaveResult result;

      @Generated
      public SaveBlocksOperationBuilder() {
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder arena(Arena var1) {
         this.arena = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder executor(CommandSenderWrapper var1) {
         this.executor = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder successMessage(boolean var1) {
         this.successMessage = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder isAuto(boolean var1) {
         this.isAuto = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder callback(Consumer<SaveBlocksOperation> var1) {
         this.callback = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder didETA(boolean var1) {
         this.didEta = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder start(Instant var1) {
         this.start = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder regenerator(Regenerator var1) {
         this.regenerator = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation.SaveBlocksOperationBuilder result(SaveBlocksOperation.SaveResult var1) {
         this.result = var1;
         return this;
      }

      @Generated
      public SaveBlocksOperation build() {
         return new SaveBlocksOperation(this.arena, this.executor, this.successMessage, this.isAuto, this.callback, this.didEta, this.start, this.regenerator, this.result);
      }

      @Generated
      @Override
      public String toString() {
         return "SaveBlocksOperation.SaveBlocksOperationBuilder(arena="
            + this.arena
            + ", executor="
            + this.executor
            + ", successMessage="
            + this.successMessage
            + ", isAuto="
            + this.isAuto
            + ", callback="
            + this.callback
            + ", didETA="
            + this.didEta
            + ", start="
            + this.start
            + ", regenerator="
            + this.regenerator
            + ", result="
            + this.result
            + ")";
      }
   }

   public enum SaveResult {
      SUCCESS,
      FAILED_WORLDPLAYERS,
      FAILED_NO_REGENERATOR,
      FAILED_ALREADY_RUNNING,
      FAILED_NOT_STOPPED,
      FAILED_ARENA_IS_CLONED,
      FAILED_IS_MAIN_WORLD,
      UNKNOWN;
   }
}
