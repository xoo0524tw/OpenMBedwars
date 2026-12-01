package de.marcely.bedwars.arena.regen;

import java.time.Duration;
import lombok.Generated;

public final class RegenerationResult {
   public static final String CANCELLED_REASON = "Cancelled";
   private final boolean success;
   private final String failReason;
   private final Duration duration;

   public RegenerationResult(String var1) {
      this(false, var1, Duration.ZERO);
   }

   public boolean isCancelled() {
      return !this.success && "Cancelled".equals(this.failReason);
   }

   @Generated
   public boolean isSuccess() {
      return this.success;
   }

   @Generated
   public String getFailReason() {
      return this.failReason;
   }

   @Generated
   public Duration getDuration() {
      return this.duration;
   }

   @Generated
   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RegenerationResult)) {
         return false;
      } else {
         RegenerationResult var2 = (RegenerationResult)var1;
         if (this.isSuccess() != var2.isSuccess()) {
            return false;
         } else {
            String var3 = this.getFailReason();
            String var4 = var2.getFailReason();
            if (var3 == null ? var4 == null : var3.equals(var4)) {
               Duration var5 = this.getDuration();
               Duration var6 = var2.getDuration();
               return var5 == null ? var6 == null : var5.equals(var6);
            } else {
               return false;
            }
         }
      }
   }

   @Generated
   @Override
   public int hashCode() {
      byte var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + (this.isSuccess() ? 79 : 97);
      String var3 = this.getFailReason();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Duration var4 = this.getDuration();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "RegenerationResult(success=" + this.isSuccess() + ", failReason=" + this.getFailReason() + ", duration=" + this.getDuration() + ")";
   }

   @Generated
   public RegenerationResult(boolean var1, String var2, Duration var3) {
      this.success = var1;
      this.failReason = var2;
      this.duration = var3;
   }
}
