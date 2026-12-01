package de.marcely.bedwars.nms.handler;

import de.marcely.bedwars.tools.Helper;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public abstract class VersionHandler15 extends VersionHandler14 {
   public VersionHandler15(int var1) {
      super(var1);
   }

   public abstract void setCreditsScreen(Player var1, boolean var2);

   public String getBiomeKey(World var1, int var2, int var3, int var4) {
      return this.getKey(var1.getBiome(var2, var3, var4)).toString();
   }

   public void setBiomeByKey(World var1, int var2, int var3, int var4, String var5) {
      String[] var6 = Helper.get().split(var5, ':');
      if (var6.length == 2) {
         Biome var7 = (Biome)Registry.BIOME.get(new NamespacedKey(var6[0], var6[1]));
         if (var7 != null) {
            var1.setBiome(var2, var3, var4, var7);
         }
      }
   }

   @Override
   public boolean addChunkTicket(World var1, int var2, int var3, Plugin var4) {
      return var1.addPluginChunkTicket(var2, var3, var4);
   }

   @Override
   public boolean removeChunkTicket(World var1, int var2, int var3, Plugin var4) {
      return var1.removePluginChunkTicket(var2, var3, var4);
   }
}
