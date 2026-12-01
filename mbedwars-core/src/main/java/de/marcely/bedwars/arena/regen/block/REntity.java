package de.marcely.bedwars.arena.regen.block;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.List;
import lombok.Generated;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import de.marcely.bedwars.compat.BukkitUtil;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueIO;
import de.marcely.bedwars.nms.handler.VersionHandler14;
import de.marcely.bedwars.nms.handler.VersionHandler20;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.StringUtil;

public final class REntity {
   private final EntityType entityType;
   private final Object nbtData;

   @Nullable
   public Entity spawn(World var1) {
      return this.entityType != null && this.entityType != EntityType.DROPPED_ITEM ? Version.getHandler().spawnEntityFromNbt(var1, this.entityType, this.nbtData) : null;
   }

   public static REntity read(ExpandedDataInputStream var0, Version var1, double var2, double var4) {
      EntityType var6 = parseEntityType(var0.readString());
      if (var6 == null) {
         return new REntity(null, null);
      }

      CompoundValue var7 = (CompoundValue)ValueIO.read(var0);
      if (var2 != 0.0 || var4 != 0.0) {
         List var8 = var7.get("Pos").asList();
         var8.set(0, new DoubleValue(((ValueBase)var8.get(0)).asDouble() + var2));
         var8.set(2, new DoubleValue(((ValueBase)var8.get(2)).asDouble() + var4));
      }

      Object var9 = Version.getHandler().toNmsNbt(var7);
      if (Version.getInfo().isNewerThan(var1) && Version.getHandler() instanceof VersionHandler20) {
         var9 = ((VersionHandler20)Version.getHandler()).upgradeEntityNbt(var6, var9, var1.getMinDataVersion());
      }

      return new REntity(var6, var9);
   }

   public static void write(Entity var0, ExpandedDataOutputStream var1) {
      var1.writeString(serializeEntityType(var0.getType()));
      ValueIO.write(Version.getHandler().getEntityNbt(var0), var1);
   }

   @Nullable
   private static EntityType parseEntityType(String var0) {
      String[] var1 = StringUtil.split(var0, ' ');

      for (String var5 : var1) {
         EntityType var6 = BukkitUtil.parseEntityType(var5);
         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   private static String serializeEntityType(EntityType var0) {
      StringBuilder var1 = new StringBuilder();
      if (Version.getInfo().isAtLeast(Version.R1_14)) {
         NamespacedKey var2 = ((VersionHandler14)Version.getHandler()).getKey(var0);
         if (var2 != null) {
            var1.append(var2.toString()).append(" ");
         }
      }

      var1.append(var0.name());
      return var1.toString();
   }

   @Generated
   public REntity(EntityType var1, Object var2) {
      this.entityType = var1;
      this.nbtData = var2;
   }
}
