package de.marcely.bedwars.hook.placeholder;

import lombok.Generated;
import org.bukkit.entity.Player;

public abstract class Placeholder {
   private final String Dg;

   public Placeholder(String var1) {
      this.Dg = var1;
   }

   public abstract boolean requiresPlayer();

   public abstract String resolve(Player var1);

   public String resolveRelational(Player var1, Player var2) {
      return this.resolve(var2);
   }

   @Generated
   public String getIdentifier() {
      return this.Dg;
   }
}
