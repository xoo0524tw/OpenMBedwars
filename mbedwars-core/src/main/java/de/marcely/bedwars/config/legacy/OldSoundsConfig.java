package de.marcely.bedwars.config.legacy;

import de.marcely.bedwars.config.Sounds.SoundEntry;
import de.marcely.bedwars.libraries.configmanager2.ConfigManager;
import de.marcely.bedwars.tools.VarSound;
import org.bukkit.Sound;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.Sounds;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Files;
import de.marcely.bedwars.util.StringUtil;

@Deprecated
public final class OldSoundsConfig {
   public static void migrate() {
      ConfigManager var0 = new ConfigManager(Files.legacySoundsFile, false);
      if (var0.exists()) {
         var0.load();

         for (SoundEntry var2 : Sounds.getAll()) {
            String var3 = var0.getConfigString(var2.getId());
            if (var3 != null) {
               String[] var4 = var3.split("\\,");
               if (var4.length == 3) {
                  if (StringUtil.isBoolean(var4[2])) {
                     String var5 = var4[0];
                     String var6 = var4[1];
                     String var7 = Version.getInfo().getMajorVersion() >= 9 ? var6 : var5;
                     boolean var8 = !var7.equals("/");
                     boolean var9 = Boolean.valueOf(var4[2]);
                     Sound var10 = BukkitUtil.parseSound(var7);
                     if (var10 != null) {
                        VarSound var11 = VarSound.from(var10);
                        var11.setActive(var8);
                        var11.setPitch(var9 ? 2.0F : 1.0F);
                        var2.getSetter().accept(var11);
                     }
                  } else {
                     Console.warnConfig("'" + var4[2] + "' in Soundconfig doesn't equal true or false", "Sounds (legacy file)");
                  }
               } else {
                  Console.warnConfig("Used config wrong in Soundconfig", "Sounds (legacy file)");
               }
            }
         }

         var0.getFile().delete();
      }
   }
}
