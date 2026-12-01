package de.marcely.bedwars.nms.legacy;

import com.google.common.collect.Multimap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.UuidModifier;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.Operation;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.server.v1_15_R1.AttributeInstance;
import net.minecraft.server.v1_15_R1.AttributeModifier;
import net.minecraft.server.v1_15_R1.BlockPosition;
import net.minecraft.server.v1_15_R1.BlockStateList;
import net.minecraft.server.v1_15_R1.ChatComponentText;
import net.minecraft.server.v1_15_R1.ChatMessage;
import net.minecraft.server.v1_15_R1.ChunkCoordIntPair;
import net.minecraft.server.v1_15_R1.ChunkSection;
import net.minecraft.server.v1_15_R1.ContainerAccess;
import net.minecraft.server.v1_15_R1.ContainerAnvil;
import net.minecraft.server.v1_15_R1.Containers;
import net.minecraft.server.v1_15_R1.DamageSource;
import net.minecraft.server.v1_15_R1.DedicatedServer;
import net.minecraft.server.v1_15_R1.DimensionManager;
import net.minecraft.server.v1_15_R1.EnchantmentManager;
import net.minecraft.server.v1_15_R1.EntityFireball;
import net.minecraft.server.v1_15_R1.EntityFireworks;
import net.minecraft.server.v1_15_R1.EntityHuman;
import net.minecraft.server.v1_15_R1.EntityInsentient;
import net.minecraft.server.v1_15_R1.EntityLiving;
import net.minecraft.server.v1_15_R1.EntityPlayer;
import net.minecraft.server.v1_15_R1.EntityTameableAnimal;
import net.minecraft.server.v1_15_R1.EntityTypes;
import net.minecraft.server.v1_15_R1.EnumGamemode;
import net.minecraft.server.v1_15_R1.EnumItemSlot;
import net.minecraft.server.v1_15_R1.EnumMonsterType;
import net.minecraft.server.v1_15_R1.GenericAttributes;
import net.minecraft.server.v1_15_R1.IBlockData;
import net.minecraft.server.v1_15_R1.IBlockState;
import net.minecraft.server.v1_15_R1.IChunkLoader;
import net.minecraft.server.v1_15_R1.IOWorker;
import net.minecraft.server.v1_15_R1.IRegistry;
import net.minecraft.server.v1_15_R1.MinecraftKey;
import net.minecraft.server.v1_15_R1.MinecraftServer;
import net.minecraft.server.v1_15_R1.MobEffects;
import net.minecraft.server.v1_15_R1.MojangsonParser;
import net.minecraft.server.v1_15_R1.NBTBase;
import net.minecraft.server.v1_15_R1.NBTTagByte;
import net.minecraft.server.v1_15_R1.NBTTagByteArray;
import net.minecraft.server.v1_15_R1.NBTTagCompound;
import net.minecraft.server.v1_15_R1.NBTTagDouble;
import net.minecraft.server.v1_15_R1.NBTTagFloat;
import net.minecraft.server.v1_15_R1.NBTTagInt;
import net.minecraft.server.v1_15_R1.NBTTagIntArray;
import net.minecraft.server.v1_15_R1.NBTTagList;
import net.minecraft.server.v1_15_R1.NBTTagLong;
import net.minecraft.server.v1_15_R1.NBTTagLongArray;
import net.minecraft.server.v1_15_R1.NBTTagShort;
import net.minecraft.server.v1_15_R1.NBTTagString;
import net.minecraft.server.v1_15_R1.NavigationAbstract;
import net.minecraft.server.v1_15_R1.NextTickListEntry;
import net.minecraft.server.v1_15_R1.Packet;
import net.minecraft.server.v1_15_R1.PacketPlayInClientCommand;
import net.minecraft.server.v1_15_R1.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_15_R1.PacketPlayOutGameStateChange;
import net.minecraft.server.v1_15_R1.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_15_R1.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_15_R1.PacketPlayOutScoreboardTeam;
import net.minecraft.server.v1_15_R1.PacketPlayOutUpdateTime;
import net.minecraft.server.v1_15_R1.PathfinderGoalSit;
import net.minecraft.server.v1_15_R1.PlayerChunkMap;
import net.minecraft.server.v1_15_R1.PlayerConnection;
import net.minecraft.server.v1_15_R1.PropertyManager;
import net.minecraft.server.v1_15_R1.RegionFileCache;
import net.minecraft.server.v1_15_R1.SoundEffect;
import net.minecraft.server.v1_15_R1.TickListServer;
import net.minecraft.server.v1_15_R1.TileEntity;
import net.minecraft.server.v1_15_R1.TileEntityEnderChest;
import net.minecraft.server.v1_15_R1.TileEntityLootable;
import net.minecraft.server.v1_15_R1.TileEntitySkull;
import net.minecraft.server.v1_15_R1.World;
import net.minecraft.server.v1_15_R1.WorldServer;
import net.minecraft.server.v1_15_R1.PacketPlayInClientCommand.EnumClientCommand;
import net.minecraft.server.v1_15_R1.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.server.v1_15_R1.ScoreboardTeamBase.EnumNameTagVisibility;
import net.minecraft.server.v1_15_R1.ScoreboardTeamBase.EnumTeamPush;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Bed.Part;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_15_R1.CraftServer;
import org.bukkit.craftbukkit.v1_15_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_15_R1.block.CraftBlock;
import org.bukkit.craftbukkit.v1_15_R1.block.CraftSkull;
import org.bukkit.craftbukkit.v1_15_R1.block.data.CraftBlockData;
import org.bukkit.craftbukkit.v1_15_R1.block.impl.CraftBed;
import org.bukkit.craftbukkit.v1_15_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_15_R1.entity.CraftFireball;
import org.bukkit.craftbukkit.v1_15_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_15_R1.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_15_R1.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_15_R1.util.CraftMagicNumbers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.util.Vector;
import de.marcely.bedwars.nbt.value.ByteArrayValue;
import de.marcely.bedwars.nbt.value.ByteValue;
import de.marcely.bedwars.nbt.value.CollectionValue;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.DoubleValue;
import de.marcely.bedwars.nbt.value.FloatValue;
import de.marcely.bedwars.nbt.value.IntArrayValue;
import de.marcely.bedwars.nbt.value.IntValue;
import de.marcely.bedwars.nbt.value.LongArrayValue;
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.value.ShortValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nms.Attribute;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.handler.VersionHandler15;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R1_15 extends VersionHandler15 {
   public R1_15(int var1) {
      super(var1);
   }

   public void setEntityNbtBoolean(Entity var1, String var2, boolean var3) {
      net.minecraft.server.v1_15_R1.Entity var4 = ((CraftEntity)var1).getHandle();
      NBTTagCompound var5 = new NBTTagCompound();
      var4.c(var5);
      var5.setInt(var2, var3 ? 1 : 0);
      var4.f(var5);
   }
   @Override
   public Object toNmsNbt(ValueBase var1) {
      return this.toNmsNbtTag(var1);
   }


   @Override
   public void forceRespawn(Player var1) {
      ((CraftPlayer)var1).getHandle().playerConnection.a(new PacketPlayInClientCommand(EnumClientCommand.PERFORM_RESPAWN));
   }

   @Override
   public void navigateTo(Entity var1, Location var2) {
      NavigationAbstract var3 = ((EntityInsentient)((CraftEntity)var1).getHandle()).getNavigation();
      if (var2 == null) {
         var3.o();
      } else {
         var3.a(var2.getX(), var2.getY(), var2.getZ(), 1.0);
      }
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      PacketPlayOutUpdateTime var4 = new PacketPlayOutUpdateTime(var1.getPlayerTime(), var2, false);
      PlayerConnection var5 = ((CraftPlayer)var1).getHandle().playerConnection;
      var5.sendPacket(var4);
   }

   @Override
   public void sendScoreboardTeam(Collection<Player> var1, TeamInfo var2) {
      this.removeScoreboardTeam(var1, var2.getName());

      try {
         PacketPlayOutScoreboardTeam var3 = new PacketPlayOutScoreboardTeam();
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "a").set(var3, var2.getName());
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "c").set(var3, new ChatComponentText(var2.getPrefix()));
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "d").set(var3, new ChatComponentText(var2.getSuffix()));
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "e").set(var3, EnumNameTagVisibility.values()[var2.getNameTagVisibility().getId()].e);
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "f").set(var3, EnumTeamPush.values()[var2.getCollisionRule().getId()].e);
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "h").set(var3, var2.getEntries());
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "i").set(var3, 0);
         if (var2.getColor() != null) {
            ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "g").set(var3, var2.getColor().ordinal());
         }

         for (Player var5 : var1) {
            ((CraftPlayer)var5).getHandle().playerConnection.sendPacket(var3);
         }
      } catch (Throwable var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public void removeScoreboardTeam(Collection<Player> var1, String var2) {
      PacketPlayOutScoreboardTeam var3 = new PacketPlayOutScoreboardTeam();
      ReflectionUtil.setField(ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "a"), var3, var2);
      ReflectionUtil.setField(ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "i"), var3, 1);

      for (Player var5 : var1) {
         ((CraftPlayer)var5).getHandle().playerConnection.sendPacket(var3);
      }
   }

   @Override
   public void sendGameModePacket(Player var1, int var2) {
      ((CraftPlayer)var1).getHandle().playerConnection.sendPacket(new PacketPlayOutGameStateChange(3, var2));
   }

   @Override
   public void sendPlayerInfoGameMode(Player var1, List<Player> var2, int var3) {
      EntityPlayer var4 = ((CraftPlayer)var1).getHandle();
      PacketPlayOutPlayerInfo var5 = new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.UPDATE_GAME_MODE, new EntityPlayer[]{var4});

      try {
         Object var6 = null;
         Field var7 = PacketPlayOutPlayerInfo.class.getDeclaredField("b");
         var7.setAccessible(true);

         for (Object var8 : (List)var7.get(var5)) {
            for (Field var12 : var8.getClass().getDeclaredFields()) {
               if (var12.getType() == EnumGamemode.class) {
                  var12.setAccessible(true);
                  var12.set(var8, EnumGamemode.getById(var3));
                  break;
               }
            }
         }
      } catch (Exception var13) {
         var13.printStackTrace();
      }

      for (Player var17 : var2) {
         ((CraftPlayer)var17).getHandle().playerConnection.sendPacket(var5);
      }
   }

   @Override
   public Inventory openAnvilGUI(AnvilGUI var1, Player var2) {
      EntityPlayer var3 = ((CraftPlayer)var2).getHandle();
      final Location var4 = var2.getLocation().clone();
      int var5 = var3.nextContainerCounter();
      ContainerAnvil var6 = new ContainerAnvil(var5, var3.inventory) {
         public boolean canUse(EntityHuman var1) {
            return true;
         }

         public void onClose(EntityHuman var1) {
         }
      };

      try {
         Field var7 = ContainerAnvil.class.getDeclaredField("containerAccess");
         var7.setAccessible(true);
         var7.set(var6, new ContainerAccess() {
            public <T> Optional<T> evaluate(BiFunction<World, BlockPosition, T> var1) {
               return Optional.empty();
            }

            public World getWorld() {
               return ((CraftWorld)var4.getWorld()).getHandle();
            }

            public BlockPosition getPosition() {
               return new BlockPosition(var4.getX(), var4.getY(), var4.getZ());
            }
         });
      } catch (IllegalArgumentException | IllegalAccessException | NoSuchFieldException | SecurityException var9) {
         var9.printStackTrace();
      }

      Inventory var10 = var6.getBukkitView().getTopInventory();
      var10.setItem(0, createAnvilInputItem(var1));
      PacketPlayOutOpenWindow var8 = new PacketPlayOutOpenWindow(var5, Containers.ANVIL, new ChatMessage(var1.getTitle(), new Object[0]));
      var3.playerConnection.sendPacket(var8);
      var3.activeContainer = var6;
      var6.addSlotListener(var3);
      return var10;
   }

   @Override
   public String getServerProperty(String var1) {
      try {
         Method var2 = PropertyManager.class.getDeclaredMethod("getString", String.class, String.class);
         var2.setAccessible(true);
         return (String)var2.invoke(((DedicatedServer)MinecraftServer.getServer()).propertyManager.getProperties(), var1, null);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Override
   public void teleportWithoutEvent(Entity var1, Location var2) {
      DimensionManager var3 = ((CraftWorld)var2.getWorld()).getHandle().getWorldProvider().getDimensionManager();
      if (!(var1 instanceof CraftPlayer)) {
         net.minecraft.server.v1_15_R1.Entity var4 = ((CraftEntity)var1).getHandle();
         if (!var2.getWorld().equals(var1.getWorld())) {
            var4.teleportTo(var3, new BlockPosition(var2.getX(), var2.getY(), var2.getZ()));
            return;
         }

         var4.setLocation(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var4.setHeadRotation(var2.getYaw());
         ((WorldServer)var4.world).chunkCheck(var4);
      } else {
         EntityPlayer var6 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            var6.playerConnection.teleport(var2);
         } else {
            CraftServer var5 = (CraftServer)Bukkit.getServer();
            var5.getHandle().moveToWorld(var6, var3, true, var2, true);
         }
      }
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      ((CraftPlayer)var1).getHandle().playerConnection.sendPacket((Packet)var2);
   }

   @Override
   public void setSkullTexture(Skull var1, String var2, UUID var3) {
      CraftSkull var4 = (CraftSkull)var1;
      GameProfile var5 = new GameProfile(var3, null);
      var5.getProperties().put("textures", new Property("textures", var2));
      ReflectionUtil.setField(ReflectionUtil.getDeclaredField(CraftSkull.class, "profile"), var4, var5);
   }

   @Nullable
   @Override
   public String getSkullTexture(Skull var1) {
      Block var2 = var1.getBlock();
      TileEntitySkull var3 = (TileEntitySkull)((CraftWorld)var2.getWorld()).getHandle().getTileEntity(new BlockPosition(var2.getX(), var2.getY(), var2.getZ()));
      GameProfile var4 = var3.gameProfile;
      Collection<Property> var5 = var4.getProperties().get("textures");
      return !var5.isEmpty() ? ((Property)var5.iterator().next()).getValue() : null;
   }

   @Override
   public void setSkullTexture(SkullMeta var1, String var2, UUID var3) {
      GameProfile var4 = new GameProfile(var3, null);
      var4.getProperties().put("textures", new Property("textures", var2, null));

      try {
         ReflectionUtil.getDeclaredMethod(Class.forName("org.bukkit.craftbukkit.v1_15_R1.inventory.CraftMetaSkull"), "setProfile", new Class[]{GameProfile.class})
            .invoke(var1, var4);
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Nullable
   @Override
   public String getSkullTexture(SkullMeta var1) {
      try {
         Field var2 = var1.getClass().getDeclaredField("profile");
         var2.setAccessible(true);
         GameProfile var3 = (GameProfile)var2.get(var1);
         Collection<Property> var4 = var3.getProperties().get("textures");
         return !var4.isEmpty() ? ((Property)var4.iterator().next()).getValue() : null;
      } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException var5) {
         var5.printStackTrace();
         return null;
      }
   }

   @Override
   public CompoundBase getEntityNbt(Entity var1) {
      return (CompoundValue)this.wrapValue(((CraftEntity)var1).getHandle().save(new NBTTagCompound()));
   }

   private ValueBase wrapValue(NBTBase var1) {
      switch (var1.getTypeId()) {
         case 0:
         default:
            return null;
         case 1:
            return new ByteValue(((NBTTagByte)var1).asByte());
         case 2:
            return new ShortValue(((NBTTagShort)var1).asShort());
         case 3:
            return new IntValue(((NBTTagInt)var1).asInt());
         case 4:
            return new LongValue(((NBTTagLong)var1).asLong());
         case 5:
            return new FloatValue(((NBTTagFloat)var1).asFloat());
         case 6:
            return new DoubleValue(((NBTTagDouble)var1).asDouble());
         case 7:
            return new ByteArrayValue(((NBTTagByteArray)var1).getBytes());
         case 8:
            return new StringValue(var1.asString());
         case 9:
            NBTTagList var7 = (NBTTagList)var1;
            CollectionValue var8 = new CollectionValue(new ArrayList(var7.size()));

            for (int var9 = 0; var9 < var7.size(); var9++) {
               ValueBase var10 = this.wrapValue(var7.get(var9));
               if (var10 != null) {
                  var8.add(var10);
               }
            }

            return var8;
         case 10:
            NBTTagCompound var2 = (NBTTagCompound)var1;
            CompoundValue var3 = new CompoundValue();

            for (String var5 : var2.getKeys()) {
               ValueBase var6 = this.wrapValue(var2.get(var5));
               if (var6 != null) {
                  var3.put(var5, var6);
               }
            }

            return var3;
         case 11:
            return new IntArrayValue(((NBTTagIntArray)var1).getInts());
         case 12:
            return new LongArrayValue(((NBTTagLongArray)var1).getLongs());
      }
   }

   public NBTBase toNmsNbtTag(ValueBase var1) {
      switch (var1.getType()) {
         case BYTE:
            return NBTTagByte.a(var1.asByte());
         case SHORT:
            return NBTTagShort.a(var1.asShort());
         case INTEGER:
            return NBTTagInt.a(var1.asInt());
         case LONG:
            return NBTTagLong.a(var1.asLong());
         case FLOAT:
            return NBTTagFloat.a(var1.asFloat());
         case DOUBLE:
            return NBTTagDouble.a(var1.asDouble());
         case ARRAY_BYTE:
            return new NBTTagByteArray(var1.asByteArray());
         case STRING:
            return NBTTagString.a(var1.asString());
         case BOOLEAN:
            return NBTTagByte.a((byte)(var1.asBoolean() ? 1 : 0));
         case COLLECTION:
            NBTTagList var6 = new NBTTagList();

            for (ValueBase var8 : var1.asList()) {
               NBTBase var9 = this.toNmsNbtTag(var8);
               if (var9 != null) {
                  var6.add(var9);
               }
            }

            return var6;
         case COMPOUND:
            NBTTagCompound var2 = new NBTTagCompound();

            for (Entry var4 : var1.asEntries()) {
               NBTBase var5 = this.toNmsNbtTag((ValueBase)var4.getValue());
               if (var5 != null) {
                  var2.set((String)var4.getKey(), var5);
               }
            }

            return var2;
         case ARRAY_INTEGER:
            return new NBTTagIntArray(var1.asIntArray());
         case ARRAY_LONG:
            return new NBTTagLongArray(var1.asLongArray());
         default:
            return null;
      }
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      CompoundValue var2 = new CompoundValue();
      WorldServer var3 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var4 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      var2.put("type", new StringValue(IRegistry.BLOCK.getKey(var3.getType(var4).getBlock()).getKey()));
      TileEntity var5 = var3.getTileEntity(var4);
      if (var5 != null) {
         NBTTagCompound var6 = var5.save(new NBTTagCompound());
         if (var6.e() >= 5) {
            CompoundValue var7 = (CompoundValue)this.wrapValue(var6);
            var7.remove("id");
            var7.remove("x");
            var7.remove("y");
            var7.remove("z");
            var2.put("hologram", var7);
         }
      }

      CompoundValue var10 = new CompoundValue();
      IBlockData var11 = var3.getType(var4);
      UnmodifiableIterator var12 = var11.getStateMap().entrySet().iterator();

      while (var12.hasNext()) {
         Entry var8 = (Entry)var12.next();
         IBlockState var9 = (IBlockState)var8.getKey();
         var10.put(var9.a(), new StringValue(getBlockStatePropertyName(var9, (Comparable<?>)var8.getValue())));
      }

      if (!var10.isEmpty()) {
         var2.put("state", var10);
      }

      return !var2.isEmpty() ? var2 : null;
   }

   private static <T extends Comparable<T>> String getBlockStatePropertyName(IBlockState<T> var0, Comparable<?> var1) {
      return var0.a(var1);
   }

   @Override
   public boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3) {
      NBTTagCompound var4 = (NBTTagCompound)var2;
      NBTTagCompound var5 = (NBTTagCompound)var4.get("hologram");
      NBTTagCompound var6 = (NBTTagCompound)var4.get("state");
      NBTTagString var7 = (NBTTagString)var4.get("type");
      WorldServer var8 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var9 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      MinecraftKey var11 = new MinecraftKey(var7.asString());
      Optional var10;
      if (!(var10 = IRegistry.BLOCK.getOptional(var11)).isPresent()) {
         for (String var13 : (Collection<String>)var3.apply(var11.getKey())) {
            var10 = IRegistry.BLOCK.getOptional(new MinecraftKey(var13));
            if (var10.isPresent()) {
               break;
            }
         }
      }

      if (!var10.isPresent()) {
         return false;
      }

      IBlockData var18 = ((net.minecraft.server.v1_15_R1.Block)var10.get()).getBlockData();
      if (var6 != null) {
         BlockStateList var19 = ((net.minecraft.server.v1_15_R1.Block)var10.get()).getStates();

         for (String var14 : var6.getKeys()) {
            NBTBase var15 = var6.get(var14);
            if (var15.getTypeId() == 8) {
               IBlockState var16 = var19.a(var14);
               if (var16 != null) {
                  Optional var17 = var16.b(var15.asString());
                  if (var17.isPresent()) {
                     var18 = withBlockStateProperty(var18, var16, var17.get());
                  }
               }
            }
         }
      }

      IBlockData var20 = var8.getType(var9);
      var8.removeTileEntity(var9);
      if (var8.setTypeAndData(var9, var18, 1042)) {
         var8.getMinecraftWorld().notify(var9, var20, var18, 3);
      }

      if (var5 != null) {
         TileEntity var22 = var8.getTileEntity(var9);
         if (var22 != null) {
            var5.setInt("x", var1.getBlockX());
            var5.setInt("y", var1.getBlockY());
            var5.setInt("z", var1.getBlockZ());
            var22.load(var5);
         }
      }

      return true;
   }

   private static <T extends Comparable<T>, V extends T> IBlockData withBlockStateProperty(IBlockData var0, Object var1, Object var2) {
      return (IBlockData)var0.set((IBlockState)var1, (Comparable)var2);
   }

   @Override
   public Entity spawnEntityFromNbt(org.bukkit.World var1, EntityType var2, Object var3) {
      WorldServer var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.server.v1_15_R1.Entity var5 = ((EntityTypes)IRegistry.ENTITY_TYPE.get(new MinecraftKey(var2.getName()))).a(var4);
      var5.f((NBTTagCompound)var3);
      var4.addEntity(var5);
      return var5.getBukkitEntity();
   }

   @Override
   public void setBedBlock(Block var1, BlockFace var2, boolean var3) {
      CraftBlock var4 = (CraftBlock)var1;
      CraftBed var5 = (CraftBed)var4.getBlockData();
      var5.setFacing(var2);
      var5.setPart(var3 ? Part.HEAD : Part.FOOT);
      var4.setBlockData(var5, false);
   }

   @Override
   public void disableSitting(Entity var1) {
      EntityTameableAnimal var2 = (EntityTameableAnimal)((CraftEntity)var1).getHandle();
      PathfinderGoalSit var3 = new PathfinderGoalSit(var2) {
         public boolean canUse() {
            return false;
         }
      };

      try {
         Field var4 = ReflectionUtil.getDeclaredField(EntityTameableAnimal.class, "goalSit");
         PathfinderGoalSit var5 = (PathfinderGoalSit)var4.get(var2);
         var2.goalSelector.a(var5);
         var2.goalSelector.a(2, var3);
         var4.set(var2, var3);
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public Skin getPlayerSkin(Player var1) {
      GameProfile var2 = ((CraftPlayer)var1).getHandle().getProfile();
      if (var2.getProperties().isEmpty()) {
         return null;
      }

      Collection<Property> var3 = var2.getProperties().get("textures");
      if (var3.isEmpty()) {
         return null;
      }

      for (Property var5 : var3) {
         if (var5.getSignature() != null) {
            return Skin.of(var5.getValue(), var5.getSignature());
         }
      }

      return null;
   }

   @Nullable
   @Override
   public Collection<Player> getPlayersTrackingChunk(org.bukkit.World var1, int var2, int var3) {
      try {
         PlayerChunkMap var4 = ((CraftWorld)var1).getHandle().getChunkProvider().playerChunkMap;
         if (var4 == null) {
            return null;
         }

         ArrayList var5 = new ArrayList();
         var4.a(new ChunkCoordIntPair(var2, var3), false).forEach(var1x -> var5.add(var1x.getBukkitEntity()));
         return var5;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   @Override
   public List<Attribute> getAttributes(Player var1) {
      Collection<AttributeInstance> var2 = ((CraftPlayer)var1).getHandle().getAttributeMap().a();
      ArrayList var3 = new ArrayList(var2.size());

      for (AttributeInstance var5 : var2) {
         String var6 = var5.getAttribute().getName();
         double var7 = var5.getBaseValue();
         Set<AttributeModifier> var9 = var5.getModifiers();
         ArrayList var10 = new ArrayList(var9.size());

         for (AttributeModifier var12 : var9) {
            UUID var13 = var12.getUniqueId();
            String var14 = var12.getName();
            double var15 = var12.getAmount();
            int var17 = var12.getOperation().a();
            var10.add(new UuidModifier(var13, var14, var15, Operation.values()[var17]));
         }

         var3.add(new Attribute(var6, var7, var10));
      }

      return var3;
   }

   @Override
   public CompoundBase getItemNbt(ItemStack var1) {
      net.minecraft.server.v1_15_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var3 = new NBTTagCompound();
      return var2 != null ? (CompoundValue)this.wrapValue(var2.save(var3)) : null;
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      net.minecraft.server.v1_15_R1.ItemStack var2 = net.minecraft.server.v1_15_R1.ItemStack.a((NBTTagCompound)this.toNmsNbtTag(var1));
      return CraftItemStack.asBukkitCopy(var2);
   }

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var3 = new NBTTagCompound();
      var2.abilities.a(var3);
      return (CompoundBase)((CompoundValue)this.wrapValue(var3)).get("abilities", CompoundValue.class);
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      EntityPlayer var3 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var4 = new NBTTagCompound();
      var4.set("abilities", this.toNmsNbtTag(var2));
      var3.abilities.b(var4);
      var3.updateAbilities();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().combatTracker.getDeathMessage().getString();
   }

   @Override
   public BlockData getBlockData(Block var1) {
      return ((CraftBlock)var1).getBlockData();
   }

   private RegionFileCache getRegionFileCache(WorldServer var1) {
      try {
         Object var2 = ReflectionUtil.getDeclaredField(IChunkLoader.class, "a").get(var1.getChunkProvider().playerChunkMap);
         return (RegionFileCache)ReflectionUtil.getDeclaredField(IOWorker.class, "e").get(var2);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Override
   public Material fromLegacyMaterial(Material var1, byte var2) {
      CraftMagicNumbers var3 = (CraftMagicNumbers)CraftMagicNumbers.INSTANCE;
      return var3.fromLegacy(new MaterialData(var3.toLegacy(var1), var2));
   }

   @Override
   public void simulateChestOpening(org.bukkit.World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).d();
         } else if (var5 instanceof TileEntityLootable) {
            ((TileEntityLootable)var5).startOpen(this.getOrCreateDummyHuman(var5.getWorld()));
         }
      }
   }

   @Override
   public void simulateChestClosing(org.bukkit.World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).f();
         } else if (var5 instanceof TileEntityLootable) {
            ((TileEntityLootable)var5).closeContainer(this.getOrCreateDummyHuman(var5.getWorld()));
         }
      }
   }

   private EntityHuman getOrCreateDummyHuman(World var1) {
      for (Player var3 : Bukkit.getOnlinePlayers()) {
         if (var3.getGameMode() != GameMode.SPECTATOR) {
            return ((CraftPlayer)var3).getHandle();
         }
      }

      return new EntityHuman(var1, new GameProfile(UUID.randomUUID(), "asd")) {
         public boolean isSpectator() {
            return false;
         }

         public boolean isCreative() {
            return false;
         }
      };
   }

   @Override
   public void setBlockData(Block var1, BlockData var2, boolean var3) {
      ((CraftBlock)var1).setBlockData(var2, var3);
   }

   @Override
   public BlockData createBlockData(String var1) {
      try {
         return ((CraftServer)Bukkit.getServer()).createBlockData(var1);
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   @Override
   public BlockData createBlockData(Material var1) {
      return ((CraftServer)Bukkit.getServer()).createBlockData(var1);
   }

   @Override
   public BlockData createBlockData(Material var1, String var2) {
      return ((CraftServer)Bukkit.getServer()).createBlockData(var1, var2);
   }

   @Override
   public String getBlockKey(BlockData var1) {
      return IRegistry.BLOCK.getKey(((CraftBlockData)var1).getState().getBlock()).toString();
   }

   @Override
   public void setCustomTag(ItemMeta var1, String var2, ValueBase var3) {
      try {
         Map var4 = this.getUnhandledTags(var1);
         if (var3 == null) {
            var4.computeIfPresent(getNbtNamespace(), (var1x, var2x) -> {
               NBTTagCompound var3x = (NBTTagCompound)var2x;
               var3x.remove(var2);
               return var3x.isEmpty() ? null : var3x;
            });
            return;
         }

         NBTTagCompound var5 = (NBTTagCompound)var4.get(getNbtNamespace());
         if (var5 == null) {
            HashMap var7;
            NMSClass.unhandledTagsField.set(var1, var7 = new HashMap(var4));
            var7.put(getNbtNamespace(), var5 = new NBTTagCompound());
         }

         var5.set(var2, this.toNmsNbtTag(var3));
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public ValueBase getCustomTag(ItemMeta var1, String var2) {
      try {
         Map var3 = this.getUnhandledTags(var1);
         NBTTagCompound var4 = (NBTTagCompound)var3.get(getNbtNamespace());
         if (var4 == null) {
            return null;
         }

         NBTBase var5 = var4.get(var2);
         return var5 == null ? null : this.wrapValue(var5);
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   private Map<String, NBTBase> getUnhandledTags(ItemMeta var1) { try {
      return (Map<String, NBTBase>)NMSClass.unhandledTagsField.get(var1);
    } catch (Throwable _st) { throw R1_15._sneakyThrow(_st); } }

   @Override
   public void playPickupAnimation(Entity var1, Entity var2, int var3) {
      EntityLiving var4 = (EntityLiving)((CraftEntity)var1).getHandle();
      var4.receive(((CraftEntity)var2).getHandle(), var3);
   }

   @Override
   public boolean isChunkSectionEmpty(org.bukkit.World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();
      ChunkSection var6 = var5.getChunkAt(var2, var3).getSections()[var4];
      return var6 == null || var6.c();
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         NBTTagCompound var2 = MojangsonParser.parse(var1);
         return (CompoundBase)(var2 != null ? (CompoundBase)this.wrapValue(var2) : new CompoundValue());
      } catch (CommandSyntaxException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      net.minecraft.server.v1_15_R1.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var4 = (NBTTagCompound)this.toNmsNbtTag(var2);
      if (var4 != null && var3 != null) {
         if (var3.getTag() != null) {
            var3.getTag().a(var4);
         } else {
            var3.setTag(var4);
         }

         return CraftItemStack.asCraftMirror(var3);
      } else {
         return var1;
      }
   }

   @Override
   public String getItemNbtString(ItemStack var1) {
      net.minecraft.server.v1_15_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      return var2 != null && var2.getTag() != null ? var2.getTag().toString() : null;
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTBase var2 = this.toNmsNbtTag(var1);
      return var2 != null ? var2.toString() : null;
   }

   @Override
   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      EntityFireball var5 = ((CraftFireball)var1).getHandle();
      double var6 = var2.getX();
      double var8 = var2.getY();
      double var10 = var2.getZ();
      double var12 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
      if (var12 == 0.0) {
         throw new IllegalArgumentException("direction is zero");
      }

      var5.dirX = var6 / var12 * 0.1;
      var5.dirY = var8 / var12 * 0.1;
      var5.dirZ = var10 / var12 * 0.1;
      var5.setMot(var5.dirX * var3, var5.dirY * var3, var5.dirZ * var3);
      var5.velocityChanged = true;
   }

   @Override
   public void setMotd(String var1) {
      MinecraftServer.getServer().setMotd(var1);
   }

   @Override
   public float getAttackDamage(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = var2.s(0.5F);
      float var4 = (float)var2.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).getValue();
      float var5 = EnchantmentManager.a(var2.getItemInMainHand(), EnumMonsterType.UNDEFINED);
      var4 *= 0.2F + var3 * var3 * 0.8F;
      var5 *= var3;
      if (var4 <= 0.0F && var5 <= 0.0F) {
         return 0.0F;
      }

      boolean var6 = var3 > 0.9F;
      boolean var7 = var6
         && var2.fallDistance > 0.0F
         && !var2.onGround
         && !var2.isClimbing()
         && !var2.isInWater()
         && !var2.hasEffect(MobEffects.BLINDNESS)
         && !var2.isPassenger();
      var7 = var7 && !var2.isSprinting();
      if (var7) {
         var4 *= 1.5F;
      }

      return var4 + var5;
   }

   @Nullable
   @Override
   public Entity getEntityById(org.bukkit.World var1, int var2) {
      net.minecraft.server.v1_15_R1.Entity var3 = ((CraftWorld)var1).getHandle().getEntity(var2);
      return var3 != null ? var3.getBukkitEntity() : null;
   }

   @Override
   public Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2) {
      Object[] var3 = new Object[var2.size()];
      int var4 = 0;

      for (Entry var6 : var2.entrySet()) {
         var3[var4++] = new PacketPlayOutEntityEquipment(
            var1, EnumItemSlot.valueOf(((Slot)var6.getKey()).getInternalIdV9()), CraftItemStack.asNMSCopy((ItemStack)var6.getValue())
         );
      }

      return var3;
   }

   @Override
   public double getItemDamage(ItemStack var1) {
      net.minecraft.server.v1_15_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      Multimap var3 = var2.a(EnumItemSlot.MAINHAND);
      Collection<AttributeModifier> var4 = var3.get(GenericAttributes.ATTACK_DAMAGE.getName());
      double var5 = 1.0;
      if (!var4.isEmpty()) {
         double var7 = 1.0;

         for (AttributeModifier var10 : var4) {
            if (var10.getOperation() == net.minecraft.server.v1_15_R1.AttributeModifier.Operation.ADDITION) {
               var7 += var10.getAmount();
            }
         }

         double var13 = var7;

         for (AttributeModifier var12 : var4) {
            if (var12.getOperation() == net.minecraft.server.v1_15_R1.AttributeModifier.Operation.MULTIPLY_BASE) {
               var13 += var7 * var12.getAmount();
            }
         }

         for (AttributeModifier var15 : var4) {
            if (var15.getOperation() == net.minecraft.server.v1_15_R1.AttributeModifier.Operation.MULTIPLY_TOTAL) {
               var13 *= 1.0 + var7 * var15.getAmount();
            }
         }

         var5 = GenericAttributes.ATTACK_DAMAGE.a(var13);
      }

      return var5 + EnchantmentManager.a(var2, EnumMonsterType.UNDEFINED);
   }

   @Override
   public void registerCommand(String var1, Command var2) {
      SimpleCommandMap var3 = ((CraftServer)Bukkit.getServer()).getCommandMap();
      Map var4 = (Map)ReflectionUtil.getDeclaredFieldValue(SimpleCommandMap.class, "knownCommands", var3);
      var4.put(var1, var2);
   }

   @Override
   public void setCreditsScreen(Player var1, boolean var2) {
      this.sendPacket(var1, new PacketPlayOutGameStateChange(11, var2 ? 1.0F : 0.0F));
   }

   @Override
   public String getBiomeKey(org.bukkit.World var1, int var2, int var3, int var4) {
      try {
         Keyed var5 = (Keyed)org.bukkit.World.class.getMethod("getBiome", int.class, int.class, int.class).invoke(var2, var3, var4);
         return var5.toString();
      } catch (Exception var6) {
         throw new RuntimeException(var6);
      }
   }

   @Override
   public void setBiomeByKey(org.bukkit.World var1, int var2, int var3, int var4, String var5) {
      String[] var6 = Helper.get().split(var5, ':');
      if (var6.length == 2) {
         Biome var7 = (Biome)Registry.BIOME.get(new NamespacedKey(var6[0], var6[1]));
         if (var7 != null) {
            try {
               org.bukkit.World.class.getMethod("setBiome", int.class, int.class, int.class, Biome.class).invoke(var2, var3, var4, var7);
            } catch (Exception var9) {
               throw new RuntimeException(var9);
            }
         }
      }
   }

   @Override
   public HelpMap wrapHelpMap(HelpMap var1, final Runnable var2) {
      final SimpleHelpMap var3 = (SimpleHelpMap)var1;
      return new SimpleHelpMap((CraftServer)Bukkit.getServer()) {
         public synchronized void initializeGeneralTopics() {
            var3.initializeGeneralTopics();

            try {
               var2.run();
            } catch (Throwable var2x) {
               var2x.printStackTrace();
            }
         }
      };
   }

   @Override
   public void setHelpMap(HelpMap var1) {
      try {
         Field var2 = ReflectionUtil.getDeclaredField(CraftServer.class, "helpMap");
         var2.set(Bukkit.getServer(), var1);
      } catch (Exception var3) {
         var3.printStackTrace();
      }
   }

   @Nullable
   @Override
   public String getHurtSound(Entity var1) {
      EntityLiving var2 = (EntityLiving)((CraftEntity)var1).getHandle();

      try {
         SoundEffect var3 = (SoundEffect)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "getSoundHurt", new Class[]{DamageSource.class})
            .invoke(var2, DamageSource.GENERIC);
         return var3 == null ? null : IRegistry.SOUND_EVENT.getKey(var3).toString();
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Nullable
   @Override
   public String getDeathSound(Entity var1) {
      EntityLiving var2 = (EntityLiving)((CraftEntity)var1).getHandle();

      try {
         SoundEffect var3 = (SoundEffect)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "getSoundDeath", new Class[0]).invoke(var2);
         return var3 == null ? null : IRegistry.SOUND_EVENT.getKey(var3).toString();
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Override
   public boolean cancelBlockTick(org.bukkit.World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();

      try {
         Iterable var6 = (Iterable)ReflectionUtil.getDeclaredField(TickListServer.class, "nextTickList").get(var5.getBlockTickList());
         Iterator var7 = var6.iterator();

         while (var7.hasNext()) {
            NextTickListEntry var8 = (NextTickListEntry)var7.next();
            if (var8.a.getX() == var2 && var8.a.getY() == var3 && var8.a.getZ() == var4) {
               var7.remove();
               return true;
            }
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      }

      return false;
   }

   @Override
   public void fireworkBoost(Player var1, ItemStack var2) {
      WorldServer var3 = ((CraftWorld)var1.getWorld()).getHandle();
      EntityFireworks var4 = new EntityFireworks(var3, CraftItemStack.asNMSCopy(var2), ((CraftPlayer)var1).getHandle());
      var3.addEntity(var4);
   }

   @Override
   public void resetSpectatorTarget(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();

      try {
         ReflectionUtil.getDeclaredField(EntityPlayer.class, "spectatedEntity").set(var2, var2);
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
