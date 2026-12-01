package de.marcely.bedwars.nms.v1_26_R1;

import com.mojang.authlib.GameProfile;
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
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.Settings;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter.Collector;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Abilities.Packed;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import net.minecraft.world.scores.Team.CollisionRule;
import net.minecraft.world.scores.Team.Visibility;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.attribute.CraftAttributeInstance;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.help.SimpleHelpMap;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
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
import de.marcely.bedwars.nms.handler.VersionHandler26;
import de.marcely.bedwars.nms.v1_26_R1_3.HelperR1_26_3;
import de.marcely.bedwars.util.FastUtil;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R1_26 extends VersionHandler26 {
   private final DataUpgraderR1_26 dataUpgrader = new DataUpgraderR1_26();
   private final Constructor<?> scoreboardTeamPacketConstructor;
   private final Method getServerPropertyMethod = ReflectionUtil.getDeclaredMethod(Settings.class, "get", new Class[]{String.class, String.class});
   private final Field playerInfoEntriesField = ReflectionUtil.getDeclaredField(ClientboundPlayerInfoUpdatePacket.class, "entries");
   private final Field attributeInstanceHandleField;
   private final Field permanentAttributeModifiersField;

   public R1_26(int var1) {
      super(var1); try {
      this.scoreboardTeamPacketConstructor = ReflectionUtil.getDeclaredConstructor(ClientboundSetPlayerTeamPacket.class, new Class[]{RegistryFriendlyByteBuf.class});
      this.attributeInstanceHandleField = ReflectionUtil.getDeclaredField(CraftAttributeInstance.class, "handle");
      this.permanentAttributeModifiersField = ReflectionUtil.getDeclaredField(AttributeInstance.class, "permanentModifiers");

      for (Field var5 : this.getClass().getDeclaredFields()) {
         if (Modifier.isPrivate(var5.getModifiers()) && !Modifier.isStatic(var5.getModifiers()) && var5.get(this) == null) {
            throw new SecurityException("Failed to initialize field " + var5.getName() + " (" + var5.getType().getName() + ")");
         }
      }
    } catch (Throwable _st) { throw R1_26._sneakyThrow(_st); } }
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
      Mob var3 = (Mob)((CraftEntity)var1).getHandle();
      GroundPathNavigation var4 = (GroundPathNavigation)var3.getNavigation();
      if (var2 == null) {
         var4.stop();
      } else {
         var3.getNavigation().moveTo(var2.getX(), var2.getY(), var2.getZ(), 1.0);
      }
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      ServerLevel var4 = ((CraftWorld)var1.getWorld()).getHandle();
      ServerPlayer var5 = ((CraftPlayer)var1).getHandle();
      ClientboundSetTimePacket var6 = var4.clockManager().createFullSyncPacket(var5);
      ClientboundSetTimePacket var7 = new ClientboundSetTimePacket(var2, var6.clockUpdates());
      HelperR1_26.getConnection(var5).send(var7);
   }

   @Override
   public void sendScoreboardTeam(Collection<Player> var1, TeamInfo var2) {
      this.removeScoreboardTeam(var1, var2.getName());
      PlayerTeam var3 = new PlayerTeam(new Scoreboard(), var2.getName());
      if (!var2.getPrefix().isEmpty()) {
         var3.setPlayerPrefix(CraftChatMessage.fromStringOrNull(var2.getPrefix()));
      }

      if (!var2.getSuffix().isEmpty()) {
         var3.setPlayerSuffix(CraftChatMessage.fromStringOrNull(var2.getSuffix()));
      }

      if (var2.getColor() != null) {
         try {
            var3.setColor(Optional.of(TeamColor.valueOf(var2.getColor().name())));
         } catch (Throwable var7) {
            ChatFormatting var5 = ChatFormatting.getByCode(var2.getColor().getChar());
            ReflectionUtil.invokeMethod(var3, "setColor", ChatFormatting.class, var5);
         }
      }

      var3.setNameTagVisibility(Visibility.values()[var2.getNameTagVisibility().ordinal()]);
      var3.setCollisionRule(CollisionRule.values()[var2.getCollisionRule().ordinal()]);
      var3.getPlayers().addAll(var2.getEntries());
      ClientboundSetPlayerTeamPacket var4 = ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(var3, true);

      for (Player var6 : var1) {
         HelperR1_26.getConnection(((CraftPlayer)var6).getHandle()).send(var4);
      }
   }

   @Override
   public void removeScoreboardTeam(Collection<Player> var1, String var2) {
      ByteBuf var3 = Unpooled.directBuffer();

      try {
         RegistryFriendlyByteBuf var4 = new RegistryFriendlyByteBuf(var3, RegistryAccess.EMPTY);
         var4.writeUtf(var2);
         var4.writeByte(1);

         try {
            ClientboundSetPlayerTeamPacket var5 = (ClientboundSetPlayerTeamPacket)this.scoreboardTeamPacketConstructor.newInstance(var4);

            for (Player var7 : var1) {
               HelperR1_26.getConnection(((CraftPlayer)var7).getHandle()).send(var5);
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
      HelperR1_26.sendGameStatePacket(var1, ClientboundGameEventPacket.CHANGE_GAME_MODE, var2);
   }

   @Override
   public void sendPlayerInfoGameMode(Player var1, List<Player> var2, int var3) {
      ServerPlayer var4 = ((CraftPlayer)var1).getHandle();
      ClientboundPlayerInfoUpdatePacket var5 = new ClientboundPlayerInfoUpdatePacket(Action.UPDATE_GAME_MODE, var4);

      try {
         List<Entry> var6 = (List<Entry>)this.playerInfoEntriesField.get(var5);
         if (!var6.isEmpty()) {
            ArrayList var7 = new ArrayList(var6.size());

            for (Entry var9 : var6) {
               var7.add(
                  new Entry(
                     var9.profileId(),
                     var9.profile(),
                     var9.listed(),
                     var9.latency(),
                     GameType.byId(var3),
                     var9.displayName(),
                     var9.showHat(),
                     var9.listOrder(),
                     var9.chatSession()
                  )
               );
               this.playerInfoEntriesField.set(var5, var7);
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
      }

      for (Player var12 : var2) {
         HelperR1_26.getConnection(((CraftPlayer)var12).getHandle()).send(var5);
      }
   }

   @Override
   public String getServerProperty(String var1) {
      try {
         return (String)this.getServerPropertyMethod.invoke(((DedicatedServer)MinecraftServer.getServer()).getProperties(), var1, null);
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
            var3.teleportTo(var2.getX(), var2.getY(), var2.getZ());
            return;
         }

         var3.absSnapTo(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var3.setYHeadRot(var2.getYaw());
      } else {
         ServerPlayer var5 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            HelperR1_26.getConnection(var5).teleport(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         } else {
            CraftServer var4 = (CraftServer)Bukkit.getServer();
            var4.getHandle().respawn(var5, true, RemovalReason.CHANGED_DIMENSION, RespawnReason.PLUGIN);
         }
      }
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      HelperR1_26.getConnection(((CraftPlayer)var1).getHandle()).send((Packet)var2);
   }

   @Override
   public CompoundBase getEntityNbt(Entity var1) {
      net.minecraft.world.entity.Entity var2 = ((CraftEntity)var1).getHandle();
      TagValueOutput var3 = TagValueOutput.createWithContext(new Collector(), var2.registryAccess());
      ((CraftEntity)var1).getHandle().saveWithoutId(var3);
      return HelperR1_26.wrapCompound(var3.buildResult());
   }

   public Tag toNmsNbtTag(ValueBase var1) {
      return HelperR1_26.toNmsNbtTag(var1);
   }

   @Override
   public Object upgradeEntityNbt(Object var1, int var2) {
      return this.dataUpgrader.upgradeBlockHologram((CompoundTag)var1, var2);
   }

   @Override
   public Object upgradeEntityNbt(EntityType var1, Object var2, int var3) {
      return this.dataUpgrader.upgradeEntity(var1, (CompoundTag)var2, var3);
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      CompoundValue var2 = new CompoundValue();
      ServerLevel var3 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPos var4 = new BlockPos(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      var2.put("type", new StringValue(HelperR1_26.getBlockKey(var3.getBlockState(var4).getBlock()).getPath()));
      BlockEntity var5 = var3.getBlockEntity(var4);
      if (var5 != null) {
         CompoundTag var6 = var5.saveWithFullMetadata(RegistryAccess.EMPTY);
         if (var6.size() >= 5) {
            CompoundBase var7 = HelperR1_26.wrapCompound(var6);
            var7.remove("id");
            var7.remove("x");
            var7.remove("y");
            var7.remove("z");
            var2.put("hologram", var7);
         }
      }

      CompoundValue var8 = new CompoundValue();
      net.minecraft.world.level.block.state.BlockState var9 = var3.getBlockState(var4);
      var9.getValues().forEach(var1x -> {
         String var2x = HelperR1_26.getBlockStatePropertyName(var1x.property(), var1x.value());
         var8.put(var1x.property().getName(), new StringValue(var2x));
      });
      if (!var8.isEmpty()) {
         var2.put("state", var8);
      }

      return !var2.isEmpty() ? var2 : null;
   }

   @Override
   public boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3) {
      CompoundTag var4 = (CompoundTag)var2;
      CompoundTag var5 = (CompoundTag)var4.get("hologram");
      CompoundTag var6 = (CompoundTag)var4.get("state");
      StringTag var7 = (StringTag)var4.get("type");
      ServerLevel var8 = ((CraftWorld)var1.getWorld()).getHandle();
      BlockPos var9 = new BlockPos(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ());
      if (var7 == null) {
         return false;
      }

      Optional var10 = BuiltInRegistries.BLOCK.getOptional(Identifier.parse(var7.value()));
      if (!var10.isPresent()) {
         return false;
      }

      net.minecraft.world.level.block.state.BlockState var11 = ((Block)var10.get()).defaultBlockState();
      if (var6 != null) {
         StateDefinition var12 = ((Block)var10.get()).getStateDefinition();

         for (String var14 : var6.keySet()) {
            Tag var15 = var6.get(var14);
            if (var15.getId() == 8) {
               Property var16 = var12.getProperty(var14);
               if (var16 != null) {
                  Optional var17 = var16.getValue((String)var15.asString().get());
                  if (var17.isPresent()) {
                     var11 = HelperR1_26.withBlockStateProperty(var11, var16, var17.get());
                  }
               }
            }
         }
      }

      int var18 = var1.getBlockX();
      int var19 = var1.getBlockZ();
      LevelChunk var20 = var8.getChunk(var18 >> 4, var19 >> 4);
      net.minecraft.world.level.block.state.BlockState var21 = var20.getBlockState(var9);
      boolean var22 = var8.setBlock(var9, var11, 1042);
      if (var22) {
         var8.sendBlockUpdated(var9, var21, var11, 3);
      }

      if (var5 != null) {
         BlockEntity var23 = var8.getBlockEntity(var9);
         if (var23 != null) {
            var5.putInt("x", var1.getBlockX());
            var5.putInt("y", var1.getBlockY());
            var5.putInt("z", var1.getBlockZ());
            var23.loadCustomOnly(TagValueInput.create(new Collector(), RegistryAccess.EMPTY, var5));
         }
      }

      return true;
   }

   @Override
   public Entity spawnEntityFromNbt(World var1, EntityType var2, Object var3) {
      ServerLevel var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.world.entity.Entity var5 = HelperR1_26.getEntityTypeByKey(var2.getName()).create(var4, EntitySpawnReason.MOB_SUMMONED);
      var5.load(TagValueInput.create(new Collector(), var5.registryAccess(), (CompoundTag)var3));
      var4.tryAddFreshEntityWithPassengers(var5);
      return var5.getBukkitEntity();
   }

   @Override
   public void disableSitting(Entity var1) {
      TamableAnimal var2 = (TamableAnimal)((CraftEntity)var1).getHandle();
      SitWhenOrderedToGoal var3 = new SitWhenOrderedToGoal(var2) {
         public boolean canUse() {
            return false;
         }
      };

      try {
         Set var4 = var2.goalSelector.getAvailableGoals();
         Iterator var5 = var4.iterator();
         ArrayList var6 = new ArrayList(2);

         while (var5.hasNext()) {
            WrappedGoal var7 = (WrappedGoal)var5.next();
            if (var7.getGoal() instanceof SitWhenOrderedToGoal) {
               var5.remove();
               var6.add(new WrappedGoal(var7.getPriority(), var3));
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
      if (var2.properties().isEmpty()) {
         return null;
      }

      Collection<com.mojang.authlib.properties.Property> var3 = var2.properties().get("textures");
      if (var3.isEmpty()) {
         return null;
      }

      for (com.mojang.authlib.properties.Property var5 : var3) {
         if (var5.signature() != null) {
            return Skin.of(var5.value(), var5.signature());
         }
      }

      return null;
   }

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      ServerPlayer var2 = ((CraftPlayer)var1).getHandle();
      Abilities var3 = var2.getAbilities();
      TagValueOutput var4 = TagValueOutput.createWithContext(new Collector(), var2.registryAccess());
      var4.store(":)", Packed.CODEC, var3.pack());
      return HelperR1_26.wrapCompound(var4.buildResult().getCompoundOrEmpty(":)"));
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      ServerPlayer var3 = ((CraftPlayer)var1).getHandle();
      CompoundTag var4 = new CompoundTag();
      var4.put(":P", HelperR1_26.toNmsCompound(var2));
      ValueInput var5 = TagValueInput.create(new Collector(), var3.registryAccess(), var4);
      var5.read(":P", Packed.CODEC).ifPresent(var1x -> var3.getAbilities().apply(var1x));
      var3.onUpdateAbilities();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().getCombatTracker().getDeathMessage().getString();
   }

   @Override
   public Material fromLegacyMaterial(Material var1, byte var2) {
      Material var3 = CraftMagicNumbers.INSTANCE.toLegacy(var1);
      return CraftMagicNumbers.INSTANCE.fromLegacy(new MaterialData(var3, var2));
   }

   @Override
   public String getBlockKey(BlockData var1) {
      return HelperR1_26.getBlockKey(((CraftBlockData)var1).getState().getBlock()).toString();
   }

   @Override
   public Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2) {
      ArrayList var3 = new ArrayList(var2.size());

      for (java.util.Map.Entry var5 : var2.entrySet()) {
         var3.add(new Pair(EquipmentSlot.byName(((Slot)var5.getKey()).getInternalIdV17()), CraftItemStack.asNMSCopy((ItemStack)var5.getValue())));
      }

      return new Object[]{new ClientboundSetEquipmentPacket(var1, var3)};
   }

   @Override
   public void setCustomTag(ItemMeta var1, String var2, @Nullable ValueBase var3) {
      try {
         Map var4 = ((CraftPersistentDataContainer)var1.getPersistentDataContainer()).getRaw();
         if (var3 == null) {
            CompoundTag var7 = (CompoundTag)var4.get(getNbtNamespace());
            if (var7 == null) {
               return;
            }

            var7.remove(var2);
            if (var7.isEmpty()) {
               var4.remove(getNbtNamespace());
            }

            return;
         }

         CompoundTag var5 = (CompoundTag)var4.computeIfAbsent(getNbtNamespace(), var0 -> new CompoundTag());
         var5.put(var2, HelperR1_26.toNmsNbtTag(var3));
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Override
   public ValueBase getCustomTag(ItemMeta var1, String var2) {
      try {
         Map var3 = ((CraftPersistentDataContainer)var1.getPersistentDataContainer()).getRaw();
         CompoundTag var4 = (CompoundTag)var3.get(getNbtNamespace());
         if (var4 == null) {
            return null;
         }

         Tag var5 = var4.get(var2);
         return var5 == null ? null : NBTMirrorR1_26.wrapValue(var5);
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   @Override
   public void playPickupAnimation(Entity var1, Entity var2, int var3) {
      LivingEntity var4 = (LivingEntity)((CraftEntity)var1).getHandle();
      var4.take(((CraftEntity)var2).getHandle(), var3);
   }

   @Override
   public boolean isChunkSectionEmpty(World var1, int var2, int var3, int var4) {
      ServerLevel var5 = ((CraftWorld)var1).getHandle();
      LevelChunkSection var6 = var5.getChunk(var2, var3).getSection(var5.getSectionIndex(var4 << 4));
      return var6 == null || var6.hasOnlyAir();
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      try {
         CompoundTag var2 = HelperR1_26.toNmsCompound(var1);
         CompoundTag var3 = this.dataUpgrader.upgradeItemStack(var2);
         Optional<net.minecraft.world.item.ItemStack> var4 = HelperR1_26.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var3);
         return HelperR1_26.asBukkitMirror(var4.orElse(net.minecraft.world.item.ItemStack.EMPTY));
      } catch (Exception var5) {
         throw new RuntimeException(var5);
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      try {
         net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
         CompoundTag var4 = HelperR1_26.toNmsCompound(var2);
         if (var3 == null) {
            return var1;
         }

         CompoundTag var5 = this.dataUpgrader.upgradeLegacyItem(var4, BuiltInRegistries.ITEM.getKey(var3.getItem()).getPath(), var3.getCount());
         HelperR1_26.mergeCompound((CompoundTag)HelperR1_26.encodeItemStack(CraftRegistry.getMinecraftRegistry(), var3), var5);
         Optional<net.minecraft.world.item.ItemStack> var6 = HelperR1_26.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var5);
         return HelperR1_26.asBukkitMirror(var6.orElse(var3));
      } catch (Exception var7) {
         throw new IllegalArgumentException(var1 == null ? "null" : var1.toString(), var7);
      }
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         CompoundTag var2 = TagParser.parseCompoundFully(var1);
         return (CompoundBase)(var2 != null ? HelperR1_26.wrapCompound(var2) : new CompoundValue());
      } catch (CommandSyntaxException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      return HelperR1_26.toNmsCompound(var1).toString();
   }

   @Override
   public float getAttackDamage(Player var1) {
      ServerPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = var2.getAttackStrengthScale(0.5F);
      float var4 = (float)var2.getAttributeValue(Attributes.ATTACK_DAMAGE);
      float var5 = EnchantmentHelper.modifyDamage(var2.level(), var2.getWeaponItem(), var2, var2.damageSources().generic(), var4) - var4;
      var4 *= 0.2F + var3 * var3 * 0.8F;
      var5 *= var3;
      if (var4 <= 0.0F && var5 <= 0.0F) {
         return 0.0F;
      }

      var4 += var2.getWeaponItem().getItem().getAttackDamageBonus(var2, var4, var2.damageSources().generic());
      boolean var6 = var3 > 0.9F;
      boolean var7 = var6
         && var2.flyDist > 0.0F
         && !var2.onGround()
         && !var2.onClimbable()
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
   public Entity getEntityById(World var1, int var2) {
      net.minecraft.world.entity.Entity var3 = ((CraftWorld)var1).getHandle().getEntity(var2);
      return var3 != null ? var3.getBukkitEntity() : null;
   }

   @Override
   public double getItemDamage(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      DedicatedServer var3 = ((CraftServer)Bukkit.getServer()).getServer();
      ItemAttributeModifiers var4 = (ItemAttributeModifiers)var2.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      ServerLevel var5 = (ServerLevel)var3.getAllLevels().iterator().next();
      ServerPlayer var6 = new ServerPlayer(var3, var5, new GameProfile(UUID.randomUUID(), "MetallicGoat"), ClientInformation.createDefault());
      double var7 = 1.0;
      double var9 = 1.0;

      for (net.minecraft.world.item.component.ItemAttributeModifiers.Entry var12 : var4.modifiers()) {
         if (var12.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
            double var13 = var12.modifier().amount();
            switch (var12.modifier().operation()) {
               case ADD_VALUE:
                  var9 += var13;
                  break;
               case ADD_MULTIPLIED_BASE:
                  var9 += var13 * 1.0;
                  break;
               case ADD_MULTIPLIED_TOTAL:
                  var9 += var13 * var9;
            }
         }
      }

      return EnchantmentHelper.modifyDamage(
         (ServerLevel)MinecraftServer.getServer().getAllLevels().iterator().next(), var2, var6, var6.damageSources().playerAttack(var6), (float)var9
      );
   }

   @Override
   public void registerCommand(String var1, Command var2) {
      SimpleCommandMap var3 = ((CraftServer)Bukkit.getServer()).getCommandMap();
      Map var4 = (Map)ReflectionUtil.getDeclaredFieldValue(SimpleCommandMap.class, "knownCommands", var3);
      var4.put(var1, var2);
   }

   @Override
   public void setCreditsScreen(Player var1, boolean var2) {
      this.sendPacket(var1, new ClientboundGameEventPacket(ClientboundGameEventPacket.IMMEDIATE_RESPAWN, var2 ? 1.0F : 0.0F));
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
      net.minecraft.world.scores.Objective var2 = (net.minecraft.world.scores.Objective)ReflectionUtil.getDeclaredFieldValue(var1.getClass(), "objective", var1);
      var2.setNumberFormat(BlankFormat.INSTANCE);
   }

   @Override
   public void playSoundWithSeed(Location var1, String var2, float var3, float var4, long var5) {
      ServerLevel var7 = ((CraftWorld)var1.getWorld()).getHandle();
      Packet var8 = HelperR1_26.createSoundPacket(var1, var2, var3, var4, var5);
      var7.getServer().getPlayerList().broadcast(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.dimension(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, String var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR1_26.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public void playSoundWithSeed(Location var1, Sound var2, float var3, float var4, long var5) {
      ServerLevel var7 = ((CraftWorld)var1.getWorld()).getHandle();
      Packet var8 = HelperR1_26.createSoundPacket(var1, var2, var3, var4, var5);
      var7.getServer().getPlayerList().broadcast(null, var1.getX(), var1.getY(), var1.getZ(), var3 > 1.0F ? 16.0F * var3 : 16.0, var7.dimension(), var8);
   }

   @Override
   public void playSoundWithSeed(Player var1, Location var2, Sound var3, float var4, float var5, long var6) {
      this.sendPacket(var1, HelperR1_26.createSoundPacket(var2, var3, var4, var5, var6));
   }

   @Override
   public CompoundBase getItemComponentsNbt(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      if (var2 != null && !var2.isEmpty()) {
         Tag var3 = HelperR1_26.encodeItemStack(CraftRegistry.getMinecraftRegistry(), var2, new CompoundTag());
         return HelperR1_26.wrapCompound((CompoundTag)var3);
      } else {
         return null;
      }
   }

   @Override
   public ItemStack itemFromComponentsNbt(CompoundBase var1) {
      Optional<net.minecraft.world.item.ItemStack> var2 = HelperR1_26.decodeItemStack(CraftRegistry.getMinecraftRegistry(), HelperR1_26.toNmsCompound(var1));
      return HelperR1_26.asBukkitMirror(var2.orElse(net.minecraft.world.item.ItemStack.EMPTY));
   }

   @Override
   public ItemStack applyItemComponents(ItemStack var1, String var2) {
      net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      if (var3.isEmpty()) {
         return var1;
      }

      try {
         ItemParser var8 = new ItemParser(CraftRegistry.getMinecraftRegistry());
         ItemInput var9 = var8.parse(new StringReader("minecraft:stone" + var2));
         var3.applyComponents(var9.components());
         return HelperR1_26.asBukkitMirror(var3);
      } catch (Exception var7) {
         try {
            CompoundTag var4 = this.dataUpgrader.parseComponents(var2);
            CompoundTag var5 = this.dataUpgrader.upgradeLegacyItem(var4, BuiltInRegistries.ITEM.getKey(var3.getItem()).toString(), var3.getCount());
            return HelperR1_26.decodeItemStack(CraftRegistry.getMinecraftRegistry(), var5).map(var0 -> HelperR1_26.asBukkitMirror(var0)).get();
         } catch (Exception var6) {
            throw new IllegalStateException(var6);
         }
      }
   }

   @Override
   public String getItemComponentsString(ItemStack var1) {
      net.minecraft.world.item.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      return !var2.isEmpty() && !var2.getComponents().isEmpty() ? HelperR1_26.serializeComponents(var2.getComponentsPatch(), CraftRegistry.getMinecraftRegistry()) : null;
   }

   @Override
   public void addTransientModifier(org.bukkit.attribute.AttributeInstance var1, AttributeModifier var2) {
      AttributeInstance var3 = (AttributeInstance)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      var3.addTransientModifier(CraftAttributeInstance.convert(var2));
   }

   @Override
   public boolean hasAttributeModifier(org.bukkit.attribute.AttributeInstance var1, NamespacedKey var2) {
      AttributeInstance var3 = (AttributeInstance)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      return var3.hasModifier(CraftNamespacedKey.toMinecraft(var2));
   }

   @Override
   public void removeAttributeModifier(org.bukkit.attribute.AttributeInstance var1, NamespacedKey var2) {
      AttributeInstance var3 = (AttributeInstance)ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      var3.removeModifier(CraftNamespacedKey.toMinecraft(var2));
   }

   @Override
   public Set<Object> getAttributeModifierKeys(org.bukkit.attribute.AttributeInstance var1) {
      Object var2 = ReflectionUtil.getFieldValue(this.attributeInstanceHandleField, var1);
      Map<Identifier, ?> var3 = (Map<Identifier, ?>)ReflectionUtil.getFieldValue(this.permanentAttributeModifiersField, var2);
      return (Set<Object>)(Set<?>)var3.keySet().stream().map(CraftNamespacedKey::fromMinecraft).collect(FastUtil.toSetCollector());
   }

   @Override
   public void setFireballDirection(Entity var1, Vector var2, double var3) {
      AbstractHurtingProjectile var5 = (AbstractHurtingProjectile)((CraftEntity)var1).getHandle();
      var5.assignDirectionalMovement(new Vec3(var2.getX(), var2.getY(), var2.getZ()), var3 * 0.1);
   }

   @Override
   public void setFireballAcceleration(Entity var1, double var2) {
      ((AbstractHurtingProjectile)((CraftEntity)var1).getHandle()).accelerationPower = var2;
   }

   @Override
   public Object withTeleportY(Object var1, double var2) {
      ClientboundTeleportEntityPacket var4 = (ClientboundTeleportEntityPacket)var1;
      Set var5;
      if (var4.relatives().contains(Relative.Y)) {
         var5 = EnumSet.copyOf(var4.relatives());
         var5.remove(Relative.Y);
      } else {
         var5 = var4.relatives();
      }

      PositionMoveRotation var6 = var4.change();
      Vec3 var7 = var6.position();
      PositionMoveRotation var8 = new PositionMoveRotation(new Vec3(var7.x, var2, var7.z), var6.deltaMovement(), var6.yRot(), var6.xRot());
      return new ClientboundTeleportEntityPacket(var4.id(), var8, var5, var4.onGround());
   }

   @Override
   public Object withPacketEntityId(Object var1, int var2) {
      return HelperR1_26_3.stripYDeltaPacket(var1, var2);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
