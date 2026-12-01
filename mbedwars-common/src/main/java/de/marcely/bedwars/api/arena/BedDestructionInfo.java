package de.marcely.bedwars.api.arena;

import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import lombok.Generated;
import org.bukkit.entity.Player;

public final class BedDestructionInfo {
   private Team targetTeam;
   private Player destroyer;
   private String destroyerName;
   private boolean isPlayingSound = true;
   private boolean isSendingTitle = true;
   private boolean isSendingMessage = true;
   private BedDestructionInfo.Cause cause = BedDestructionInfo.Cause.PLUGIN;

   private BedDestructionInfo() {
   }

   public Team getTargetTeam() {
      return this.targetTeam;
   }

   public void setTargetTeam(Team var1) {
      Validate.notNull(var1, "team");
      this.targetTeam = var1;
   }

   @Nullable
   public Player getDestroyer() {
      return this.destroyer;
   }

   public void setDestroyer(@Nullable Player var1) {
      this.destroyer = var1;
   }

   @Nullable
   public String getDestroyerName() {
      return this.destroyerName;
   }

   public void setDestroyerName(@Nullable String var1) {
      this.destroyerName = var1;
   }

   public boolean isPlayingSound() {
      return this.isPlayingSound;
   }

   public void setPlayingSound(boolean var1) {
      this.isPlayingSound = var1;
   }

   public boolean isSendingTitle() {
      return this.isPlayingSound;
   }

   public void setSendingTitle(boolean var1) {
      this.isSendingTitle = var1;
   }

   public boolean isSendingChatMessage() {
      return this.isSendingMessage;
   }

   public void isSendingChatMessage(boolean var1) {
      this.isSendingMessage = var1;
   }

   public void setCause(BedDestructionInfo.Cause var1) {
      Validate.notNull(var1, "cause");
      this.cause = var1;
   }

   public BedDestructionInfo.Cause getCause() {
      return this.cause;
   }

   public static BedDestructionInfo construct(Team var0) {
      BedDestructionInfo var1 = new BedDestructionInfo();
      var1.setTargetTeam(var0);
      return var1;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      }

      if (!(var1 instanceof BedDestructionInfo)) {
         return false;
      }

      BedDestructionInfo var2 = (BedDestructionInfo)var1;
      if (this.isPlayingSound() != var2.isPlayingSound()) {
         return false;
      }

      if (this.isSendingTitle() != var2.isSendingTitle()) {
         return false;
      }

      if (this.isSendingMessage != var2.isSendingMessage) {
         return false;
      }

      Team var3 = this.getTargetTeam();
      Team var4 = var2.getTargetTeam();
      if (var3 == null ? var4 == null : var3.equals(var4)) {
         Player var5 = this.getDestroyer();
         Player var6 = var2.getDestroyer();
         if (var5 == null ? var6 == null : var5.equals(var6)) {
            String var7 = this.getDestroyerName();
            String var8 = var2.getDestroyerName();
            if (var7 == null ? var8 == null : var7.equals(var8)) {
               BedDestructionInfo.Cause var9 = this.getCause();
               BedDestructionInfo.Cause var10 = var2.getCause();
               return var9 == null ? var10 == null : var9.equals(var10);
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.isPlayingSound() ? 79 : 97);
      var2 = var2 * 59 + (this.isSendingTitle() ? 79 : 97);
      var2 = var2 * 59 + (this.isSendingMessage ? 79 : 97);
      Team var3 = this.getTargetTeam();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Player var4 = this.getDestroyer();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      String var5 = this.getDestroyerName();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      BedDestructionInfo.Cause var6 = this.getCause();
      return var2 * 59 + (var6 == null ? 43 : var6.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "BedDestructionInfo(targetTeam="
         + this.getTargetTeam()
         + ", destroyer="
         + this.getDestroyer()
         + ", destroyerName="
         + this.getDestroyerName()
         + ", isPlayingSound="
         + this.isPlayingSound()
         + ", isSendingTitle="
         + this.isSendingTitle()
         + ", isSendingMessage="
         + this.isSendingMessage
         + ", cause="
         + this.getCause()
         + ")";
   }

   public enum Cause {
      PUNCH_BLOCK,
      EXPLOSIVE,
      TEAM_LEFT,
      REJOIN_TIMEOUT,
      PLUGIN,
      @Deprecated
      DEBUG;

      public Message getChatMessage() {
         switch (this) {
            case TEAM_LEFT:
               return Message.buildByKey("Destroyed_Bed_Chat_Left");
            case REJOIN_TIMEOUT:
               return Message.buildByKey("Destroyed_Bed_Chat_LeftIgnoredRejoin");
            default:
               return Message.buildByKey("Destroyed_Bed_Chat");
         }
      }
   }
}
