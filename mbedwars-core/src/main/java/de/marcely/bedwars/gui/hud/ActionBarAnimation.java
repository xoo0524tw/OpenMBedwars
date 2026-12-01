package de.marcely.bedwars.gui.hud;

import lombok.Generated;
import org.bukkit.entity.Player;
import de.marcely.bedwars.compat.Version;

public final class ActionBarAnimation {
   private final Player player;
   private volatile boolean throttled = false;
   private volatile String message = "";
   private volatile String temporaryMessage;
   private volatile byte temporaryTicksLeft;
   private volatile byte throttleCountdown;

   public ActionBarAnimation(Player var1) {
      this.player = var1;
   }

   public void setMessage(String var1) {
      this.clearTemporaryMessage();
      this.message = var1;
      this.sendCurrentMessage();
   }

   public void setTemporaryMessage(String var1, int var2) {
      this.temporaryMessage = var1;
      this.temporaryTicksLeft = (byte)var2;
      this.sendCurrentMessage();
   }

   private void clearTemporaryMessage() {
      this.temporaryTicksLeft = 0;
      this.temporaryMessage = null;
   }

   public void tick() {
      if (this.temporaryTicksLeft != 0 && --this.temporaryTicksLeft == 0) {
         this.temporaryMessage = null;
      }

      if (this.throttled) {
         if (--this.throttleCountdown <= 0) {
            this.throttleCountdown = 3;
            this.sendCurrentMessage();
         }
      } else {
         this.sendCurrentMessage();
      }
   }

   private void sendCurrentMessage() {
      String var1 = this.temporaryMessage;
      if (var1 == null) {
         var1 = this.message;
      }

      if (!var1.isEmpty()) {
         Version.getHandler().sendActionBar(this.player, var1);
      }
   }

   @Generated
   public void setThrottled(boolean var1) {
      this.throttled = var1;
   }
}
