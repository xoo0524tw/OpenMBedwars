package de.marcely.bedwars.arena.regen.block;

import de.marcely.bedwars.libraries.com.cryptomorin.xseries.XMaterial;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import lombok.Generated;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import de.marcely.bedwars.compat.LegacyBlockData;
import de.marcely.bedwars.compat.material.MaterialUtil;
import de.marcely.bedwars.compat.V13BlockData;
import de.marcely.bedwars.compat.Version;
import de.marcely.bedwars.config.ConfigValue;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueIO;
import de.marcely.bedwars.nms.handler.VersionHandler15;
import de.marcely.bedwars.nms.handler.VersionHandler20;
import de.marcely.bedwars.util.io.ExpandedDataInputStream;
import de.marcely.bedwars.util.io.ExpandedDataOutputStream;
import de.marcely.bedwars.util.IntCompressor;

public final class RBlock {
   private final int rawX;
   private final int rawY;
   private final int rawZ;
   private final RBlockSession session;
   private final int legacyId;
   private final byte legacyData;
   private final String blockDataString;
   private final Object nbtData;
   private final String biomeKey;

   public int getX() {
      return this.rawX + this.session.offsetX;
   }

   public int getY() {
      return this.rawY;
   }

   public int getZ() {
      return this.rawZ + this.session.offsetZ;
   }

   public Block getBlock(World var1) {
      return var1.getBlockAt(this.getX(), this.getY(), this.getZ());
   }

   public void place(World var1) {
      Version var2 = this.session.version;
      Block var3 = this.getBlock(var1);
      int var4 = var3.getX();
      int var5 = var3.getY();
      int var6 = var3.getZ();
      if (var2.getVersion() < 13) {
         Material var7;
         if (Version.getInfo().getMajorVersion() <= 12) {
            var7 = Material.getMaterial(this.legacyId);
         } else {
            var7 = MaterialUtil.fromLegacyId(this.legacyId, this.legacyData);
         }

         if (var7 == null) {
            var7 = Material.AIR;
         }

         if (Version.getInfo().getMajorVersion() <= 12) {
            var3.setTypeIdAndData(var7.getId(), this.legacyData, false);
            if (var7.hasGravity()) {
               Version.getHandler().cancelBlockTick(var1, var4, var5, var6);
            }
         } else {
            var3.setType(var7, false);
         }
      } else if (this.blockDataString != null) {
         if (this.legacyData == 0) {
            Material var8 = Material.getMaterial(this.blockDataString);
            if (var8 != null) {
               new LegacyBlockData(var8, (byte)0).place(var3, false);
            }
         } else {
            V13BlockData var9 = V13BlockData.parse(this.blockDataString.toLowerCase());
            if (var9 != null) {
               var9.place(var3, false);
            }
         }
      }

      if (this.nbtData != null) {
         boolean var10 = Version.getHandler().setBlockFromNbt(var3.getLocation(), this.nbtData, this::resolveLegacyMaterialNames);
         if (!var10) {
            throw new IllegalStateException(
               "Failed to write block as it contains an unknown type. Try to manually update the area to your current server version and save the match area blocks."
            );
         }
      }

      if (this.biomeKey != null && var2.getVersion() >= 15 && Version.getInfo().getMajorVersion() >= 15) {
         ((VersionHandler15)Version.getHandler()).setBiomeByKey(var1, var4, var5, var6, this.biomeKey);
      }
   }

   private Collection<String> resolveLegacyMaterialNames(String var1) {
      if (!var1.equalsIgnoreCase("grass")) {
         Optional var4 = XMaterial.matchXMaterial(var1);
         if (!var4.isPresent()) {
            return Collections.emptyList();
         }

         ArrayList var5 = new ArrayList<>(Arrays.asList(((XMaterial)var4.get()).getLegacy()));
         var5.add(((XMaterial)var4.get()).name());
         return var5;
      } else {
         int var2 = this.session.version.getVersion();
         int var3 = this.session.version.getRevision();
         return var2 <= 20 && (var2 != 20 || var3 < 3) ? Collections.singletonList("grass_block") : Collections.singletonList("short_grass");
      }
   }

