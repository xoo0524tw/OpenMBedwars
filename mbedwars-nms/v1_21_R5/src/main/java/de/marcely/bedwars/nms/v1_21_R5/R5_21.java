package de.marcely.bedwars.nms.v1_21_R5;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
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
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.EnumChatFormat;
import net.minecraft.commands.arguments.item.ArgumentParserItemStack;
import net.minecraft.commands.arguments.item.ArgumentPredicateItemStack;
import net.minecraft.core.BlockPosition;
import net.minecraft.core.Holder;
import net.minecraft.core.IRegistryCustom;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.MojangsonParser;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.PacketPlayOutEntityEquipment;
import net.minecraft.network.protocol.game.PacketPlayOutGameStateChange;
import net.minecraft.network.protocol.game.PacketPlayOutScoreboardTeam;
import net.minecraft.network.protocol.game.PacketPlayOutUpdateTime;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.b;
import net.minecraft.resources.MinecraftKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.PropertyManager;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.level.WorldServer;
import net.minecraft.server.network.PlayerConnection;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityInsentient;
import net.minecraft.world.entity.EntityLiving;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTameableAnimal;
import net.minecraft.world.entity.EnumItemSlot;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeModifiable;
import net.minecraft.world.entity.ai.attributes.GenericAttributes;
import net.minecraft.world.entity.ai.goal.PathfinderGoalSit;
import net.minecraft.world.entity.ai.goal.PathfinderGoalWrapped;
import net.minecraft.world.entity.ai.navigation.Navigation;
import net.minecraft.world.entity.player.PlayerAbilities;
import net.minecraft.world.entity.projectile.EntityFireball;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.c;
import net.minecraft.world.item.enchantment.EnchantmentManager;
import net.minecraft.world.level.EnumGamemode;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.block.state.BlockStateList;
import net.minecraft.world.level.block.state.IBlockData;
import net.minecraft.world.level.block.state.properties.IBlockState;
import net.minecraft.world.level.chunk.Chunk;
import net.minecraft.world.level.chunk.ChunkSection;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3D;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.ScoreboardObjective;
import net.minecraft.world.scores.ScoreboardTeam;
import net.minecraft.world.scores.ScoreboardTeamBase.EnumNameTagVisibility;
import net.minecraft.world.scores.ScoreboardTeamBase.EnumTeamPush;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_21_R5.CraftRegistry;
import org.bukkit.craftbukkit.v1_21_R5.CraftServer;
import org.bukkit.craftbukkit.v1_21_R5.CraftWorld;
import org.bukkit.craftbukkit.v1_21_R5.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.v1_21_R5.block.CraftBlockStates;
import org.bukkit.craftbukkit.v1_21_R5.block.data.CraftBlockData;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_21_R5.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_21_R5.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_21_R5.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.v1_21_R5.util.CraftChatMessage;
import org.bukkit.craftbukkit.v1_21_R5.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.v1_21_R5.util.CraftNamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRespawnEvent.RespawnReason;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.scoreboard.Objective;
import org.bukkit.util.Vector;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nms.handler.VersionHandler21;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R5_21 extends VersionHandler21 {
   private final DataUpgraderR5_21 dataUpgrader = new DataUpgraderR5_21();
   private final Constructor<?> scoreboardTeamPacketConstructor;
   private final Method getServerPropertyMethod = ReflectionUtil.getDeclaredMethod(PropertyManager.class, "a", new Class[]{String.class, String.class});
   private final Field playerInfoEntriesField = ReflectionUtil.getDeclaredField(ClientboundPlayerInfoUpdatePacket.class, "c");
   private final Field attributeInstanceHandleField;
   private final Field permanentAttributeModifiersField;

   public R5_21(int var1) {
      super(var1); try {
      this.scoreboardTeamPacketConstructor = ReflectionUtil.getDeclaredConstructor(PacketPlayOutScoreboardTeam.class, new Class[]{RegistryFriendlyByteBuf.class});
      this.attributeInstanceHandleField = ReflectionUtil.getDeclaredField(CraftAttributeInstance.class, "handle");
      this.permanentAttributeModifiersField = ReflectionUtil.getDeclaredField(AttributeModifiable.class, "d");

      for (Field var5 : this.getClass().getDeclaredFields()) {
         if (Modifier.isPrivate(var5.getModifiers()) && !Modifier.isStatic(var5.getModifiers()) && var5.get(this) == null) {
            throw new SecurityException("Failed to initialize field " + var5.getName() + " (" + var5.getType().getName() + ")");
         }
      }
    } catch (Throwable _st) { throw R5_21._sneakyThrow(_st); } }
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
      Navigation var4 = (Navigation)var3.S();
      if (var2 == null) {
         var4.n();
      } else {
         var3.S().a(var2.getX(), var2.getY(), var2.getZ(), 1.0);
      }
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      PacketPlayOutUpdateTime var4 = new PacketPlayOutUpdateTime(var1.getPlayerTime(), var2, false);
      PlayerConnection var5 = HelperR5_21.getConnection(((CraftPlayer)var1).getHandle());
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
      var3.h().addAll(var2.getEntries());
      PacketPlayOutScoreboardTeam var4 = PacketPlayOutScoreboardTeam.a(var3, true);

      for (Player var6 : var1) {
         HelperR5_21.getConnection(((CraftPlayer)var6).getHandle()).b(var4);
      }
   }

   @Override
   public void removeScoreboardTeam(Collection<Player> var1, String var2) {
      ByteBuf var3 = Unpooled.directBuffer();

      try {
         RegistryFriendlyByteBuf var4 = new RegistryFriendlyByteBuf(var3, IRegistryCustom.b);
         var4.a(var2);
         var4.l(1);

         try {
            PacketPlayOutScoreboardTeam var5 = (PacketPlayOutScoreboardTeam)this.scoreboardTeamPacketConstructor.newInstance(var4);

            for (Player var7 : var1) {
               HelperR5_21.getConnection(((CraftPlayer)var7).getHandle()).b(var5);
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
      HelperR5_21.sendGameStatePacket(var1, PacketPlayOutGameStateChange.e, var2);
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
               var7.add(new b(var9.a(), var9.b(), var9.c(), var9.d(), EnumGamemode.a(var3), var9.f(), var9.g(), var9.h(), var9.i()));
               this.playerInfoEntriesField.set(var5, var7);
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
      }

      for (Player var12 : var2) {
         HelperR5_21.getConnection(((CraftPlayer)var12).getHandle()).b(var5);
      }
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
      if (!(var1 instanceof CraftPlayer)) {
         net.minecraft.world.entity.Entity var3 = ((CraftEntity)var1).getHandle();
         if (!var2.getWorld().equals(var1.getWorld())) {
            var3.b(var2.getX(), var2.getY(), var2.getZ());
            return;
         }

         var3.a(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var3.r(var2.getYaw());
      } else {
         EntityPlayer var5 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            HelperR5_21.getConnection(var5).teleport(var2);
         } else {
            CraftServer var4 = (CraftServer)Bukkit.getServer();
            var4.getHandle().respawn(var5, true, RemovalReason.e, RespawnReason.PLUGIN, var2);
         }
      }
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      HelperR5_21.getConnection(((CraftPlayer)var1).getHandle()).b((Packet)var2);
   }

   @Override
   public CompoundBase getEntityNbt(Entity var1) {
      net.minecraft.world.entity.Entity var2 = ((CraftEntity)var1).getHandle();
      TagValueOutput var3 = TagValueOutput.a(new net.minecraft.util.ProblemReporter.a(), var2.eb());
      ((CraftEntity)var1).getHandle().d(var3);
      return HelperR5_21.wrapCompound(var3.b());
   }

   public NBTBase toNmsNbtTag(ValueBase var1) {
      return HelperR5_21.toNmsNbtTag(var1);
   }

   @Override
   public Object upgradeEntityNbt(Object var1, int var2) {
      return this.dataUpgrader.upgradeBlockHologram((NBTTagCompound)var1, var2);
   }

   @Override
   public Object upgradeEntityNbt(EntityType var1, Object var2, int var3) {
      return this.dataUpgrader.upgradeEntity(var1, (NBTTagCompound)var2, var3);
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      CompoundValue var2 = new CompoundValue();
      WorldServer var3 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var4 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      var2.put("type", new StringValue(HelperR5_21.getBlockKey(var3.a_(var4).b()).a()));
      TileEntity var5 = var3.c_(var4);
      if (var5 != null) {
         NBTTagCompound var6 = var5.b(IRegistryCustom.b);
         if (var6.i() >= 5) {
            CompoundBase var7 = HelperR5_21.wrapCompound(var6);
            var7.remove("id");
            var7.remove("x");
            var7.remove("y");
            var7.remove("z");
            var2.put("hologram", var7);
         }
      }

      CompoundValue var10 = new CompoundValue();
      IBlockData var11 = var3.a_(var4);

      for (Entry var8 : var11.G().entrySet()) {
         IBlockState var9 = (IBlockState)var8.getKey();
         var10.put(var9.f(), new StringValue(HelperR5_21.getBlockStatePropertyName(var9, (Comparable)var8.getValue())));
      }

      if (!var10.isEmpty()) {
         var2.put("state", var10);
      }

      return !var2.isEmpty() ? var2 : null;
   }

   @Override
   public boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3) {
      NBTTagCompound var4 = (NBTTagCompound)var2;
      NBTTagCompound var5 = (NBTTagCompound)var4.a("hologram");
      NBTTagCompound var6 = (NBTTagCompound)var4.a("state");
      NBTTagString var7 = (NBTTagString)var4.a("type");
      WorldServer var8 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPosition var9 = new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      if (var7 == null) {
         return false;
      }

      Optional var10 = BuiltInRegistries.e.b(MinecraftKey.a(var7.k()));
      if (!var10.isPresent()) {
         return false;
      }

      IBlockData var11 = ((Block)var10.get()).m();
      if (var6 != null) {
         BlockStateList var12 = ((Block)var10.get()).l();

         for (String var14 : var6.e()) {
            NBTBase var15 = var6.a(var14);
            if (var15.b() == 8) {
               IBlockState var16 = var12.a(var14);
               if (var16 != null) {
                  Optional var17 = var16.b((String)var15.p_().get());
                  if (var17.isPresent()) {
                     var11 = HelperR5_21.withBlockStateProperty(var11, var16, var17.get());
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
            var23.c(TagValueInput.a(new net.minecraft.util.ProblemReporter.a(), IRegistryCustom.b, var5));
         }
      }

      return true;
   }

   @Override
   public Entity spawnEntityFromNbt(World var1, EntityType var2, Object var3) {
      WorldServer var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.world.entity.Entity var5 = HelperR5_21.getEntityTypeByKey(var2.getName()).a(var4, EntitySpawnReason.f);
      var5.e(TagValueInput.a(new net.minecraft.util.ProblemReporter.a(), var5.eb(), (NBTTagCompound)var3));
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
         Set var4 = var2.ch.b();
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

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      PlayerAbilities var3 = var2.gt();
      TagValueOutput var4 = TagValueOutput.a(new net.minecraft.util.ProblemReporter.a(), var2.eb());
      var4.a(":)", net.minecraft.world.entity.player.PlayerAbilities.a.a, var3.c());
      return HelperR5_21.wrapCompound(var4.b().n(":)"));
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      EntityPlayer var3 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var4 = new NBTTagCompound();
      var4.a(":P", HelperR5_21.toNmsCompound(var2));
      ValueInput var5 = TagValueInput.a(new net.minecraft.util.ProblemReporter.a(), var3.eb(), var4);
      var5.a(":P", net.minecraft.world.entity.player.PlayerAbilities.a.a).ifPresent(var1x -> var3.gt().a(var1x));
      var3.x();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().eY().a().getString();
   }

   @Override
   public Material fromLegacyMaterial(Material var1, byte var2) {
      Material var3 = CraftMagicNumbers.INSTANCE.toLegacy(var1);
      return CraftMagicNumbers.INSTANCE.fromLegacy(new MaterialData(var3, var2));
   }

   @Override
   public String getBlockKey(BlockData var1) {
      return HelperR5_21.getBlockKey(((CraftBlockData)var1).getState().b()).toString();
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
            if (var7.j()) {
               var4.remove(getNbtNamespace());
            }

            return;
         }

         NBTTagCompound var5 = (NBTTagCompound)var4.computeIfAbsent(getNbtNamespace(), var0 -> new NBTTagCompound());
         var5.a(var2, HelperR5_21.toNmsNbtTag(var3));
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

         NBTBase var5 = var4.a(var2);
         return var5 == null ? null : HelperR5_21.wrapValue(var5);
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
   public boolean isChunkSectionEmpty(World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();
      ChunkSection var6 = var5.d(var2, var3).b(var5.f(var4 << 4));
      return var6 == null || var6.c();
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      try {
         NBTTagCompound var2 = HelperR5_21.toNmsCompound(var1);
         NBTTagCompound var3 = this.dataUpgrader.upgradeItemStack(var2);
         Optional<net.minecraft.world.item.ItemStack> var4 = HelperR5_21.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var3);
         return CraftItemStack.asCraftMirror(var4.orElse(net.minecraft.world.item.ItemStack.l));
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      try {
         net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
         NBTTagCompound var4 = HelperR5_21.toNmsCompound(var2);
         if (var4 != null && var3 != null) {
            NBTTagCompound var5 = this.dataUpgrader.upgradeLegacyItem(var4, BuiltInRegistries.g.b(var3.h()).a(), var3.M());
            HelperR5_21.mergeCompound((NBTTagCompound)HelperR5_21.encodeItemStack(CraftRegistry.getMinecraftRegistry(), var3), var5);
            Optional<net.minecraft.world.item.ItemStack> var6 = HelperR5_21.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var5);
            return CraftItemStack.asCraftMirror(var6.orElse(var3));
         } else {
            return var1;
         }
      } catch (Exception var7) {
         throw new IllegalArgumentException(var7);
      }
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         NBTTagCompound var2 = MojangsonParser.a(var1);
         return (CompoundBase)(var2 != null ? HelperR5_21.wrapCompound(var2) : new CompoundValue());
      } catch (CommandSyntaxException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTTagCompound var2 = HelperR5_21.toNmsCompound(var1);
      return var2 != null ? var2.toString() : null;
   }

   @Override
   public float getAttackDamage(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = var2.G(0.5F);
      float var4 = (float)var2.i(GenericAttributes.c);
      float var5 = EnchantmentManager.a(var2.y(), var2.ed(), var2, var2.ea().p(), var4) - var4;
      var4 *= 0.2F + var3 * var3 * 0.8F;
      var5 *= var3;
      if (var4 <= 0.0F && var5 <= 0.0F) {
         return 0.0F;
      }

      var4 += var2.ed().h().a(var2, var4, var2.ea().p());
      boolean var6 = var3 > 0.9F;
      boolean var7 = var6 && var2.al > 0.0F && !var2.aK() && !var2.eV() && !var2.bm() && !var2.d(MobEffects.o) && !var2.cc();
      var7 = var7 && !var2.cm();
      if (var7) {
         var4 *= 1.5F;
      }

      return var4 + var5;
   }

   @Nullable
   @Override
   public Entity getEntityById(World var1, int var2) {
      net.minecraft.world.entity.Entity var3 = ((CraftWorld)var1).getHandle().a(var2);
      return var3 != null ? var3.getBukkitEntity() : null;
   }

   @Override
   public double getItemDamage(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      DedicatedServer var3 = ((CraftServer)Bukkit.getServer()).getServer();
      ItemAttributeModifiers var4 = (ItemAttributeModifiers)var2.a(DataComponents.o, ItemAttributeModifiers.a);
      WorldServer var5 = (WorldServer)var3.L().iterator().next();
      EntityPlayer var6 = new EntityPlayer(var3, var5, new GameProfile(UUID.randomUUID(), "MetallicGoat"), ClientInformation.a());
      double var7 = 1.0;
      double var9 = 1.0;

      for (c var12 : var4.b()) {
         if (var12.a().a() == GenericAttributes.c.a()) {
            double var13 = var12.b().b();
            switch (var12.b().c()) {
               case a:
                  var9 += var13;
                  break;
               case b:
                  var9 += var13 * 1.0;
                  break;
               case c:
                  var9 += var13 * var9;
            }
         }
      }

      return EnchantmentManager.a((WorldServer)MinecraftServer.getServer().L().iterator().next(), var2, var6, var6.ea().a(var6), (float)var9);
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
      Packet var8 = HelperR5_21.createSoundPacket(var1, var2, var3, var4, var5);
      var7.q().ag().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.aj(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR5_21.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public void playSoundWithSeed(Location var1, Sound var2, float var3, float var4, long var5) {
      WorldServer var7 = ((CraftWorld)var1.getWorld()).getHandle();
      Packet var8 = HelperR5_21.createSoundPacket(var1, var2, var3, var4, var5);
      var7.q().ag().a(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.aj(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR5_21.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public CompoundBase getItemComponentsNbt(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      if (var2 != null && !var2.f()) {
         NBTBase var3 = HelperR5_21.encodeItemStack(CraftRegistry.getMinecraftRegistry(), var2, new NBTTagCompound());
         return HelperR5_21.wrapCompound((NBTTagCompound)var3);
      } else {
         return null;
      }
   }

   @Override
   public ItemStack itemFromComponentsNbt(CompoundBase var1) {
      Optional<net.minecraft.world.item.ItemStack> var2 = HelperR5_21.decodeItemStack(CraftRegistry.getMinecraftRegistry(), HelperR5_21.toNmsCompound(var1));
      return CraftItemStack.asCraftMirror(var2.orElse(net.minecraft.world.item.ItemStack.l));
   }

   @Override
   public ItemStack applyItemComponents(ItemStack var1, String var2) {
      net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      if (var3.f()) {
         return var1;
      }

      try {
         ArgumentParserItemStack var8 = new ArgumentParserItemStack(CraftRegistry.getMinecraftRegistry());
         net.minecraft.commands.arguments.item.ArgumentParserItemStack.a var9 = var8.a(new StringReader("minecraft:stone" + var2));
         var3.b(var9.b());
         return CraftItemStack.asCraftMirror(var3);
      } catch (Exception var7) {
         try {
            NBTTagCompound var4 = this.dataUpgrader.parseComponents(var2);
            NBTTagCompound var5 = this.dataUpgrader.upgradeLegacyItem(var4, BuiltInRegistries.g.b(var3.h()).toString(), var3.M());
            return (ItemStack)HelperR5_21.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var5).map(var0 -> CraftItemStack.asCraftMirror(var0)).get();
         } catch (Exception var6) {
            throw new IllegalStateException(var6);
         }
      }
   }

   @Override
   public String getItemComponentsString(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      if (!var2.f() && !var2.a().e()) {
         ArgumentPredicateItemStack var3 = new ArgumentPredicateItemStack(Holder.a(var2.h()), var2.d());
         String var4 = var3.a(CraftRegistry.getMinecraftRegistry());
         int var5 = var4.indexOf(91, var4.indexOf(91) + 1);
         return var5 == -1 ? null : var4.substring(var5);
      } else {
         return null;
      }
   }

   @Override
   public void addTransientModifier(AttributeInstance var1, AttributeModifier var2) {
      AttributeModifiable var3 = (AttributeModifiable)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      var3.b(CraftAttributeInstance.convert(var2));
   }

   @Override
   public boolean hasAttributeModifier(AttributeInstance var1, NamespacedKey var2) {
      AttributeModifiable var3 = (AttributeModifiable)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      return var3.b(CraftNamespacedKey.toMinecraft(var2));
   }

   @Override
   public void removeAttributeModifier(AttributeInstance var1, NamespacedKey var2) {
      AttributeModifiable var3 = (AttributeModifiable)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      var3.c(CraftNamespacedKey.toMinecraft(var2));
   }

   @Override
   public Set<Object> getAttributeModifierKeys(AttributeInstance var1) {
      Object var2 = ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      Map<net.minecraft.resources.MinecraftKey, ?> var3 = (Map<net.minecraft.resources.MinecraftKey, ?>)ReflectionUtil.getFieldValue(this.permanentAttributeModifiersField, var2);
      return (Set<Object>)(Set<?>)var3.keySet().stream().map(CraftNamespacedKey::fromMinecraft).collect(FastUtil.toSetCollector());
   }

   @Override
   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      EntityFireball var5 = (EntityFireball)((CraftEntity)var1).getHandle();
      var5.a(new Vec3D(var2.getX(), var2.getY(), var2.getZ()), var3 * 0.1);
   }

   @Override
   public void setFireballAcceleration(Entity var1, double var2) {
      ((EntityFireball)((CraftEntity)var1).getHandle()).c = var2;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
