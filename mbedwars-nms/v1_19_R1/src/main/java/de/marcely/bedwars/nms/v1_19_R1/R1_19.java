package de.marcely.bedwars.nms.v1_19_R1;

import com.google.common.collect.Multimap;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.EnumChatFormat;
import net.minecraft.core.BlockPosition;
import net.minecraft.core.IRegistry;
import net.minecraft.core.Position;
import net.minecraft.nbt.MojangsonParser;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagLongArray;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketDataSerializer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.PacketPlayOutCustomSoundEffect;
import net.minecraft.network.protocol.game.PacketPlayOutEntityEquipment;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutNamedSoundEffect;
import net.minecraft.network.protocol.game.PacketPlayOutOpenWindow;
import net.minecraft.network.protocol.game.PacketPlayOutPlayerInfo;
import net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeam;
import net.minecraft.network.protocol.game.PacketPlayOutUpdateTime;
import net.minecraft.network.protocol.game.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.PropertyManager;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.PlayerChunkMap;
import net.minecraft.server.level.WorldServer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.sounds.SoundCategory;
import net.minecraft.sounds.SoundEffect;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityInsentient;
import net.minecraft.world.entity.EntityLiving;
import net.minecraft.world.entity.EntityTameableAnimal;
import net.minecraft.world.entity.EnumItemSlot;
import net.minecraft.world.entity.EnumMonsterType;
import net.minecraft.world.entity.ai.attributes.AttributeModifiable;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.GenericAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.PathfinderGoalSelector;
import net.minecraft.world.entity.ai.goal.PathfinderGoalSit;
import net.minecraft.world.entity.ai.goal.PathfinderGoalWrapped;
import net.minecraft.world.entity.ai.navigation.Navigation;
import net.minecraft.world.entity.player.EntityHuman;
import net.minecraft.world.entity.player.PlayerAbilities;
import net.minecraft.world.entity.player.PlayerInventory;
import net.minecraft.world.entity.projectile.EntityFireball;
import net.minecraft.world.entity.projectile.EntityFireworks;
import net.minecraft.world.inventory.ContainerAccess;
import net.minecraft.world.inventory.ContainerAnvil;
import net.minecraft.world.inventory.ContainerAnvilAbstract;
import net.minecraft.world.inventory.Containers;
import net.minecraft.world.item.enchantment.EnchantmentManager;
import net.minecraft.world.level.ChunkCoordIntPair;
import net.minecraft.world.level.EnumGamemode;
import net.minecraft.world.level.World;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.block.state.BlockStateList;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import net.minecraft.world.phys.Vec3D;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreboardTeam;
import net.minecraft.world.scores.ScoreboardTeamBase.EnumNameTagVisibility;
import net.minecraft.world.scores.ScoreboardTeamBase.EnumTeamPush;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_19_R1.CraftServer;
import org.bukkit.craftbukkit.v1_19_R1.CraftSound;
import org.bukkit.craftbukkit.v1_19_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R1.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.v1_19_R1.block.CraftBlockStates;
import org.bukkit.craftbukkit.v1_19_R1.block.data.CraftBlockData;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftFireball;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_19_R1.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_19_R1.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_19_R1.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.v1_19_R1.util.CraftChatMessage;
import org.bukkit.craftbukkit.v1_19_R1.util.CraftMagicNumbers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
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
import de.marcely.bedwars.nms.handler.VersionHandler19;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R1_19 extends VersionHandler19 {
   private final Map<Integer, net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a> gameStateTypesMap = (Map<Integer, net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a>)ReflectionUtil.getDeclaredFieldValue(
      net.minecraft.network.protocol.game.PacketPlayOutGameStateChange.a.class, "a", (Object)null
   );
   private final Containers<?> anvilContainerType = HelperR1_19.getContainerTypeByKey("anvil");
   private final Field availableGoalsField = ReflectionUtil.getDeclaredField(PathfinderGoalSelector.class, "d");
   private final Field goalSelectorField;
   private final Method getServerPropertyMethod = ReflectionUtil.getDeclaredMethod(PropertyManager.class, "a", new Class[]{String.class, String.class});
   private final Field playerInfoEntriesField = ReflectionUtil.getDeclaredField(PacketPlayOutPlayerInfo.class, "b");
   private final Field anvilAccessField = ReflectionUtil.getDeclaredField(ContainerAnvilAbstract.class, "q");
   private final Method getInventoryMethod;
   private final Method getAbilitiesMethod;
   private final Method getCombatTrackerMethod;
   private final Method getMainHandItemMethod;
   private final Method isInWaterMethod;
   private final Method isPassengerMethod;
   private final Method getHurtSoundMethod;
   private final Method getDeathSoundMethod;
   private final Field permanentAttributeModifiersField;
   private final Field cameraField;

   public R1_19(int var1) {
      super(var1); try {
      this.goalSelectorField = EntityInsentient.class.getField("bS");
      this.getInventoryMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "fA" : "fB");
      this.getAbilitiesMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "fB" : "fC");
      this.getCombatTrackerMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "er" : "es");
      this.getMainHandItemMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "ez" : "eA");
      this.isInWaterMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "aR" : "aS");
      this.isPassengerMethod = EntityPlayer.class.getMethod(var1 >= 1 ? "bI" : "bJ");
      this.getHurtSoundMethod = ReflectionUtil.getDeclaredMethod(EntityLiving.class, "c", new Class[]{DamageSource.class});
      this.getDeathSoundMethod = ReflectionUtil.getDeclaredMethod(EntityLiving.class, "x_", new Class[0]);
      this.permanentAttributeModifiersField = ReflectionUtil.getDeclaredField(AttributeModifiable.class, "d");
      this.cameraField = ReflectionUtil.getDeclaredField(EntityPlayer.class, "cH");

      for (Field var5 : this.getClass().getDeclaredFields()) {
         if (Modifier.isPrivate(var5.getModifiers()) && !Modifier.isStatic(var5.getModifiers()) && var5.get(this) == null) {
            throw new SecurityException("Failed to initialize field " + var5.getName() + " (" + var5.getType().getName() + ")");
         }
      }
    } catch (Throwable _st) { throw R1_19._sneakyThrow(_st); } }

   @Override
   public Object toNmsNbt(ValueBase var1) {
      return this.toNmsNbtTag(var1);
   }

   @Override
   public Class<? extends BlockState> getBlockStateType(Material var1) {
      return CraftBlockStates.getBlockStateType(var1);
   }

   @Override
   public void navigateTo(Entity var1, Location var2) {
      EntityInsentient var3 = (EntityInsentient)((CraftEntity)var1).getHandle();
      Navigation var4 = (Navigation)var3.D();
      if (var2 == null) {
         var4.n();
      } else {
         var3.D().a(var2.getX(), var2.getY(), var2.getZ(), 1.0);
      }
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      PacketPlayOutUpdateTime var4 = new PacketPlayOutUpdateTime(var1.getPlayerTime(), var2, false);
      PlayerConnection var5 = HelperR1_19.getConnection(((CraftPlayer)var1).getHandle());
      var5.a(var4);
   }

   @Override
   public void sendScoreboardTeam(Collection<Player> var1, TeamInfo var2) {
      this.removeScoreboardTeam(var1, var2.getName());
      ScoreboardTeam var3 = new ScoreboardTeam(new Scoreboard(), var2.getName());
      if (!var2.getPrefix().isEmpty()) {
         var3.b(CraftChatMessage.fromStringOrNull(var2.getPrefix()));
      }

      if (!var2.getSuffix().isEmpty()) {
         var3.c(CraftChatMessage.fromStringOrNull(var2.getSuffix()));
      }

      if (var2.getColor() != null) {
         var3.a(EnumChatFormat.a(var2.getColor().getChar()));
      }

      var3.a(EnumNameTagVisibility.values()[var2.getNameTagVisibility().ordinal()]);
      var3.a(EnumTeamPush.values()[var2.getCollisionRule().ordinal()]);
      var3.g().addAll(var2.getEntries());
      PacketPlayOutScoreboardTeam var4 = PacketPlayOutScoreboardTeam.a(var3, true);

      for (Player var6 : var1) {
         HelperR1_19.getConnection(((CraftPlayer)var6).getHandle()).a(var4);
      }
   }

   @Override
   public void removeScoreboardTeam(Collection<Player> var1, String var2) {
      ByteBuf var3 = Unpooled.directBuffer();

      try {
         PacketDataSerializer var4 = new PacketDataSerializer(var3);
         var4.a(var2);
         var4.writeByte(1);
         PacketPlayOutScoreboardTeam var5 = new PacketPlayOutScoreboardTeam(var4);

         for (Player var7 : var1) {
            HelperR1_19.getConnection(((CraftPlayer)var7).getHandle()).a(var5);
         }
      } finally {
         var3.release();
      }
   }

   @Override
   public void sendGameModePacket(Player var1, int var2) {
      HelperR1_19.sendGameStatePacket(var1, PacketPlayOutGameStateChange.d, var2);
   }

   @Override
   public void sendPlayerInfoGameMode(Player var1, List<Player> var2, int var3) {
      EntityPlayer var4 = ((CraftPlayer)var1).getHandle();
      PacketPlayOutPlayerInfo var5 = new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.b, new EntityPlayer[]{var4});

      try {
         for (Object var8 : (List)this.playerInfoEntriesField.get(var5)) {
            for (Field var12 : var8.getClass().getDeclaredFields()) {
               if (var12.getType() == EnumGamemode.class) {
                  var12.setAccessible(true);
                  var12.set(var8, EnumGamemode.a(var3));
                  break;
               }
            }
         }
      } catch (Exception var13) {
         var13.printStackTrace();
      }

      for (Player var15 : var2) {
         HelperR1_19.getConnection(((CraftPlayer)var15).getHandle()).a(var5);
      }
   }

   @Override
   public Inventory openAnvilGUI(AnvilGUI var1, Player var2) {
      EntityPlayer var3 = ((CraftPlayer)var2).getHandle();
      final Location var4 = var2.getLocation().clone();
      int var5 = var3.nextContainerCounter();
      PlayerInventory var6 = null;

      try {
         var6 = (PlayerInventory)this.getInventoryMethod.invoke(var3);
      } catch (Exception var11) {
         var11.printStackTrace();
      }

      ContainerAnvil var7 = new ContainerAnvil(var5, var6) {
         public boolean canUse(EntityHuman var1) {
            return true;
         }

         public void onClose(EntityHuman var1) {
         }
      };

      try {
         this.anvilAccessField.set(var7, new ContainerAccess() {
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
      } catch (IllegalArgumentException | IllegalAccessException | SecurityException var10) {
         var10.printStackTrace();
      }

      Inventory var8 = var7.getBukkitView().getTopInventory();
      var8.setItem(0, createAnvilInputItem(var1));
      PacketPlayOutOpenWindow var9 = new PacketPlayOutOpenWindow(var5, this.anvilContainerType, CraftChatMessage.fromStringOrNull(var1.getTitle()));
      HelperR1_19.getConnection(var3).a(var9);
      var3.bU = var7;
      var3.a(var7);
      return var8;
   }

   @Override
   public String getServerProperty(String var1) {
      try {
         return (String)this.getServerPropertyMethod.invoke(((DedicatedServer)MinecraftServer.getServer()).a(), var1, null);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @Override
   public void teleportWithoutEvent(Entity var1, Location var2) {
      WorldServer var3 = ((CraftWorld)var2.getWorld()).getHandle();
      if (!(var1 instanceof CraftPlayer)) {
         net.minecraft.world.entity.Entity var4 = ((CraftEntity)var1).getHandle();
         if (!var2.getWorld().equals(var1.getWorld())) {
            try {
               try {
                  var4.teleportTo(var3, new BlockPosition(var2.getX(), var2.getY(), var2.getZ()));
               } catch (Exception var6) {
                  net.minecraft.world.entity.Entity.class
                     .getMethod("teleportTo", WorldServer.class, Position.class)
                     .invoke(var4, var3, new Position(var2.getX(), var2.getY(), var2.getZ()));
               }
            } catch (Exception var7) {
               var7.printStackTrace();
            }

            return;
         }

         var4.a(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var4.l(var2.getYaw());
      } else {
         EntityPlayer var8 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            HelperR1_19.getConnection(var8).teleport(var2);
         } else {
            CraftServer var5 = (CraftServer)Bukkit.getServer();
            var5.getHandle().respawn(var8, var3, true, var2, true);
         }
      }
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      HelperR1_19.getConnection(((CraftPlayer)var1).getHandle()).a((Packet)var2);
   }

   @Override
   public CompoundBase getEntityNbt(Entity var1) {
      return (CompoundValue)this.wrapValue(((CraftEntity)var1).getHandle().f(new NBTTagCompound()));
   }

   private ValueBase wrapValue(NBTBase var1) {
      switch (var1.a()) {
         case 0:
         default:
            return null;
         case 1:
            return new ByteValue(((NBTTagByte)var1).h());
         case 2:
            return new ShortValue(((NBTTagShort)var1).g());
         case 3:
            return new IntValue(((NBTTagInt)var1).f());
         case 4:
            return new LongValue(((NBTTagLong)var1).e());
         case 5:
            return new FloatValue(((NBTTagFloat)var1).j());
         case 6:
            return new DoubleValue(((NBTTagDouble)var1).i());
         case 7:
            return new ByteArrayValue(((NBTTagByteArray)var1).d());
         case 8:
            return new StringValue(var1.e_());
         case 9:
            NBTTagList var7 = (NBTTagList)var1;
            CollectionValue var8 = new CollectionValue(new ArrayList(var7.size()));

            for (NBTBase var10 : var7) {
               ValueBase var11 = this.wrapValue(var10);
               if (var11 != null) {
                  var8.add(var11);
               }
            }

            return var8;
         case 10:
            NBTTagCompound var2 = (NBTTagCompound)var1;
            CompoundValue var3 = new CompoundValue();

            for (String var5 : var2.d()) {
               ValueBase var6 = this.wrapValue(var2.c(var5));
               if (var6 != null) {
                  var3.put(var5, var6);
               }
            }

            return var3;
         case 11:
            return new IntArrayValue(((NBTTagIntArray)var1).f());
         case 12:
            return new LongArrayValue(((NBTTagLongArray)var1).f());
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
                  var2.a((String)var4.getKey(), var5);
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
      var2.put("type", new StringValue(HelperR1_19.getBlockKey(var3.a_(var4).b()).a()));
      TileEntity var5 = var3.c_(var4);
      if (var5 != null) {
         NBTTagCompound var7 = var5.m();
         if (var7.e() >= 5) {
            CompoundValue var8 = (CompoundValue)this.wrapValue(var7);
            var8.remove("id");
            var8.remove("x");
            var8.remove("y");
            var8.remove("z");
            var2.put("hologram", var8);
         }
      }

      CompoundValue var10 = new CompoundValue();
      IBlockData var6 = var3.a_(var4);
      UnmodifiableIterator var11 = var6.w().entrySet().iterator();

      while (var11.hasNext()) {
         Entry var12 = (Entry)var11.next();
         IBlockState var9 = (IBlockState)var12.getKey();
         var10.put(var9.f(), new StringValue(HelperR1_19.getBlockStatePropertyName(var9, (Comparable)var12.getValue())));
      }

      if (!var10.isEmpty()) {
         var2.put("state", var10);
      }

      return !var2.isEmpty() ? var2 : null;
   }

   @Override
   public boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3) {
      NBTTagCompound var4 = (NBTTagCompound)var2;
      NBTTagCompound var5 = (NBTTagCompound)var4.c("hologram");
      NBTTagCompound var6 = (NBTTagCompound)var4.c("state");
      NBTTagString var7 = (NBTTagString)var4.c("type");
      WorldServer var8 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var9 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      if (var7 == null) {
         return false;
      }

      MinecraftKey var11 = new MinecraftKey(var7.e_());
      Optional var10;
      if (!(var10 = HelperR1_19.getBlockOptional(var11)).isPresent()) {
         for (String var13 : (Collection<String>)var3.apply(var11.a())) {
            var10 = HelperR1_19.getBlockOptional(new MinecraftKey(var13));
            if (var10.isPresent()) {
               break;
            }
         }
      }

      if (!var10.isPresent()) {
         return false;
      }

      IBlockData var18 = ((Block)var10.get()).m();
      if (var6 != null) {
         BlockStateList var19 = ((Block)var10.get()).k();

         for (String var14 : var6.d()) {
            NBTBase var15 = var6.c(var14);
            if (var15.a() == 8) {
               IBlockState var16 = var19.a(var14);
               if (var16 != null) {
                  Optional var17 = var16.b(var15.e_());
                  if (var17.isPresent()) {
                     var18 = HelperR1_19.withBlockStateProperty(var18, var16, var17.get());
                  }
               }
            }
         }
      }

      int var20 = var1.getBlockX();
      int var22 = var1.getBlockZ();
      Chunk var23 = var8.d(var20 >> 4, var22 >> 4);
      IBlockData var24 = var23.a_(var9);
      boolean var25 = var8.a(var9, var18, 1042);
      if (var25) {
         var8.a(var9, var24, var18, 3);
      }

      if (var5 != null) {
         TileEntity var26 = var8.c_(var9);
         if (var26 != null) {
            var5.a("x", var1.getBlockX());
            var5.a("y", var1.getBlockY());
            var5.a("z", var1.getBlockZ());
            var26.a(var5);
         }
      }

      return true;
   }

   @Override
   public Entity spawnEntityFromNbt(org.bukkit.World var1, EntityType var2, Object var3) {
      WorldServer var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.world.entity.Entity var5 = HelperR1_19.getEntityTypeByKey(var2.getName()).a(var4);
      var5.g((NBTTagCompound)var3);
      var4.e(var5);
      return var5.getBukkitEntity();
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
         PathfinderGoalSelector var4 = (PathfinderGoalSelector)this.goalSelectorField.get(var2);
         Set var5 = (Set)this.availableGoalsField.get(var4);
         Iterator var6 = var5.iterator();
         ArrayList var7 = new ArrayList(2);

         while (var6.hasNext()) {
            PathfinderGoalWrapped var8 = (PathfinderGoalWrapped)var6.next();
            if (var8.k() instanceof PathfinderGoalSit) {
               var6.remove();
               var7.add(new PathfinderGoalWrapped(var8.i(), var3));
            }
         }

         var5.addAll(var7);
      } catch (Exception var9) {
         var9.printStackTrace();
      }
   }

   @Override
   public Skin getPlayerSkin(Player var1) {
      GameProfile var2 = ((CraftPlayer)var1).getProfile();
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
         PlayerChunkMap var4 = HelperR1_19.getChunkProvider(var1).a;
         if (var4 == null) {
            return null;
         }

         ArrayList var5 = new ArrayList();
         var4.a(new ChunkCoordIntPair(var2, var3), false).forEach(var1x -> {
            if (var1x != null) {
               var5.add(var1x.getBukkitEntity());
            }
         });
         return var5;
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   @Override
   public CompoundBase getItemNbt(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var3 = new NBTTagCompound();
      return var2 != null ? (CompoundValue)this.wrapValue(var2.b(var3)) : null;
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      net.minecraft.world.item.ItemStack var2 = net.minecraft.world.item.ItemStack.a((NBTTagCompound)this.toNmsNbtTag(var1));
      return CraftItemStack.asBukkitCopy(var2);
   }

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var3 = new NBTTagCompound();

      try {
         PlayerAbilities var4 = (PlayerAbilities)this.getAbilitiesMethod.invoke(var2);
         var4.a(var3);
      } catch (Exception var5) {
         var5.printStackTrace();
      }

      return (CompoundBase)((CompoundValue)this.wrapValue(var3)).get("abilities", CompoundValue.class);
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      EntityPlayer var3 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var4 = new NBTTagCompound();
      var4.a("abilities", this.toNmsNbtTag(var2));

      try {
         ((PlayerAbilities)this.getAbilitiesMethod.invoke(var3)).b(var4);
      } catch (Exception var6) {
         var6.printStackTrace();
      }

      var3.w();
   }

   @Override
   public String getDeathMessage(Player var1) {
      try {
         return ((CombatTracker)this.getCombatTrackerMethod.invoke(((CraftPlayer)var1).getHandle())).b().getString();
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
   public String getBlockKey(BlockData var1) {
      return HelperR1_19.getBlockKey(((CraftBlockData)var1).getState().b()).toString();
   }

   @Override
   public Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2) {
      ArrayList var3 = new ArrayList(var2.size());

      for (Entry var5 : var2.entrySet()) {
         var3.add(new Pair(EnumItemSlot.valueOf(((Slot)var5.getKey()).getInternalIdV9()), CraftItemStack.asNMSCopy((ItemStack)var5.getValue())));
      }

      return new Object[]{new PacketPlayOutEntityEquipment(var1, var3)};
   }

   @Override
   public void setCustomTag(ItemMeta var1, String var2, @Nullable ValueBase var3) {
      try {
         Map var4 = ((CraftPersistentDataContainer)var1.getPersistentDataContainer()).getRaw();
         if (var3 == null) {
            NBTTagCompound var7 = (NBTTagCompound)var4.get(getNbtNamespace());
            if (var7 == null) {
               return;
            }

            var7.r(var2);
            if (var7.f()) {
               var4.remove(getNbtNamespace());
            }

            return;
         }

         NBTTagCompound var5 = (NBTTagCompound)var4.computeIfAbsent(getNbtNamespace(), var0 -> new NBTTagCompound());
         var5.a(var2, this.toNmsNbtTag(var3));
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public ValueBase getCustomTag(ItemMeta var1, String var2) {
      try {
         Map var3 = ((CraftPersistentDataContainer)var1.getPersistentDataContainer()).getRaw();
         NBTTagCompound var4 = (NBTTagCompound)var3.get(getNbtNamespace());
         if (var4 == null) {
            return null;
         }

         NBTBase var5 = var4.c(var2);
         return var5 == null ? null : this.wrapValue(var5);
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   @Override
   public void playPickupAnimation(Entity var1, Entity var2, int var3) {
      EntityLiving var4 = (EntityLiving)((CraftEntity)var1).getHandle();
      var4.a(((CraftEntity)var2).getHandle(), var3);
   }

   @Override
   public boolean isChunkSectionEmpty(org.bukkit.World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();
      ChunkSection var6 = var5.d(var2, var3).b(var5.e(var4 << 4));
      return var6 == null || var6.c();
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try { if (false) throw (CommandSyntaxException)null;
         NBTTagCompound var2 = MojangsonParser.a(var1);
         return (CompoundBase)(var2 != null ? (CompoundBase)this.wrapValue(var2) : new CompoundValue());
      } catch (CommandSyntaxException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var4 = (NBTTagCompound)this.toNmsNbtTag(var2);
      if (var4 == null) {
         return var1;
      }

      if (var3.u() != null) {
         var3.u().a(var4);
      } else {
         var3.c(var4);
      }

      return CraftItemStack.asCraftMirror(var3);
   }

   @Override
   public String getItemNbtString(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      return var2 != null && var2.u() != null ? var2.u().toString() : null;
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTBase var2 = this.toNmsNbtTag(var1);
      return var2 != null ? var2.toString() : null;
   }

   @Override
   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      EntityFireball var5 = ((CraftFireball)var1).getHandle();
      var5.setDirection(var2.getX(), var2.getY(), var2.getZ());
      var5.n(var5.b * var3, var5.c * var3, var5.d * var3);
      var5.D = true;
   }

   @Override
   public void setMotd(String var1) {
      MinecraftServer.getServer().d(var1);
   }

   @Override
   public float getAttackDamage(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = var2.v(0.5F);
      float var4 = (float)var2.b(GenericAttributes.f);
      float var5 = 0.0F;
      boolean var6 = false;
      boolean var7 = false;

      try {
         var5 = EnchantmentManager.a((net.minecraft.world.item.ItemStack)this.getMainHandItemMethod.invoke(var2), EnumMonsterType.a);
         var6 = (Boolean)this.isInWaterMethod.invoke(var2);
         var7 = (Boolean)this.isPassengerMethod.invoke(var2);
      } catch (Exception var10) {
         var10.printStackTrace();
      }

      var4 *= 0.2F + var3 * var3 * 0.8F;
      var5 *= var3;
      if (var4 <= 0.0F && var5 <= 0.0F) {
         return 0.0F;
      }

      boolean var8 = var3 > 0.9F;
      boolean var9 = var8 && var2.K > 0.0F && !var2.aw() && !var2.b_() && !var6 && !var2.a(MobEffects.o) && !var7;
      var9 = var9 && !var2.bO();
      if (var9) {
         var4 *= 1.5F;
      }

      return var4 + var5;
   }

   @Nullable
   @Override
   public Entity getEntityById(org.bukkit.World var1, int var2) {
      net.minecraft.world.entity.Entity var3 = ((CraftWorld)var1).getHandle().a(var2);
      return var3 != null ? var3.getBukkitEntity() : null;
   }

   @Override
   public double getItemDamage(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      Multimap var3 = var2.a(EnumItemSlot.a);
      Collection<AttributeModifier> var4 = var3.get(GenericAttributes.f);
      double var5 = 1.0;
      if (!var4.isEmpty()) {
         double var7 = 1.0;

         for (AttributeModifier var10 : var4) {
            if (var10.c() == Operation.a) {
               var7 += var10.d();
            }
         }

         double var13 = var7;

         for (AttributeModifier var12 : var4) {
            if (var12.c() == Operation.b) {
               var13 += var7 * var12.d();
            }
         }

         for (AttributeModifier var15 : var4) {
            if (var15.c() == Operation.c) {
               var13 *= 1.0 + var7 * var15.d();
            }
         }

         var5 = GenericAttributes.f.a(var13);
      }

      return var5 + EnchantmentManager.a(var2, EnumMonsterType.a);
   }

   @Override
   public void registerCommand(String var1, Command var2) {
      SimpleCommandMap var3 = ((CraftServer)Bukkit.getServer()).getCommandMap();
      Map var4 = (Map)ReflectionUtil.getDeclaredFieldValue(SimpleCommandMap.class, "knownCommands", var3);
      var4.put(var1, var2);
   }

   @Override
   public void setCreditsScreen(Player var1, boolean var2) {
      this.sendPacket(var1, new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.l, var2 ? 1.0F : 0.0F));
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
         SoundEffect var3 = (SoundEffect)this.getHurtSoundMethod.invoke(var2, DamageSource.n);
         return var3 == null ? null : IRegistry.S.b(var3).toString();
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
         SoundEffect var3 = (SoundEffect)this.getDeathSoundMethod.invoke(var2);
         return var3 == null ? null : IRegistry.S.b(var3).toString();
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Override
   public void playSoundWithSeed(Location var1, String var2, float var3, float var4, long var5) {
      PacketPlayOutCustomSoundEffect var7 = new PacketPlayOutCustomSoundEffect(
         new MinecraftKey(var2), SoundCategory.a, new Vec3D(var1.getX(), var1.getY(), var1.getZ()), var3, var4, var5
      );
      WorldServer var8 = ((CraftWorld)var1.getWorld()).getHandle();
      var8.n().ac().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var8.ab(), var7);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6) {
      PacketPlayOutCustomSoundEffect var8 = new PacketPlayOutCustomSoundEffect(
         new MinecraftKey(var3), SoundCategory.a, new Vec3D(var2.getX(), var2.getY(), var2.getZ()), var4, var5, var6
      );
      this.sendPacket(var1, var8);
   }

   @Override
   public void playSoundWithSeed(Location var1, Sound var2, float var3, float var4, long var5) {
      PacketPlayOutNamedSoundEffect var7 = new PacketPlayOutNamedSoundEffect(
         CraftSound.getSoundEffect(var2), SoundCategory.a, var1.getX(), var1.getY(), var1.getZ(), var3, var4, var5
      );
      WorldServer var8 = ((CraftWorld)var1.getWorld()).getHandle();
      var8.n().ac().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var8.ab(), var7);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6) {
      PacketPlayOutNamedSoundEffect var8 = new PacketPlayOutNamedSoundEffect(
         CraftSound.getSoundEffect(var3), SoundCategory.a, var2.getX(), var2.getY(), var2.getZ(), var4, var5, var6
      );
      this.sendPacket(var1, var8);
   }

   @Override
   public Set<Object> getAttributeModifierKeys(AttributeInstance var1) {
      Object var2 = ReflectionUtil.getDeclaredFieldValue(CraftAttributeInstance.class, "handle", var1);
      Set<AttributeModifier> var3 = (Set<AttributeModifier>)ReflectionUtil.getFieldValue(this.permanentAttributeModifiersField, var2);
      return (Set<Object>)(Set<?>)var3.stream().map(var0 -> var0.a()).collect(FastUtil.toSetCollector());
   }

   @Override
   public void fireworkBoost(Player var1, ItemStack var2) {
      WorldServer var3 = ((CraftWorld)var1.getWorld()).getHandle();
      EntityFireworks var4 = new EntityFireworks(var3, CraftItemStack.asNMSCopy(var2), ((CraftPlayer)var1).getHandle());
      var3.b(var4);
   }

   @Override
   public void resetSpectatorTarget(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();

      try {
         this.cameraField.set(var2, var2);
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