   public static void write(Block var0, ExpandedDataOutputStream var1, RBlockSession var2) { try {
      World var3 = var0.getWorld();
      int var4 = var0.getX();
      int var5 = var0.getY();
      int var6 = var0.getZ();
      int var7 = var2.version.getVersion();
      boolean var8 = ConfigValue.regeneration_region_store_biomes && var7 >= 15;
      boolean var9 = var0.getType() == Material.AIR;
      if (!var9 || var8) {
         if (var7 < 13) {
            var1.writeInt(var0.getTypeId());
         } else {
            byte var10 = 0;
            if (var9) {
               var10 |= 2;
            }

            if (var8) {
               var10 |= 4;
            }

            var1.writeInt(var10);
         }

         IntCompressor.writeVarInt(var4 - var2.lastX, var1);
         if (var7 <= 17) {
            var1.writeByte(var5);
         } else {
            var1.writeShort((short)var5);
         }

         IntCompressor.writeVarInt(var6 - var2.lastZ, var1);
         var2.lastX = var4;
         var2.lastZ = var6;
         if (var8) {
            var1.writeString(((VersionHandler15)Version.getHandler()).getBiomeKey(var3, var4, var5, var6));
            if (var9) {
               return;
            }
         }

         if (var7 < 13) {
            var1.writeByte(var0.getData());
         }

         CompoundBase var11 = Version.getHandler().getBlockNbt(var0.getLocation());
         if (var11 != null && !var11.isEmpty()) {
            ValueIO.write(var11, var1);
         } else {
            var1.writeByte(-1);
         }
      }
    } catch (Throwable _st) { throw RBlock._sneakyThrow(_st); } }

   public static RBlock read(ExpandedDataInputStream var0, RBlockSession var1) { try {
      int var2 = var0.readInt();
      if (var2 == Integer.MIN_VALUE) {
         return null;
      }

      Version var3 = var1.version;
      int var4 = var3.getVersion();
      boolean var5 = var4 >= 13 && (var2 & 2) != 0;
      boolean var6 = var4 >= 15 && (var2 & 4) != 0;
      int var7 = var1.lastX = var1.lastX + IntCompressor.readVarInt(var0);
      int var8 = var4 <= 17 ? var0.readUnsignedByte() : var0.readShort();
      int var9 = var1.lastZ = var1.lastZ + IntCompressor.readVarInt(var0);
      byte var10 = 0;
      String var11 = null;
      CompoundValue var12 = null;
      String var13 = null;
      if (var4 < 13) {
         var10 = var0.readByte();
      } else if (var1.formatVersion <= 1) {
         var11 = var0.readString();
         var10 = var1.formatVersion;
      }

      if (var6) {
         var13 = var0.readString();
      }

      if (!var5) {
         var12 = (CompoundValue)ValueIO.read(var0);
         if (var12 != null && !var12.asList().isEmpty()) {
            int var14 = var1.offsetX;
            int var15 = var1.offsetZ;
            if (var1.formatVersion <= 1) {
               CompoundValue var16 = var12;
               var12 = new CompoundValue();
               var12.put("hologram", var16);
            }

            if (Version.getInfo().getMajorVersion() <= 12 && (var14 != 0 || var15 != 0)) {
               ValueBase var19 = var12.get("x");
               ValueBase var17 = var12.get("z");
               if (var19 != null && var17 != null) {
                  var12.put("x", new IntValue(var19.asInt() + var14));
                  var12.put("z", new IntValue(var17.asInt() + var15));
               }
            }
         }
      }

      Object var18 = null;
      if (var12 != null) {
         var18 = Version.getHandler().toNmsNbt(var12);
         if (Version.getInfo().isNewerThan(var3) && Version.getHandler() instanceof VersionHandler20) {
            var18 = ((VersionHandler20)Version.getHandler()).upgradeEntityNbt(var18, var3.getMinDataVersion());
         }
      }

      return new RBlock(var7, var8, var9, var1, var2, var10, var11, var18, var13);
    } catch (Throwable _st) { throw RBlock._sneakyThrow(_st); } }

   public boolean isSentinel() {
      return this.rawY == Integer.MIN_VALUE;
   }

   public static RBlock sentinel() {
      return new RBlock(0, Integer.MIN_VALUE, 0, null, 0, (byte)0, null, null, null);
   }

   @Generated
   public RBlock(int var1, int var2, int var3, RBlockSession var4, int var5, byte var6, String var7, Object var8, String var9) {
      this.rawX = var1;
      this.rawY = var2;
      this.rawZ = var3;
      this.session = var4;
      this.legacyId = var5;
      this.legacyData = var6;
      this.blockDataString = var7;
      this.nbtData = var8;
      this.biomeKey = var9;
   }

   @Generated
   public int getRawX() {
      return this.rawX;
   }

   @Generated
   public int getRawY() {
      return this.rawY;
   }

   @Generated
   public int getRawZ() {
      return this.rawZ;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
