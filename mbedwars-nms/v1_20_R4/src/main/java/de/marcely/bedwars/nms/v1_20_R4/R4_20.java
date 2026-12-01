package de.marcely.bedwars.nms.v1_20_R4;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.EnumChatFormat;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.item.ArgumentParserItemStack;
import net.minecraft.commands.arguments.item.ArgumentPredicateItemStack;
import net.minecraft.core.BlockPosition;
import net.minecraft.core.Holder;
import net.minecraft.core.IRegistryCustom;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.DynamicOpsNBT;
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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.IChatBaseComponent;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.PacketPlayOutEntityEquipment;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutOpenWindow;
import net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeam;
import net.minecraft.network.protocol.game.PacketPlayOutUpdateTime;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.b;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.PropertyManager;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.PlayerChunkMap;
import net.minecraft.server.level.WorldServer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.util.datafix.DataConverterRegistry;
import net.minecraft.util.datafix.fixes.DataConverterTypes;
import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityInsentient;
import net.minecraft.world.entity.EntityLiving;
import net.minecraft.world.entity.EntityTameableAnimal;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EnumItemSlot;
import net.minecraft.world.entity.ai.attributes.AttributeBase;
import net.minecraft.world.entity.ai.attributes.AttributeModifiable;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.GenericAttributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.PathfinderGoalSit;
import net.minecraft.world.entity.ai.goal.PathfinderGoalWrapped;
import net.minecraft.world.entity.ai.navigation.Navigation;
import net.minecraft.world.entity.player.EntityHuman;
import net.minecraft.world.entity.player.PlayerAbilities;
import net.minecraft.world.entity.player.PlayerInventory;
import net.minecraft.world.entity.projectile.EntityFireball;
import net.minecraft.world.inventory.ContainerAccess;
import net.minecraft.world.inventory.ContainerAnvil;
import net.minecraft.world.inventory.ContainerAnvilAbstract;
import net.minecraft.world.inventory.Containers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentManager;
import net.minecraft.world.level.ChunkCoordIntPair;
import net.minecraft.world.level.EnumGamemode;
import net.minecraft.world.level.World;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ITileEntity;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.block.state.BlockStateList;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import net.minecraft.world.phys.Vec3D;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreboardObjective;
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
import org.bukkit.craftbukkit.v1_20_R4.CraftRegistry;
import org.bukkit.craftbukkit.v1_20_R4.CraftServer;
import org.bukkit.craftbukkit.v1_20_R4.CraftWorld;
import org.bukkit.craftbukkit.v1_20_R4.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.v1_20_R4.block.CraftBlockStates;
import org.bukkit.craftbukkit.v1_20_R4.block.data.CraftBlockData;
import org.bukkit.craftbukkit.v1_20_R4.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_20_R4.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_20_R4.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_20_R4.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_20_R4.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.v1_20_R4.util.CraftChatMessage;
import org.bukkit.craftbukkit.v1_20_R4.util.CraftMagicNumbers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRespawnEvent.RespawnReason;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.scoreboard.Objective;
import org.bukkit.util.Vector;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nms.handler.VersionHandler20;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R4_20 extends VersionHandler20 {
   private final Constructor<?> scoreboardTeamPacketConstructor;
   private final Method getServerPropertyMethod;
   private final Field playerInfoEntriesField;
   private final Field anvilAccessField;
   private final Field permanentAttributeModifiersField;
   private final Constructor<?> itemFixDataConstructor;
   private final Method itemFixResultMethod;
   private final Method itemFixApplyMethod;

   public R4_20(int var1) {
      super(var1); try {
      Class var2 = Class.forName(ItemStackComponentizationFix.class.getName() + "$a");
      this.getServerPropertyMethod = ReflectionUtil.getDeclaredMethod(PropertyManager.class, "a", new Class[]{String.class, String.class});
      this.playerInfoEntriesField = ReflectionUtil.getDeclaredField(ClientboundPlayerInfoUpdatePacket.class, "c");
      this.anvilAccessField = ReflectionUtil.getDeclaredField(ContainerAnvilAbstract.class, "o");
      this.scoreboardTeamPacketConstructor = ReflectionUtil.getDeclaredConstructor(PacketPlayOutScoreboardTeam.class, new Class[]{RegistryFriendlyByteBuf.class});
      this.itemFixDataConstructor = ReflectionUtil.getDeclaredConstructor(var2, new Class[]{String.class, int.class, Dynamic.class});
      this.itemFixResultMethod = ReflectionUtil.getDeclaredMethod(var2, "a", new Class[0]);
      this.itemFixApplyMethod = ReflectionUtil.getDeclaredMethod(ItemStackComponentizationFix.class, "a", new Class[]{var2, Dynamic.class});
      this.permanentAttributeModifiersField = ReflectionUtil.getDeclaredField(AttributeModifiable.class, "d");

      for (Field var6 : this.getClass().getDeclaredFields()) {
         if (Modifier.isPrivate(var6.getModifiers()) && !Modifier.isStatic(var6.getModifiers()) && var6.get(this) == null) {
            throw new SecurityException("Failed to initialize field " + var6.getName() + " (" + var6.getType().getName() + ")");
         }
      }
    } catch (Throwable _st) { throw R4_20._sneakyThrow(_st); } }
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
      Navigation var4 = (Navigation)var3.K();
      if (var2 == null) {
         var4.n();
      } else {
         var3.K().a(var2.getX(), var2.getY(), var2.getZ(), 1.0);
      }
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      PacketPlayOutUpdateTime var4 = new PacketPlayOutUpdateTime(var1.getPlayerTime(), var2, false);
      PlayerConnection var5 = HelperR4_20.getConnection(((CraftPlayer)var1).getHandle());
      var5.b(var4);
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
         HelperR4_20.getConnection(((CraftPlayer)var6).getHandle()).b(var4);
      }
   }

   @Override
   public void removeScoreboardTeam(Collection<Player> var1, String var2) {
      ByteBuf var3 = Unpooled.directBuffer();

      try {
         RegistryFriendlyByteBuf var4 = new RegistryFriendlyByteBuf(var3, IRegistryCustom.b);
         var4.a(var2);
         var4.k(1);

         try {
            PacketPlayOutScoreboardTeam var5 = (PacketPlayOutScoreboardTeam)this.scoreboardTeamPacketConstructor.newInstance(var4);

            for (Player var7 : var1) {
               HelperR4_20.getConnection(((CraftPlayer)var7).getHandle()).b(var5);
            }
         } catch (Exception var11) {
            var11.printStackTrace();
         }
      } finally {
         var3.release();
      }
   }

   @Override
   public void sendGameModePacket(Player var1, int var2) {
      HelperR4_20.sendGameStatePacket(var1, PacketPlayOutGameStateChange.e, var2);
   }

   @Override
   public void sendPlayerInfoGameMode(Player var1, List<Player> var2, int var3) {
      EntityPlayer var4 = ((CraftPlayer)var1).getHandle();
      ClientboundPlayerInfoUpdatePacket var5 = new ClientboundPlayerInfoUpdatePacket(
         net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.a.c, var4
      );

      try {
         List<b> var6 = (List<b>)this.playerInfoEntriesField.get(var5);
         if (!var6.isEmpty()) {
            ArrayList var7 = new ArrayList(var6.size());

            for (b var9 : var6) {
               var7.add(new b(var9.a(), var9.b(), var9.c(), var9.d(), EnumGamemode.a(var3), var9.f(), var9.g()));
               this.playerInfoEntriesField.set(var5, var7);
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
      }

      for (Player var12 : var2) {
         HelperR4_20.getConnection(((CraftPlayer)var12).getHandle()).b(var5);
      }
   }

   @Override
   public Inventory openAnvilGUI(AnvilGUI var1, Player var2) {
      EntityPlayer var3 = ((CraftPlayer)var2).getHandle();
      final Location var4 = var2.getLocation().clone();
      int var5 = var3.nextContainerCounter();
      PlayerInventory var6 = var3.gc();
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
               return new BlockPosition(var4.getBlockX(), var4.getBlockY(), var4.getBlockZ());
            }
         });
      } catch (IllegalArgumentException | IllegalAccessException | SecurityException var10) {
         var10.printStackTrace();
      }

      var7.setTitle(IChatBaseComponent.i());
      Inventory var8 = var7.getBukkitView().getTopInventory();
      var8.setItem(0, createAnvilInputItem(var1));
      PacketPlayOutOpenWindow var9 = new PacketPlayOutOpenWindow(var5, Containers.i, CraftChatMessage.fromStringOrNull(var1.getTitle()));
      HelperR4_20.getConnection(var3).b(var9);
      var3.cb = var7;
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
            var4.teleportTo(var3, new Vec3D(var2.getX(), var2.getY(), var2.getZ()));
            return;
         }

         var4.a(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var4.n(var2.getYaw());
      } else {
         EntityPlayer var6 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            HelperR4_20.getConnection(var6).teleport(var2);
         } else {
            CraftServer var5 = (CraftServer)Bukkit.getServer();
            var5.getHandle().respawn(var6, var3, true, var2, true, RespawnReason.PLUGIN);
         }
      }
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      HelperR4_20.getConnection(((CraftPlayer)var1).getHandle()).b((Packet)var2);
   }

   @Override
   public CompoundBase getEntityNbt(Entity var1) {
      return HelperR4_20.wrapCompound(((CraftEntity)var1).getHandle().f(new NBTTagCompound()));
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

   @Override
   public Object upgradeEntityNbt(Object var1, int var2) {
      NBTTagCompound var3 = (NBTTagCompound)var1;
      NBTTagString var4 = (NBTTagString)var3.c("type");
      if (var4 == null) {
         return var3;
      }

      int var5 = SharedConstants.b().d().c();
      MinecraftKey var6 = MinecraftKey.a(var4.s_());
      Optional var7 = BuiltInRegistries.e.b(var6);
      if (!var7.isPresent()) {
         Dynamic var8 = new Dynamic(DynamicOpsNBT.a, NBTTagString.a(var6.toString()));
         Dynamic var9 = DataConverterRegistry.a().update(DataConverterTypes.C, var8, var2, var5);
         var6 = MinecraftKey.a(((NBTBase)var9.getValue()).s_());
         var7 = BuiltInRegistries.e.b(var6);
         if (!var7.isPresent()) {
            return var3;
         }

         var3.a("type", (NBTBase)var9.getValue());
      }

      NBTTagCompound var13 = (NBTTagCompound)var3.c("hologram");
      if (var13 != null && var7.get() instanceof ITileEntity) {
         MinecraftKey var14 = var6;
         if (!BuiltInRegistries.k.d(var14)) {
            final net.minecraft.world.level.block.state.IBlockData var0 = ((net.minecraft.world.level.block.Block)var7.get()).o();
            var14 = ((java.util.stream.Stream<net.minecraft.world.level.block.entity.TileEntityTypes>)BuiltInRegistries.k.s()).filter(var1x -> var1x.a(var0)).findFirst().map(var2x -> (MinecraftKey)BuiltInRegistries.k.b(var2x)).orElse(null);
            if (var14 == null) {
               return var3;
            }
         }

         NBTTagCompound var10 = var13.i();
         var10.a("id", var14.toString());
         Dynamic var11 = new Dynamic(DynamicOpsNBT.a, var10);
         Dynamic var12 = DataConverterRegistry.a().update(DataConverterTypes.s, var11, var2, var5);
         var3.a("hologram", (NBTBase)var12.getValue());
         return var3;
      } else {
         return var3;
      }
   }

   @Override
   public Object upgradeEntityNbt(EntityType var1, Object var2, int var3) {
      int var4 = SharedConstants.b().d().c();
      NBTTagCompound var5 = ((NBTTagCompound)var2).i();
      var5.a("id", var1.getKey().toString());
      Dynamic var6 = new Dynamic(DynamicOpsNBT.a, var5);
      Dynamic var7 = DataConverterRegistry.a().update(DataConverterTypes.B, var6, var3, var4);
      return var7.getValue();
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      CompoundValue var2 = new CompoundValue();
      WorldServer var3 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var4 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      var2.put("type", new StringValue(HelperR4_20.getBlockKey(var3.a_(var4).b()).a()));
      TileEntity var5 = var3.c_(var4);
      if (var5 != null) {
         NBTTagCompound var6 = var5.b(IRegistryCustom.b);
         if (var6.f() >= 5) {
            CompoundBase var7 = HelperR4_20.wrapCompound(var6);
            var7.remove("id");
            var7.remove("x");
            var7.remove("y");
            var7.remove("z");
            var2.put("hologram", var7);
         }
      }

      CompoundValue var10 = new CompoundValue();
      IBlockData var11 = var3.a_(var4);

      for (Entry var8 : var11.C().entrySet()) {
         IBlockState var9 = (IBlockState)var8.getKey();
         var10.put(var9.f(), new StringValue(HelperR4_20.getBlockStatePropertyName(var9, (Comparable)var8.getValue())));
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

      Optional var10 = BuiltInRegistries.e.b(MinecraftKey.a(var7.s_()));
      if (!var10.isPresent()) {
         return false;
      }

      IBlockData var11 = ((Block)var10.get()).o();
      if (var6 != null) {
         BlockStateList var12 = ((Block)var10.get()).l();

         for (String var14 : var6.e()) {
            NBTBase var15 = var6.c(var14);
            if (var15.b() == 8) {
               IBlockState var16 = var12.a(var14);
               if (var16 != null) {
                  Optional var17 = var16.b(var15.s_());
                  if (var17.isPresent()) {
                     var11 = HelperR4_20.withBlockStateProperty(var11, var16, var17.get());
                  }
               }
            }
         }
      }

      int var18 = var1.getBlockX();
      int var19 = var1.getBlockZ();
      Chunk var20 = var8.d(var18 >> 4, var19 >> 4);
      IBlockData var21 = var20.a_(var9);
      boolean var22 = var8.a(var9, var11, 1042);
      if (var22) {
         var8.a(var9, var21, var11, 3);
      }

      if (var5 != null) {
         TileEntity var23 = var8.c_(var9);
         if (var23 != null) {
            var5.a("x", var1.getBlockX());
            var5.a("y", var1.getBlockY());
            var5.a("z", var1.getBlockZ());
            var23.d(var5, IRegistryCustom.b);
         }
      }

      return true;
   }

   @Override
   public Entity spawnEntityFromNbt(org.bukkit.World var1, EntityType var2, Object var3) {
      WorldServer var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.world.entity.Entity var5 = HelperR4_20.getEntityTypeByKey(var2.getName()).a(var4);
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
         Set var4 = var2.bS.b();
         Iterator var5 = var4.iterator();
         ArrayList var6 = new ArrayList(2);

         while (var5.hasNext()) {
            PathfinderGoalWrapped var7 = (PathfinderGoalWrapped)var5.next();
            if (var7.k() instanceof PathfinderGoalSit) {
               var5.remove();
               var6.add(new PathfinderGoalWrapped(var7.i(), var3));
            }
         }

         var4.addAll(var6);
      } catch (Exception var8) {
         var8.printStackTrace();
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
         if (var5.signature() != null) {
            return Skin.of(var5.value(), var5.signature());
         }
      }

      return null;
   }

   @Nullable
   @Override
   public Collection<Player> getPlayersTrackingChunk(org.bukkit.World var1, int var2, int var3) {
      PlayerChunkMap var4 = ((CraftWorld)var1).getHandle().l().a;
      if (var4 == null) {
         return null;
      }

      List<EntityPlayer> var5 = var4.a(new ChunkCoordIntPair(var2, var3), false);
      return var5.isEmpty()
         ? null
         : var5.stream().filter(Objects::nonNull).map(var0 -> (Player)var0.getBukkitEntity()).collect(Collectors.toCollection(() -> new ArrayList<Player>(var5.size())));
   }

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var3 = new NBTTagCompound();
      PlayerAbilities var4 = var2.gd();
      var4.a(var3);
      return HelperR4_20.wrapCompound(var3.p("abilities"));
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      EntityPlayer var3 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var4 = new NBTTagCompound();
      var4.a("abilities", this.toNmsNbtTag(var2));
      var3.gd().b(var4);
      var3.y();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().eP().a().getString();
   }

   @Override
   public Material fromLegacyMaterial(Material var1, byte var2) {
      CraftMagicNumbers var3 = (CraftMagicNumbers)CraftMagicNumbers.INSTANCE;
      return var3.fromLegacy(new MaterialData(var3.toLegacy(var1), var2));
   }

   @Override
   public String getBlockKey(BlockData var1) {
      return HelperR4_20.getBlockKey(((CraftBlockData)var1).getState().b()).toString();
   }

   @Override
   public Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2) {
      ArrayList var3 = new ArrayList(var2.size());

      for (Entry var5 : var2.entrySet()) {
         var3.add(new Pair(EnumItemSlot.a(((Slot)var5.getKey()).getInternalIdV17()), CraftItemStack.asNMSCopy((ItemStack)var5.getValue())));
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
            if (var7.g()) {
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
         return var5 == null ? null : HelperR4_20.wrapValue(var5);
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
   public ItemStack itemFromNbt(CompoundBase var1) {
      try {
         NBTTagCompound var2 = (NBTTagCompound)this.toNmsNbtTag(var1);
         NBTTagCompound var3 = this.upgradeLegacyItem(var2.e("tag") ? var2.p("tag") : new NBTTagCompound(), var2.l("id"), var2.f("Count"));
         Optional<net.minecraft.world.item.ItemStack> var4 = net.minecraft.world.item.ItemStack.a(CraftRegistry.getMinecraftRegistry(), (NBTBase)var3);
         return CraftItemStack.asCraftMirror(var4.orElse(net.minecraft.world.item.ItemStack.l));
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      try {
         net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
         NBTTagCompound var4 = (NBTTagCompound)this.toNmsNbtTag(var2);
         if (var4 != null && var3 != null) {
            NBTTagCompound var5 = this.upgradeLegacyItem(var4, BuiltInRegistries.h.b(var3.g()).a(), var3.I());
            this.mergeCompound((NBTTagCompound)var3.a(CraftRegistry.getMinecraftRegistry()), var5);
            Optional<net.minecraft.world.item.ItemStack> var6 = net.minecraft.world.item.ItemStack.a(CraftRegistry.getMinecraftRegistry(), (NBTBase)var5);
            return CraftItemStack.asCraftMirror(var6.orElse(var3));
         } else {
            return var1;
         }
      } catch (Exception var7) {
         throw new IllegalArgumentException(var7);
      }
   }

   private void mergeCompound(NBTTagCompound var1, NBTTagCompound var2) {
      for (String var4 : var1.e()) {
         NBTBase var5 = var1.c(var4);
         if (var5.b() == 10) {
            NBTTagCompound var6 = (NBTTagCompound)var5;
            NBTTagCompound var7 = var2.p(var4);
            if (var7.g()) {
               var2.a(var4, var6);
            } else {
               this.mergeCompound(var6, var7);
            }
         } else {
            var2.a(var4, var5);
         }
      }
   }

   private NBTTagCompound upgradeLegacyItem(NBTTagCompound var1, String var2, int var3) { try {
      Dynamic var4 = new Dynamic(DynamicOpsNBT.a, var1.i());
      Object var5 = this.itemFixDataConstructor.newInstance(var2, var3, var4.emptyMap().set("tag", var4));
      this.itemFixApplyMethod.invoke(null, var5, var4.emptyMap());
      Dynamic var6 = (Dynamic)this.itemFixResultMethod.invoke(var5);
      return (NBTTagCompound)var6.getValue();
    } catch (Throwable _st) { throw R4_20._sneakyThrow(_st); } }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         NBTTagCompound var2 = MojangsonParser.a(var1);
         return (CompoundBase)(var2 != null ? HelperR4_20.wrapCompound(var2) : new CompoundValue());
      } catch (CommandSyntaxException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTBase var2 = this.toNmsNbtTag(var1);
      return var2 != null ? var2.toString() : null;
   }

   @Override
   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      EntityFireball var5 = (EntityFireball)((CraftEntity)var1).getHandle();
      double var6 = var2.getX();
      double var8 = var2.getY();
      double var10 = var2.getZ();
      double var12 = Math.sqrt(var6 * var6 + var8 * var8 + var10 * var10);
      if (var12 == 0.0) {
         throw new IllegalArgumentException("direction is zero");
      }

      var5.d = var6 / var12 * 0.1;
      var5.e = var8 / var12 * 0.1;
      var5.f = var10 / var12 * 0.1;
      var5.o(var5.d * var3, var5.e * var3, var5.f * var3);
      var5.U = true;
   }

   @Override
   public float getAttackDamage(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = var2.D(0.5F);
      float var4 = (float)var2.g(GenericAttributes.c);
      float var5 = EnchantmentManager.a(var2.eX(), EntityTypes.by);
      var4 *= 0.2F + var3 * var3 * 0.8F;
      var5 *= var3;
      if (var4 <= 0.0F && var5 <= 0.0F) {
         return 0.0F;
      }

      boolean var6 = var3 > 0.9F;
      boolean var7 = var6 && var2.ab > 0.0F && !var2.aE() && !var2.q_() && !var2.be() && !var2.b(MobEffects.o) && !var2.bR();
      var7 = var7 && !var2.cb();
      if (var7) {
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
      ItemAttributeModifiers var3 = (ItemAttributeModifiers)var2.a(DataComponents.n, ItemAttributeModifiers.a);
      ArrayList<AttributeModifier> var4 = new ArrayList<>();

      for (net.minecraft.world.item.component.ItemAttributeModifiers.b var6 : var3.b()) {
         var4.add(var6.b());
      }

      double var13 = 1.0;
      if (!var4.isEmpty()) {
         double var7 = 1.0;

         for (AttributeModifier var10 : var4) {
            if (var10.e() == Operation.a) {
               var7 += var10.d();
            }
         }

         double var14 = var7;

         for (AttributeModifier var12 : var4) {
            if (var12.e() == Operation.b) {
               var14 += var7 * var12.d();
            }
         }

         for (AttributeModifier var16 : var4) {
            if (var16.e() == Operation.c) {
               var14 *= 1.0 + var7 * var16.d();
            }
         }

         var13 = ((AttributeBase)GenericAttributes.c.a()).a(var14);
      }

      return var13 + EnchantmentManager.a(var2, EntityTypes.by);
   }

   @Override
   public void registerCommand(String var1, Command var2) {
      SimpleCommandMap var3 = ((CraftServer)Bukkit.getServer()).getCommandMap();
      Map var4 = (Map)ReflectionUtil.getDeclaredFieldValue(SimpleCommandMap.class, "knownCommands", var3);
      var4.put(var1, var2);
   }

   @Override
   public void setCreditsScreen(Player var1, boolean var2) {
      this.sendPacket(var1, new PacketPlayOutGameStateChange(PacketPlayOutGameStateChange.m, var2 ? 1.0F : 0.0F));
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

   @Override
   public void hideObjectiveNumbers(Objective var1) {
      ScoreboardObjective var2 = (ScoreboardObjective)ReflectionUtil.getDeclaredFieldValue(var1.getClass(), "objective", var1);
      var2.b(BlankFormat.a);
   }

   @Override
   public void playSoundWithSeed(Location var1, String var2, float var3, float var4, long var5) {
      WorldServer var7 = ((CraftWorld)var1.getWorld()).getHandle();
      Packet var8 = HelperR4_20.createSoundPacket(var1, var2, var3, var4, var5);
      var7.o().ah().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.af(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR4_20.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public void playSoundWithSeed(Location var1, Sound var2, float var3, float var4, long var5) {
      WorldServer var7 = ((CraftWorld)var1.getWorld()).getHandle();
      Packet var8 = HelperR4_20.createSoundPacket(var1, var2, var3, var4, var5);
      var7.o().ah().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.af(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR4_20.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public CompoundBase getItemComponentsNbt(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      if (var2 != null && !var2.e()) {
         NBTBase var3 = var2.b(CraftRegistry.getMinecraftRegistry(), new NBTTagCompound());
         return HelperR4_20.wrapCompound((NBTTagCompound)var3);
      } else {
         return null;
      }
   }

   @Override
   public ItemStack itemFromComponentsNbt(CompoundBase var1) {
      net.minecraft.world.item.ItemStack var2 = net.minecraft.world.item.ItemStack.a(CraftRegistry.getMinecraftRegistry(), (NBTTagCompound)this.toNmsNbtTag(var1));
      return CraftItemStack.asCraftMirror(var2);
   }

   @Override
   public ItemStack applyItemComponents(ItemStack var1, String var2) {
      net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      if (var3.e()) {
         return var1;
      }

      ArgumentParserItemStack var4 = new ArgumentParserItemStack(CraftRegistry.getMinecraftRegistry());

      try {
         net.minecraft.commands.arguments.item.ArgumentParserItemStack.a var5 = var4.a(new StringReader("minecraft:stone" + var2));
         var3.b(var5.b());
         return CraftItemStack.asCraftMirror(var3);
      } catch (Exception var6) {
         throw new IllegalArgumentException(var6);
      }
   }

   @Override
   public String getItemComponentsString(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      if (!var2.e() && !var2.a().e()) {
         ArgumentPredicateItemStack var3 = new ArgumentPredicateItemStack(Holder.a(var2.g()), var2.a());
         String var4 = var3.a(CraftRegistry.getMinecraftRegistry());
         int var5 = var4.indexOf(91, var4.indexOf(91) + 1);
         return var5 == -1 ? null : var4.substring(var5);
      } else {
         return null;
      }
   }

   @Override
   public Set<Object> getAttributeModifierKeys(AttributeInstance var1) {
      Object var2 = ReflectionUtil.getDeclaredFieldValue(CraftAttributeInstance.class, "handle", var1);
      Map var3 = (Map)ReflectionUtil.getFieldValue(this.permanentAttributeModifiersField, var2);
      return var3.keySet();
   }

   @Override
   public void resetSpectatorTarget(Player var1) {
      throw new UnsupportedOperationException();
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
