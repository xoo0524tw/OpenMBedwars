package de.marcely.bedwars.nms.legacy;

import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.UuidModifier;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.Operation;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.io.File;
import java.io.FilenameFilter;
import java.lang.reflect.Field;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.server.v1_8_R3.AttributeInstance;
import net.minecraft.server.v1_8_R3.AttributeMapBase;
import net.minecraft.server.v1_8_R3.AttributeModifier;
import net.minecraft.server.v1_8_R3.BlockChest;
import net.minecraft.server.v1_8_R3.BlockPosition;
import net.minecraft.server.v1_8_R3.Blocks;
import net.minecraft.server.v1_8_R3.ChatComponentText;
import net.minecraft.server.v1_8_R3.ChatMessage;
import net.minecraft.server.v1_8_R3.Chunk;
import net.minecraft.server.v1_8_R3.ChunkSection;
import net.minecraft.server.v1_8_R3.Container;
import net.minecraft.server.v1_8_R3.ContainerAnvil;
import net.minecraft.server.v1_8_R3.DedicatedServer;
import net.minecraft.server.v1_8_R3.EnchantmentManager;
import net.minecraft.server.v1_8_R3.EntityArrow;
import net.minecraft.server.v1_8_R3.EntityFireball;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityLiving;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.EntityTameableAnimal;
import net.minecraft.server.v1_8_R3.EntityTypes;
import net.minecraft.server.v1_8_R3.EnumMonsterType;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.IBlockData;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.IDataManager;
import net.minecraft.server.v1_8_R3.IMerchant;
import net.minecraft.server.v1_8_R3.LongHashMap;
import net.minecraft.server.v1_8_R3.MerchantRecipe;
import net.minecraft.server.v1_8_R3.MerchantRecipeList;
import net.minecraft.server.v1_8_R3.MinecraftServer;
import net.minecraft.server.v1_8_R3.MobEffectList;
import net.minecraft.server.v1_8_R3.MojangsonParseException;
import net.minecraft.server.v1_8_R3.MojangsonParser;
import net.minecraft.server.v1_8_R3.NBTBase;
import net.minecraft.server.v1_8_R3.NBTTagByte;
import net.minecraft.server.v1_8_R3.NBTTagByteArray;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import net.minecraft.server.v1_8_R3.NBTTagDouble;
import net.minecraft.server.v1_8_R3.NBTTagFloat;
import net.minecraft.server.v1_8_R3.NBTTagInt;
import net.minecraft.server.v1_8_R3.NBTTagIntArray;
import net.minecraft.server.v1_8_R3.NBTTagList;
import net.minecraft.server.v1_8_R3.NBTTagLong;
import net.minecraft.server.v1_8_R3.NBTTagShort;
import net.minecraft.server.v1_8_R3.NBTTagString;
import net.minecraft.server.v1_8_R3.NextTickListEntry;
import net.minecraft.server.v1_8_R3.Packet;
import net.minecraft.server.v1_8_R3.PacketPlayInClientCommand;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PacketPlayOutGameStateChange;
import net.minecraft.server.v1_8_R3.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardTeam;
import net.minecraft.server.v1_8_R3.PacketPlayOutTitle;
import net.minecraft.server.v1_8_R3.PacketPlayOutUpdateTime;
import net.minecraft.server.v1_8_R3.PathEntity;
import net.minecraft.server.v1_8_R3.PathfinderGoalSit;
import net.minecraft.server.v1_8_R3.PersistentCollection;
import net.minecraft.server.v1_8_R3.PlayerChunkMap;
import net.minecraft.server.v1_8_R3.PlayerConnection;
import net.minecraft.server.v1_8_R3.ScoreboardTeam;
import net.minecraft.server.v1_8_R3.TileEntity;
import net.minecraft.server.v1_8_R3.TileEntityChest;
import net.minecraft.server.v1_8_R3.TileEntityEnderChest;
import net.minecraft.server.v1_8_R3.TileEntitySkull;
import net.minecraft.server.v1_8_R3.WorldMap;
import net.minecraft.server.v1_8_R3.WorldServer;
import net.minecraft.server.v1_8_R3.IChatBaseComponent.ChatSerializer;
import net.minecraft.server.v1_8_R3.PacketPlayInClientCommand.EnumClientCommand;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.PlayerInfoData;
import net.minecraft.server.v1_8_R3.ScoreboardTeamBase.EnumNameTagVisibility;
import net.minecraft.server.v1_8_R3.WorldSettings.EnumGamemode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_8_R3.CraftChunk;
import org.bukkit.craftbukkit.v1_8_R3.CraftServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftSound;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.block.CraftSkull;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftArrow;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftFireball;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.event.CraftEventFactory;
import org.bukkit.craftbukkit.v1_8_R3.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;
import de.marcely.bedwars.nbt.CompoundBase;
import de.marcely.bedwars.nbt.CompoundValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nbt.ValueType;
import de.marcely.bedwars.nms.Attribute;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.VersionHandler;
import de.marcely.bedwars.util.RectBox;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R3_8 extends VersionHandler {
   public R3_8(int var1) {
      super(var1);
   }
   @Override
   public Object toNmsNbt(ValueBase var1) {
      return this.convertToNmsNbt(var1);
   }


   @Override
   public void forceRespawn(Player var1) {
      ((CraftPlayer)var1).getHandle().playerConnection.a(new PacketPlayInClientCommand(EnumClientCommand.PERFORM_RESPAWN));
   }

   @Override
   public void setFollowRange(Entity var1, double var2) {
      AttributeInstance var4 = ((EntityInsentient)((CraftEntity)var1).getHandle()).getAttributeInstance(GenericAttributes.FOLLOW_RANGE);
      var4.setValue(var2);
   }

   @Override
   public void setMovementSpeed(Entity var1, double var2) {
      AttributeInstance var4 = ((EntityInsentient)((CraftEntity)var1).getHandle()).getAttributeInstance(GenericAttributes.MOVEMENT_SPEED);
      var4.setValue(var2);
   }

   @Override
   public void navigateTo(Entity var1, Location var2) {
      EntityInsentient var3 = (EntityInsentient)((CraftEntity)var1).getHandle();
      if (var2 == null) {
         var3.getNavigation().a((PathEntity)null, 1.0);
      } else {
         PathEntity var4 = var3.getNavigation().a(var2.getX(), var2.getY(), var2.getZ());
         var3.getNavigation().a(var4, 1.0);
      }
   }

   @Override
   public ItemStack setSpawnEggType(ItemStack var1, EntityType var2) {
      var1.setDurability(var2.getTypeId());
      return var1;
   }

   @Override
   public EntityType getSpawnEggType(ItemStack var1) {
      return EntityType.fromId(var1.getDurability());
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
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "c").set(var3, var2.getPrefix());
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "d").set(var3, var2.getSuffix());
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "e").set(var3, EnumNameTagVisibility.values()[var2.getNameTagVisibility().getId()].e);
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "g").set(var3, var2.getEntries());
         ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "h").set(var3, 0);
         if (var2.getColor() != null) {
            ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "f").set(var3, var2.getColor().ordinal());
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
      ReflectionUtil.setField(ReflectionUtil.getDeclaredField(PacketPlayOutScoreboardTeam.class, "h"), var3, 1);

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
      try {
         EntityPlayer var4 = ((CraftPlayer)var1).getHandle();
         PacketPlayOutPlayerInfo var5 = new PacketPlayOutPlayerInfo(EnumPlayerInfoAction.UPDATE_GAME_MODE, new EntityPlayer[0]);
         PlayerInfoData var6 = PlayerInfoData.class
            .getConstructor(PacketPlayOutPlayerInfo.class, GameProfile.class, int.class, EnumGamemode.class, IChatBaseComponent.class)
            .newInstance(var5, var4.getProfile(), var4.ping, EnumGamemode.getById(var3), var4.getPlayerListName());
         ReflectionUtil.setField(ReflectionUtil.getDeclaredField(PacketPlayOutPlayerInfo.class, "b"), var5, Collections.singletonList(var6));

         for (Player var8 : var2) {
            ((CraftPlayer)var8).getHandle().playerConnection.sendPacket(var5);
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      }
   }

   @Override
   public void openVillagerGUI(final VillagerGUI var1, Player var2) {
      final EntityPlayer var3 = ((CraftPlayer)var2).getHandle();
      final MerchantRecipeList var4 = new MerchantRecipeList();

      for (VillagerOffer var6 : var1.getOffers()) {
         MerchantRecipe var7 = new MerchantRecipe(
            CraftItemStack.asNMSCopy(var6.getFirstPrice()),
            CraftItemStack.asNMSCopy(var6.getSecondPrice()),
            CraftItemStack.asNMSCopy(var6.getResult()),
            0,
            Integer.MAX_VALUE
         );
         var4.add(var7);
      }

      IMerchant var8 = new IMerchant() {
         public void setTradingPlayer(EntityHuman var1x) {
         }

         public EntityHuman getTrader() {
            return var3;
         }

         public MerchantRecipeList getOffers(EntityHuman var1x) {
            return var4;
         }

         public void notifyTrade(MerchantRecipe var1x) {
         }

         public void notifyTradeUpdated(net.minecraft.server.v1_8_R3.ItemStack var1x) {
         }

         public IChatBaseComponent getScoreboardDisplayName() {
            return new ChatComponentText(ScoreboardTeam.getPlayerDisplayName(null, var1.getTitle()));
         }
      };
      var3.openTrade(var8);
   }

   @Override
   public Inventory openAnvilGUI(AnvilGUI var1, Player var2) {
      EntityPlayer var3 = ((CraftPlayer)var2).getHandle();
      ContainerAnvil var4 = new ContainerAnvil(var3.inventory, var3.world, new BlockPosition(0, 0, 0), var3) {
         public boolean canUse(EntityHuman var1) {
            return true;
         }

         public void onClose(EntityHuman var1) {
         }
      };
      Inventory var5 = var4.getBukkitView().getTopInventory();
      var5.setItem(0, createAnvilInputItem(var1));
      int var6 = var3.nextContainerCounter();
      PacketPlayOutOpenWindow var7 = new PacketPlayOutOpenWindow(var6, "minecraft:anvil", new ChatMessage(Blocks.ANVIL.a() + ".name", new Object[0]));
      var3.playerConnection.sendPacket(var7);
      var3.activeContainer = var4;
      var4.windowId = var6;
      var4.addSlotListener(var3);
      return var5;
   }

   @Override
   public void sendTitle(Player var1, String var2, String var3, int var4, int var5, int var6) {
      ((CraftPlayer)var1).getHandle().playerConnection.sendPacket(new PacketPlayOutTitle(var4, var5, var6));
      var1.sendTitle(var2, var3);
   }

   @Override
   public String getServerProperty(String var1) {
      return ((DedicatedServer)MinecraftServer.getServer()).propertyManager.properties.getProperty(var1);
   }

   @Override
   public void setEntitySilent(Entity var1, boolean var2) {
      net.minecraft.server.v1_8_R3.Entity var3 = ((CraftEntity)var1).getHandle();
      var3.b(var2);
   }

   @Override
   public void teleportWithoutEvent(Entity var1, Location var2) {
      if (!(var1 instanceof CraftPlayer)) {
         net.minecraft.server.v1_8_R3.Entity var3 = ((CraftEntity)var1).getHandle();
         if (!var2.getWorld().equals(var1.getWorld())) {
            var3.teleportTo(var2, false);
            return;
         }

         var3.setLocation(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
      } else {
         EntityPlayer var6 = ((CraftPlayer)var1).getHandle();
         if (var1.getWorld().equals(var2.getWorld())) {
            var6.playerConnection.teleport(var2);
         } else {
            CraftServer var4 = (CraftServer)Bukkit.getServer();
            WorldServer var5 = ((CraftWorld)var2.getWorld()).getHandle();
            var4.getHandle().moveToWorld(var6, var5.dimension, true, var2, true);
         }
      }
   }

   @Override
   public void sendActionBar(Player var1, String var2) {
      IChatBaseComponent var3 = ChatSerializer.a("{\"text\": \"" + var2 + "\"}");
      PacketPlayOutChat var4 = new PacketPlayOutChat(var3, (byte)2);
      ((CraftPlayer)var1).getHandle().playerConnection.sendPacket(var4);
   }

   @Override
   public void sendPacket(Player var1, Object var2) {
      ((CraftPlayer)var1).getHandle().playerConnection.sendPacket((Packet)var2);
   }

   @Override
   public void setSkullTexture(Skull var1, String var2, UUID var3) {
      CraftSkull var4 = (CraftSkull)var1;
      GameProfile var5 = new GameProfile(var3, null);
      var5.getProperties().put("textures", new Property("textures", var2, "Randomized"));
      var4.setSkullType(SkullType.PLAYER);
      ReflectionUtil.setField(ReflectionUtil.getDeclaredField(CraftSkull.class, "profile"), var4, var5);
   }

   @Nullable
   @Override
   public String getSkullTexture(Skull var1) {
      Block var2 = var1.getBlock();
      TileEntitySkull var3 = (TileEntitySkull)((CraftWorld)var2.getWorld()).getHandle().getTileEntity(new BlockPosition(var2.getX(), var2.getY(), var2.getZ()));
      GameProfile var4 = var3.getGameProfile();
      Collection<Property> var5 = var4.getProperties().get("textures");
      return !var5.isEmpty() ? ((Property)var5.iterator().next()).getValue() : null;
   }

   @Override
   public void setSkullTexture(SkullMeta var1, String var2, UUID var3) {
      GameProfile var4 = new GameProfile(var3, null);
      var4.getProperties().put("textures", new Property("textures", var2));

      try {
         Field var5 = var1.getClass().getDeclaredField("profile");
         var5.setAccessible(true);
         var5.set(var1, var4);
      } catch (NoSuchFieldException | SecurityException | IllegalArgumentException | IllegalAccessException var6) {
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
      NBTTagCompound var2 = new NBTTagCompound();
      ((CraftEntity)var1).getHandle().e(var2);
      return wrapCompound(var2);
   }

   public static CompoundBase wrapCompound(NBTTagCompound var0) {
      return NBTMirrorR3_8.wrapCompound(var0);
   }

   public static ValueBase wrapValue(NBTBase var0) {
      return NBTMirrorR3_8.wrapValue(var0);
   }

   public NBTBase convertToNmsNbt(ValueBase var1) {
      return toNmsNbtTag(var1);
   }

   public static NBTTagCompound toNmsCompound(CompoundBase var0) {
      NBTTagCompound var1 = NBTMirrorR3_8.unwrapCompound(var0);
      if (var1 != null) {
         return var1;
      }

      var1 = new NBTTagCompound();

      for (Entry var3 : var0.asEntries()) {
         NBTBase var4 = toNmsNbtTag((ValueBase)var3.getValue());
         if (var4 != null) {
            var1.set((String)var3.getKey(), var4);
         }
      }

      return var1;
   }

   public static NBTBase toNmsNbtTag(ValueBase var0) {
      if (var0.getType() == ValueType.COMPOUND) {
         return toNmsCompound((CompoundBase)var0);
      }

      NBTBase var1 = NBTMirrorR3_8.unwrapValue(var0);
      if (var1 != null) {
         return var1;
      }

      switch (var0.getType()) {
         case BYTE:
            return new NBTTagByte(var0.asByte());
         case SHORT:
            return new NBTTagShort(var0.asShort());
         case INTEGER:
            return new NBTTagInt(var0.asInt());
         case LONG:
            return new NBTTagLong(var0.asLong());
         case FLOAT:
            return new NBTTagFloat(var0.asFloat());
         case DOUBLE:
            return new NBTTagDouble(var0.asDouble());
         case ARRAY_BYTE:
            return new NBTTagByteArray(var0.asByteArray());
         case STRING:
            return new NBTTagString(var0.asString());
         case BOOLEAN:
            return new NBTTagByte((byte)(var0.asBoolean() ? 1 : 0));
         case COLLECTION:
            NBTTagList var5 = new NBTTagList();

            for (ValueBase var3 : var0.asList()) {
               NBTBase var4 = toNmsNbtTag(var3);
               if (var4 != null) {
                  var5.add(var4);
               }
            }

            return var5;
         case ARRAY_INTEGER:
            return new NBTTagIntArray(var0.asIntArray());
         default:
            return null;
      }
   }

   @Override
   public void setArrowPickupable(Arrow var1, boolean var2) {
      EntityArrow var3 = ((CraftArrow)var1).getHandle();
      var3.fromPlayer = var2 ? 1 : 0;
   }

   @Nullable
   @Override
   public RectBox getBlockBoundingBox(Block var1) {
      Chunk var2 = ((CraftChunk)var1.getChunk()).getHandle();
      IBlockData var3 = var2.getBlockData(new BlockPosition(var1.getX(), var1.getY(), var1.getZ()));
      net.minecraft.server.v1_8_R3.Block var4 = var3.getBlock();
      if (!var4.a(var3, false)) {
         return null;
      }

      var4.updateShape(var2.world, new BlockPosition(var1.getX(), var1.getY(), var1.getZ()));
      return new RectBox(var4.B(), var4.D(), var4.F(), var4.C(), var4.E(), var4.G());
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      TileEntity var2 = ((CraftWorld)var1.getWorld()).getHandle().getTileEntity(new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ()));
      if (var2 == null) {
         return null;
      }

      NBTTagCompound var3 = new NBTTagCompound();
      var2.b(var3);
      return wrapCompound(var3);
   }

   @Override
   public boolean setBlockFromNbt(Location var1, Object var2, Function<String, Collection<String>> var3) {
      TileEntity var4 = ((CraftWorld)var1.getWorld()).getHandle().getTileEntity(new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ()));
      if (var4 == null) {
         return true;
      }

      var4.a((NBTTagCompound)var2);
      return true;
   }

   @Override
   public Entity spawnEntityFromNbt(World var1, EntityType var2, Object var3) {
      WorldServer var4 = ((CraftWorld)var1).getHandle();
      net.minecraft.server.v1_8_R3.Entity var5 = EntityTypes.createEntityByName(var2.getName(), var4);
      var5.f((NBTTagCompound)var3);
      var4.addEntity(var5);
      return var5.getBukkitEntity();
   }

   @Override
   public String getLocale(Player var1) {
      return var1.spigot().getLocale();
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
         Field var4 = ReflectionUtil.getDeclaredField(EntityTameableAnimal.class, "bm");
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
   public Collection<Player> getPlayersTrackingChunk(World var1, int var2, int var3) {
      try {
         PlayerChunkMap var4 = ((CraftWorld)var1).getHandle().getPlayerChunkMap();
         if (var4 == null) {
            return null;
         }

         LongHashMap var5 = (LongHashMap)ReflectionUtil.getDeclaredField(PlayerChunkMap.class, "d").get(var4);
         Object var6 = var5.getEntry(var2 + 2147483647L | var3 + 2147483647L << 32);
         if (var6 == null) {
            return null;
         }

         List<EntityPlayer> var7 = (List<EntityPlayer>)ReflectionUtil.getDeclaredField(var6.getClass(), "b").get(var6);
         ArrayList var8 = new ArrayList(var7.size());

         for (EntityPlayer var10 : new ArrayList<>(var7)) {
            var8.add(var10.getBukkitEntity());
         }

         return var8;
      } catch (Exception var11) {
         var11.printStackTrace();
         return null;
      }
   }

   @Override
   public List<Attribute> getAttributes(Player var1) {
      Collection<AttributeInstance> var2 = ((CraftPlayer)var1).getHandle().getAttributeMap().a();
      ArrayList var3 = new ArrayList(var2.size());

      for (AttributeInstance var5 : var2) {
         String var6 = var5.getAttribute().getName();
         double var7 = var5.b();
         Collection<AttributeModifier> var9 = var5.c();
         ArrayList var10 = new ArrayList(var9.size());

         for (AttributeModifier var12 : var9) {
            UUID var13 = var12.a();
            String var14 = var12.b();
            double var15 = var12.d();
            int var17 = var12.c();
            var10.add(new UuidModifier(var13, var14, var15, Operation.values()[var17]));
         }

         var3.add(new Attribute(var6, var7, var10));
      }

      return var3;
   }

   @Override
   public void setAttributes(Player var1, List<Attribute> var2) {
      AttributeMapBase var3 = ((CraftPlayer)var1).getHandle().getAttributeMap();

      for (Attribute var5 : var2) {
         AttributeInstance var6 = var3.a(var5.getName());
         if (var6 != null) {
            var6.setValue(var5.getBaseValue());

            for (AttributeModifier var8 : var6.c()) {
               var6.c(var8);
            }

            var5.getModifiers(UuidModifier.class).forEachRemaining(var1x -> {
               AttributeModifier var2x = new AttributeModifier(var1x.getId(), var1x.getName(), var1x.getAmount(), var1x.getOperation().ordinal());
               var6.b(var2x);
            });
         }
      }
   }

   @Override
   public CompoundBase getItemNbt(ItemStack var1) {
      net.minecraft.server.v1_8_R3.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var3 = new NBTTagCompound();
      return var2 != null ? wrapCompound(var2.save(var3)) : null;
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      net.minecraft.server.v1_8_R3.ItemStack var2 = net.minecraft.server.v1_8_R3.ItemStack.createStack(toNmsCompound(var1));
      return CraftItemStack.asBukkitCopy(var2);
   }

   @Override
   public CompoundBase getPlayerAbilities(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var3 = new NBTTagCompound();
      var2.abilities.a(var3);
      return wrapCompound(var3.getCompound("abilities"));
   }

   @Override
   public void setPlayerAbilities(Player var1, CompoundBase var2) {
      EntityPlayer var3 = ((CraftPlayer)var1).getHandle();
      NBTTagCompound var4 = new NBTTagCompound();
      var4.set("abilities", toNmsCompound(var2));
      var3.abilities.b(var4);
      var3.updateAbilities();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().combatTracker.b().c();
   }

   @Override
   public void simulateChestOpening(World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).b();
         } else if (var5 instanceof TileEntityChest) {
            TileEntityChest var6 = (TileEntityChest)var5;
            if (var6.l < 0) {
               var6.l = 0;
            }

            int var7 = Math.max(0, Math.min(15, var6.l));
            var6.l++;
            if (var6.getWorld() == null) {
               return;
            }

            var6.getWorld().makeSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.chestopen", 0.5F, ThreadLocalRandom.current().nextFloat() * 0.1F + 0.9F);
            var6.getWorld().playBlockAction(var6.getPosition(), var6.w(), 1, var6.l);
            if (var6.w() == Blocks.TRAPPED_CHEST) {
               int var8 = Math.max(0, Math.min(15, var6.l));
               if (var7 != var8) {
                  CraftEventFactory.callRedstoneChange(
                     var6.getWorld(), var6.getPosition().getX(), var6.getPosition().getY(), var6.getPosition().getZ(), var7, var8
                  );
               }
            }

            var6.getWorld().applyPhysics(var6.getPosition(), var6.w());
            var6.getWorld().applyPhysics(var6.getPosition().down(), var6.w());
         }
      }
   }

   @Override
   public void simulateChestClosing(World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).d();
         } else if (var5 instanceof TileEntityChest) {
            TileEntityChest var6 = (TileEntityChest)var5;
            if (var6.w() instanceof BlockChest) {
               int var7 = Math.max(0, Math.min(15, var6.l));
               var6.l--;
               if (var6.getWorld() == null) {
                  return;
               }

               var6.getWorld().makeSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.chestclosed", 0.5F, ThreadLocalRandom.current().nextFloat() * 0.1F + 0.9F);
               var6.getWorld().playBlockAction(var6.getPosition(), var6.w(), 1, var6.l);
               if (var6.w() == Blocks.TRAPPED_CHEST) {
                  int var8 = Math.max(0, Math.min(15, var6.l));
                  if (var7 != var8) {
                     CraftEventFactory.callRedstoneChange(
                        var6.getWorld(), var6.getPosition().getX(), var6.getPosition().getY(), var6.getPosition().getZ(), var7, var8
                     );
                  }
               }

               var6.getWorld().applyPhysics(var6.getPosition(), var6.w());
               var6.getWorld().applyPhysics(var6.getPosition().down(), var6.w());
            }
         }
      }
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

         var5.set(var2, this.convertToNmsNbt(var3));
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
         return var5 == null ? null : wrapValue(var5);
      } catch (Exception var6) {
         var6.printStackTrace();
         return null;
      }
   }

   private Map<String, NBTBase> getUnhandledTags(ItemMeta var1) { try {
      return (Map<String, NBTBase>)NMSClass.unhandledTagsField.get(var1);
    } catch (Throwable _st) { throw R3_8._sneakyThrow(_st); } }

   @Override
   public void playPickupAnimation(Entity var1, Entity var2, int var3) {
      EntityLiving var4 = (EntityLiving)((CraftEntity)var1).getHandle();
      var4.receive(((CraftEntity)var2).getHandle(), var3);
   }

   @Override
   public boolean isChunkSectionEmpty(World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();
      ChunkSection var6 = var5.getChunkAt(var2, var3).getSections()[var4];
      return var6 == null || var6.a();
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         NBTTagCompound var2 = MojangsonParser.parse(var1);
         return (CompoundBase)(var2 != null ? wrapCompound(var2) : new CompoundValue());
      } catch (MojangsonParseException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      net.minecraft.server.v1_8_R3.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var4 = toNmsCompound(var2);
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
      net.minecraft.server.v1_8_R3.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      return var2 != null && var2.getTag() != null ? this.formatNbtString(var2.getTag()) : null;
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTTagCompound var2 = toNmsCompound(var1);
      return var2 != null ? this.formatNbtString(var2) : null;
   }

   private String formatNbtString(NBTBase var1) {
      if (var1.getTypeId() == 9) {
         NBTTagList var10 = (NBTTagList)var1;
         StringBuilder var12 = new StringBuilder("[");

         for (int var14 = 0; var14 < var10.size(); var14++) {
            if (var14 != 0) {
               var12.append(',');
            }

            var12.append(this.formatNbtString(var10.g(var14)));
         }

         return var12.append(']').toString();
      } else if (var1.getTypeId() == 10) {
         NBTTagCompound var9 = (NBTTagCompound)var1;
         StringBuilder var11 = new StringBuilder("{");
         int var13 = 0;

         for (String var16 : var9.c()) {
            var11.append(var16);
            var11.append(":");
            var11.append(this.formatNbtString(var9.get(var16)));
            if (++var13 != var9.c().size()) {
               var11.append(",");
            }
         }

         return var11.append('}').toString();
      } else if (var1.getTypeId() == 7) {
         NBTTagByteArray var2 = (NBTTagByteArray)var1;
         StringBuilder var3 = new StringBuilder("[");
         int var4 = 0;

         for (byte var8 : var2.c()) {
            var3.append(var8 + "b");
            if (++var4 != var2.c().length) {
               var3.append(",");
            }
         }

         return var3.append("]").toString();
      } else {
         return var1.toString();
      }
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
      var5.motX = var5.dirX * var3;
      var5.motY = var5.dirY * var3;
      var5.motZ = var5.dirZ * var3;
      var5.velocityChanged = true;
   }

   @Override
   public void setMotd(String var1) {
      MinecraftServer.getServer().setMotd(var1);
   }

   @Override
   public float getAttackDamage(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      float var3 = (float)var2.getAttributeInstance(GenericAttributes.ATTACK_DAMAGE).getValue();
      float var4 = EnchantmentManager.a(var2.bA(), EnumMonsterType.UNDEFINED);
      if (var3 <= 0.0F && var4 <= 0.0F) {
         return 0.0F;
      }

      boolean var5 = var2.fallDistance > 0.0F && !var2.onGround && !var2.k_() && !var2.V() && !var2.hasEffect(MobEffectList.BLINDNESS) && var2.vehicle == null;
      if (var5 && var3 > 0.0F) {
         var3 *= 1.5F;
      }

      return var3 + var4;
   }

   @Nullable
   @Override
   public Entity getEntityById(World var1, int var2) {
      net.minecraft.server.v1_8_R3.Entity var3 = ((CraftWorld)var1).getHandle().a(var2);
      return var3 != null ? var3.getBukkitEntity() : null;
   }

   @Override
   public Object[] createEquipmentPackets(int var1, Map<Slot, ItemStack> var2) {
      Object[] var3 = new Object[var2.size()];
      int var4 = 0;

      for (Entry var6 : var2.entrySet()) {
         var3[var4++] = new PacketPlayOutEntityEquipment(var1, ((Slot)var6.getKey()).getInternalIdV8(), CraftItemStack.asNMSCopy((ItemStack)var6.getValue()));
      }

      return var3;
   }

   @Override
   public double getItemDamage(ItemStack var1) {
      net.minecraft.server.v1_8_R3.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      Multimap var3 = var2.B();
      Collection<AttributeModifier> var4 = var3.get(GenericAttributes.ATTACK_DAMAGE.getName());
      double var5 = 1.0;
      if (!var4.isEmpty()) {
         double var7 = 1.0;

         for (AttributeModifier var10 : var4) {
            if (var10.c() == 0) {
               var7 += var10.d();
            }
         }

         double var13 = var7;

         for (AttributeModifier var12 : var4) {
            if (var12.c() == 1) {
               var13 += var7 * var12.d();
            }
         }

         for (AttributeModifier var15 : var4) {
            if (var15.c() == 2) {
               var13 *= 1.0 + var7 * var15.d();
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
         return (String)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "bo", new Class[0]).invoke(var2);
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
         return (String)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "bp", new Class[0]).invoke(var2);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Nullable
   @Override
   public Sound getSound(String var1) {
      var1 = var1.toLowerCase();

      for (Sound var5 : Sound.values()) {
         if (CraftSound.getSound(var5).equals(var1)) {
            return var5;
         }
      }

      return null;
   }

   @Override
   public float getEntityWidth(Entity var1) {
      return ((CraftEntity)var1).getHandle().width;
   }

   @Override
   public float getEntityHeight(Entity var1) {
      return ((CraftEntity)var1).getHandle().length;
   }

   @Override
   public boolean cancelBlockTick(World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();

      try {
         Iterable var6 = (Iterable)ReflectionUtil.getDeclaredField(WorldServer.class, "M").get(var5);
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
   public void refreshPlayer(Player var1) {
      EntityPlayer var2 = ((CraftPlayer)var1).getHandle();
      Container var3 = var2.activeContainer;
      if (var3 != null) {
         try {
            Field var4 = ReflectionUtil.getDeclaredField(Container.class, "tickCount");
            var4.set(var3, 0);
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   @Nullable
   public Arrow getPickedUpArrow(PlayerPickupItemEvent var1) {
      net.minecraft.server.v1_8_R3.Entity var2 = ((CraftEntity)var1.getItem()).getHandle();
      return var2.getBukkitEntity() instanceof Arrow ? (Arrow)var2.getBukkitEntity() : null;
   }

   @Override
   public void processWorld(World var1, int var2, Consumer<String> var3) {
      WorldServer var4 = (WorldServer)MinecraftServer.getServer().worlds.get(0);
      PersistentCollection var5 = var4.worldMaps;
      Map var6 = (Map)ReflectionUtil.getDeclaredFieldValue(PersistentCollection.class, "d", var5);
      Short var7 = (Short)var6.get("map");
      if (var7 != null) {
         if (var7 < 0 || var7 >= var2) {
            IDataManager var8 = var4.getDataManager();
            FilenameFilter var9 = (var0, var1x) -> var1x.startsWith("map_") && var1x.endsWith(".dat");
            Map<String, ?> var10 = (Map<String, ?>)ReflectionUtil.getDeclaredFieldValue(PersistentCollection.class, "a", var5);
            boolean var11 = false;
            if (var8 != null) {
               for (File var15 : new File(var8.getDirectory(), "data").listFiles(var9)) {
                  String var16 = var15.getName().substring(0, var15.getName().length() - 4);
                  WorldMap var17 = (WorldMap)var4.a(WorldMap.class, var16);
                  if (var17 != null && var17.scale == 3) {
                     boolean var18 = false;

                     for (byte var22 : var17.colors) {
                        if (var22 != 0) {
                           var18 = true;
                           break;
                        }
                     }

                     if (!var18 && var15.delete()) {
                        var10.remove(var16);
                        var5.c.remove(var17);
                        var11 = true;
                        var3.accept(var16);
                     }
                  }
               }

               if (var11) {
                  int var23 = Math.max(
                     0, var10.keySet().stream().filter(var0 -> var0.startsWith("map_")).mapToInt(var0 -> Short.valueOf(var0.substring(4))).max().orElse(0)
                  );
                  var6.put("map", (short)var23);
                  var5.a("map");
               }
            }
         }
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
