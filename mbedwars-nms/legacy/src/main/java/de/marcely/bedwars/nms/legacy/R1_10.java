package de.marcely.bedwars.nms.legacy;

import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.UuidModifier;
import de.marcely.bedwars.nms.Attribute.AttributeModifier.Operation;
import de.marcely.bedwars.api.world.hologram.HologramEquipment.Slot;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Helper;
import de.marcely.bedwars.tools.Skin;
import de.marcely.bedwars.tools.gui.VillagerOffer;
import de.marcely.bedwars.tools.gui.type.AnvilGUI;
import de.marcely.bedwars.tools.gui.type.VillagerGUI;
import java.lang.reflect.Field;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.server.v1_10_R1.AttributeInstance;
import net.minecraft.server.v1_10_R1.AttributeMapBase;
import net.minecraft.server.v1_10_R1.AttributeModifier;
import net.minecraft.server.v1_10_R1.AxisAlignedBB;
import net.minecraft.server.v1_10_R1.BlockChest;
import net.minecraft.server.v1_10_R1.BlockPosition;
import net.minecraft.server.v1_10_R1.Blocks;
import net.minecraft.server.v1_10_R1.ChatComponentText;
import net.minecraft.server.v1_10_R1.ChatMessage;
import net.minecraft.server.v1_10_R1.Chunk;
import net.minecraft.server.v1_10_R1.ChunkSection;
import net.minecraft.server.v1_10_R1.Container;
import net.minecraft.server.v1_10_R1.ContainerAnvil;
import net.minecraft.server.v1_10_R1.DedicatedServer;
import net.minecraft.server.v1_10_R1.EnchantmentManager;
import net.minecraft.server.v1_10_R1.EntityArrow;
import net.minecraft.server.v1_10_R1.EntityFireball;
import net.minecraft.server.v1_10_R1.EntityHuman;
import net.minecraft.server.v1_10_R1.EntityInsentient;
import net.minecraft.server.v1_10_R1.EntityLiving;
import net.minecraft.server.v1_10_R1.EntityPlayer;
import net.minecraft.server.v1_10_R1.EntityTameableAnimal;
import net.minecraft.server.v1_10_R1.EntityTypes;
import net.minecraft.server.v1_10_R1.EnumGamemode;
import net.minecraft.server.v1_10_R1.EnumItemSlot;
import net.minecraft.server.v1_10_R1.EnumMonsterType;
import net.minecraft.server.v1_10_R1.GenericAttributes;
import net.minecraft.server.v1_10_R1.IBlockData;
import net.minecraft.server.v1_10_R1.IChatBaseComponent;
import net.minecraft.server.v1_10_R1.IMerchant;
import net.minecraft.server.v1_10_R1.MerchantRecipe;
import net.minecraft.server.v1_10_R1.MerchantRecipeList;
import net.minecraft.server.v1_10_R1.MinecraftKey;
import net.minecraft.server.v1_10_R1.MinecraftServer;
import net.minecraft.server.v1_10_R1.MobEffects;
import net.minecraft.server.v1_10_R1.MojangsonParseException;
import net.minecraft.server.v1_10_R1.MojangsonParser;
import net.minecraft.server.v1_10_R1.NBTBase;
import net.minecraft.server.v1_10_R1.NBTTagByte;
import net.minecraft.server.v1_10_R1.NBTTagByteArray;
import net.minecraft.server.v1_10_R1.NBTTagCompound;
import net.minecraft.server.v1_10_R1.NBTTagDouble;
import net.minecraft.server.v1_10_R1.NBTTagFloat;
import net.minecraft.server.v1_10_R1.NBTTagInt;
import net.minecraft.server.v1_10_R1.NBTTagIntArray;
import net.minecraft.server.v1_10_R1.NBTTagList;
import net.minecraft.server.v1_10_R1.NBTTagLong;
import net.minecraft.server.v1_10_R1.NBTTagShort;
import net.minecraft.server.v1_10_R1.NBTTagString;
import net.minecraft.server.v1_10_R1.NextTickListEntry;
import net.minecraft.server.v1_10_R1.Packet;
import net.minecraft.server.v1_10_R1.PacketPlayInClientCommand;
import net.minecraft.server.v1_10_R1.PacketPlayOutChat;
import net.minecraft.server.v1_10_R1.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_10_R1.PacketPlayOutGameStateChange;
import net.minecraft.server.v1_10_R1.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_10_R1.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_10_R1.PacketPlayOutScoreboardTeam;
import net.minecraft.server.v1_10_R1.PacketPlayOutTitle;
import net.minecraft.server.v1_10_R1.PacketPlayOutUpdateTime;
import net.minecraft.server.v1_10_R1.PathEntity;
import net.minecraft.server.v1_10_R1.PathfinderGoalSit;
import net.minecraft.server.v1_10_R1.PlayerChunk;
import net.minecraft.server.v1_10_R1.PlayerChunkMap;
import net.minecraft.server.v1_10_R1.PlayerConnection;
import net.minecraft.server.v1_10_R1.ScoreboardTeam;
import net.minecraft.server.v1_10_R1.SoundEffect;
import net.minecraft.server.v1_10_R1.TileEntity;
import net.minecraft.server.v1_10_R1.TileEntityChest;
import net.minecraft.server.v1_10_R1.TileEntityEnderChest;
import net.minecraft.server.v1_10_R1.TileEntitySkull;
import net.minecraft.server.v1_10_R1.WorldServer;
import net.minecraft.server.v1_10_R1.EntityArrow.PickupStatus;
import net.minecraft.server.v1_10_R1.IChatBaseComponent.ChatSerializer;
import net.minecraft.server.v1_10_R1.PacketPlayInClientCommand.EnumClientCommand;
import net.minecraft.server.v1_10_R1.PacketPlayOutPlayerInfo.EnumPlayerInfoAction;
import net.minecraft.server.v1_10_R1.ScoreboardTeamBase.EnumNameTagVisibility;
import net.minecraft.server.v1_10_R1.ScoreboardTeamBase.EnumTeamPush;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SkullType;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.craftbukkit.v1_10_R1.CraftChunk;
import org.bukkit.craftbukkit.v1_10_R1.CraftServer;
import org.bukkit.craftbukkit.v1_10_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_10_R1.block.CraftSkull;
import org.bukkit.craftbukkit.v1_10_R1.entity.CraftArrow;
import org.bukkit.craftbukkit.v1_10_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_10_R1.entity.CraftFireball;
import org.bukkit.craftbukkit.v1_10_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_10_R1.event.CraftEventFactory;
import org.bukkit.craftbukkit.v1_10_R1.help.SimpleHelpMap;
import org.bukkit.craftbukkit.v1_10_R1.inventory.CraftItemStack;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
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
import de.marcely.bedwars.nbt.value.LongValue;
import de.marcely.bedwars.nbt.value.ShortValue;
import de.marcely.bedwars.nbt.value.StringValue;
import de.marcely.bedwars.nbt.ValueBase;
import de.marcely.bedwars.nms.Attribute;
import de.marcely.bedwars.nms.NMSClass;
import de.marcely.bedwars.nms.handler.VersionHandler10;
import de.marcely.bedwars.util.RectBox;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.util.TeamInfo;

public final class R1_10 extends VersionHandler10 {
   public R1_10(int var1) {
      super(var1);
   }

   @Override
   public Object toNmsNbt(ValueBase var1) {
      return this.toNmsNbtTag(var1);
   }

   public void setEntityNbtBoolean(Entity var1, String var2, boolean var3) {
      net.minecraft.server.v1_10_R1.Entity var4 = ((CraftEntity)var1).getHandle();
      NBTTagCompound var5 = new NBTTagCompound();
      var4.c(var5);
      if (var3) {
         var5.setInt(var2, 1);
      } else {
         var5.setInt(var2, 0);
      }

      var4.f(var5);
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
      net.minecraft.server.v1_10_R1.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var4 = var3.getTag();
      if (var4 == null) {
         var4 = new NBTTagCompound();
      }

      NBTTagCompound var5 = new NBTTagCompound();
      var5.setString("id", var2.name().charAt(0) + var2.name().toLowerCase().substring(1));
      var4.set("EntityTag", var5);
      var3.setTag(var4);
      return CraftItemStack.asBukkitCopy(var3);
   }

   @Override
   public EntityType getSpawnEggType(ItemStack var1) {
      net.minecraft.server.v1_10_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var3 = var2.getTag();
      if (var3 != null) {
         NBTTagCompound var4 = (NBTTagCompound)var3.get("EntityTag");
         if (var4 == null) {
            return null;
         }

         String var5 = var4.getString("id");
         if (var5 != null) {
            return this.parseEntityType(var5.replace("minecraft:", ""));
         }
      }

      return null;
   }

   @Override
   public void sendWorldTimePacket(Player var1, long var2) {
      PacketPlayOutUpdateTime var4 = new PacketPlayOutUpdateTime(var1.getPlayerTime(), var2, false);
      PlayerConnection var5 = ((CraftPlayer)var1).getHandle().playerConnection;
      var5.sendPacket(var4);
   }

   private EntityType parseEntityType(String var1) {
      if (var1 == null) {
         return null;
      }

      for (EntityType var5 : EntityType.values()) {
         if (var5.name().equalsIgnoreCase(var1)) {
            return var5;
         }
      }

      return null;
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
         Field var7 = PacketPlayOutPlayerInfo.class.getDeclaredField("b");
         var7.setAccessible(true);
         Object var6 = ((List)var7.get(var5)).get(0);
         var7 = var6.getClass().getDeclaredField("c");
         var7.setAccessible(true);
         var7.set(var6, EnumGamemode.getById(var3));
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      for (Player var11 : var2) {
         ((CraftPlayer)var11).getHandle().playerConnection.sendPacket(var5);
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

         public void notifyTradeUpdated(net.minecraft.server.v1_10_R1.ItemStack var1x) {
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
   public void teleportWithoutEvent(Entity var1, Location var2) {
      if (!(var1 instanceof CraftPlayer)) {
         net.minecraft.server.v1_10_R1.Entity var3 = ((CraftEntity)var1).getHandle();
         if (!var2.getWorld().equals(var1.getWorld())) {
            var3.teleportTo(var2, false);
            return;
         }

         var3.setLocation(var2.getX(), var2.getY(), var2.getZ(), var2.getYaw(), var2.getPitch());
         var3.world.entityJoinedWorld(var3, false);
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
      var5.getProperties().put("textures", new Property("textures", var2, null));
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
      return (CompoundValue)this.wrapValue(var2);
   }

   private ValueBase wrapValue(NBTBase var1) {
      switch (var1.getTypeId()) {
         case 0:
         default:
            return null;
         case 1:
            return new ByteValue(((NBTTagByte)var1).g());
         case 2:
            return new ShortValue(((NBTTagShort)var1).f());
         case 3:
            return new IntValue(((NBTTagInt)var1).e());
         case 4:
            return new LongValue(((NBTTagLong)var1).d());
         case 5:
            return new FloatValue(((NBTTagFloat)var1).i());
         case 6:
            return new DoubleValue(((NBTTagDouble)var1).h());
         case 7:
            return new ByteArrayValue(((NBTTagByteArray)var1).c());
         case 8:
            return new StringValue(((NBTTagString)var1).c_());
         case 9:
            NBTTagList var7 = (NBTTagList)var1;
            CollectionValue var8 = new CollectionValue(new ArrayList(var7.size()));

            for (int var9 = 0; var9 < var7.size(); var9++) {
               ValueBase var10 = this.wrapValue(var7.h(var9));
               if (var10 != null) {
                  var8.add(var10);
               }
            }

            return var8;
         case 10:
            NBTTagCompound var2 = (NBTTagCompound)var1;
            CompoundValue var3 = new CompoundValue();

            for (String var5 : var2.c()) {
               ValueBase var6 = this.wrapValue(var2.get(var5));
               if (var6 != null) {
                  var3.put(var5, var6);
               }
            }

            return var3;
         case 11:
            return new IntArrayValue(((NBTTagIntArray)var1).d());
      }
   }

   public NBTBase toNmsNbtTag(ValueBase var1) {
      switch (var1.getType()) {
         case BYTE:
            return new NBTTagByte(var1.asByte());
         case SHORT:
            return new NBTTagShort(var1.asShort());
         case INTEGER:
            return new NBTTagInt(var1.asInt());
         case LONG:
            return new NBTTagLong(var1.asLong());
         case FLOAT:
            return new NBTTagFloat(var1.asFloat());
         case DOUBLE:
            return new NBTTagDouble(var1.asDouble());
         case ARRAY_BYTE:
            return new NBTTagByteArray(var1.asByteArray());
         case STRING:
            return new NBTTagString(var1.asString());
         case BOOLEAN:
            return new NBTTagByte((byte)(var1.asBoolean() ? 1 : 0));
         case COLLECTION:
            NBTTagList var6 = new NBTTagList();

            for (ValueBase var8 : var1.asList()) {
               NBTBase var9 = this.toNmsNbtTag((ValueBase)var8);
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
         default:
            return null;
      }
   }

   @Override
   public void setArrowPickupable(Arrow var1, boolean var2) {
      EntityArrow var3 = ((CraftArrow)var1).getHandle();
      var3.fromPlayer = var2 ? PickupStatus.ALLOWED : PickupStatus.DISALLOWED;
   }

   @Nullable
   @Override
   public RectBox getBlockBoundingBox(Block var1) {
      Chunk var2 = ((CraftChunk)var1.getChunk()).getHandle();
      BlockPosition var3 = new BlockPosition(var1.getX(), var1.getY(), var1.getZ());
      IBlockData var4 = var2.getBlockData(var3);
      net.minecraft.server.v1_10_R1.Block var5 = var4.getBlock();
      if (!var5.a(var4, false)) {
         return null;
      }

      AxisAlignedBB var6 = var4.c(var2.world, var3);
      return new RectBox(var6.a, var6.b, var6.c, var6.d, var6.e, var6.f);
   }

   @Nullable
   @Override
   public CompoundBase getBlockNbt(Location var1) {
      TileEntity var2 = ((CraftWorld)var1.getWorld()).getHandle().getTileEntity(new BlockPosition(var1.getBlockX(), var1.getBlockY(), var1.getBlockZ()));
      if (var2 == null) {
         return null;
      }

      NBTTagCompound var3 = new NBTTagCompound();
      var2.save(var3);
      return (CompoundValue)this.wrapValue(var3);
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
      net.minecraft.server.v1_10_R1.Entity var5 = EntityTypes.createEntityByName(var2.getName(), var4);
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
   public Collection<Player> getPlayersTrackingChunk(World var1, int var2, int var3) {
      try {
         PlayerChunkMap var4 = ((CraftWorld)var1).getHandle().getPlayerChunkMap();
         if (var4 == null) {
            return null;
         }

         PlayerChunk var5 = var4.getChunk(var2, var3);
         if (var5 == null) {
            return null;
         }

         List<EntityPlayer> var6 = var5.c;
         ArrayList var7 = new ArrayList(var6.size());

         for (EntityPlayer var9 : new ArrayList<>(var6)) {
            var7.add(var9.getBukkitEntity());
         }

         return var7;
      } catch (Exception var10) {
         var10.printStackTrace();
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
      net.minecraft.server.v1_10_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var3 = new NBTTagCompound();
      return var2 != null ? (CompoundValue)this.wrapValue(var2.save(var3)) : null;
   }

   @Override
   public ItemStack itemFromNbt(CompoundBase var1) {
      net.minecraft.server.v1_10_R1.ItemStack var2 = net.minecraft.server.v1_10_R1.ItemStack.createStack((NBTTagCompound)this.toNmsNbtTag((ValueBase)var1));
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
      var4.set("abilities", this.toNmsNbtTag((ValueBase)var2));
      var3.abilities.b(var4);
      var3.updateAbilities();
   }

   @Override
   public String getDeathMessage(Player var1) {
      return ((CraftPlayer)var1).getHandle().combatTracker.getDeathMessage().toPlainText();
   }

   @Override
   public void simulateChestOpening(World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).d();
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

            var6.getWorld().playBlockAction(var6.getPosition(), var6.getBlock(), 1, var6.l);
            if (var6.getBlock() == Blocks.TRAPPED_CHEST) {
               int var8 = Math.max(0, Math.min(15, var6.l));
               if (var7 != var8) {
                  CraftEventFactory.callRedstoneChange(
                     var6.getWorld(), var6.getPosition().getX(), var6.getPosition().getY(), var6.getPosition().getZ(), var7, var8
                  );
               }
            }

            var6.getWorld().applyPhysics(var6.getPosition(), var6.getBlock());
            var6.getWorld().applyPhysics(var6.getPosition().down(), var6.getBlock());
         }
      }
   }

   @Override
   public void simulateChestClosing(World var1, int var2, int var3, int var4) {
      TileEntity var5 = ((CraftWorld)var1).getHandle().getTileEntity(new BlockPosition(var2, var3, var4));
      if (var5 != null) {
         if (var5 instanceof TileEntityEnderChest) {
            ((TileEntityEnderChest)var5).e();
         } else if (var5 instanceof TileEntityChest) {
            TileEntityChest var6 = (TileEntityChest)var5;
            if (var6.getBlock() instanceof BlockChest) {
               int var7 = Math.max(0, Math.min(15, var6.l));
               var6.l--;
               if (var6.getWorld() == null) {
                  return;
               }

               var6.getWorld().playBlockAction(var6.getPosition(), var6.getBlock(), 1, var6.l);
               if (var6.getBlock() == Blocks.TRAPPED_CHEST) {
                  int var8 = Math.max(0, Math.min(15, var6.l));
                  if (var7 != var8) {
                     CraftEventFactory.callRedstoneChange(
                        var6.getWorld(), var6.getPosition().getX(), var6.getPosition().getY(), var6.getPosition().getZ(), var7, var8
                     );
                  }
               }

               var6.getWorld().applyPhysics(var6.getPosition(), var6.getBlock());
               var6.getWorld().applyPhysics(var6.getPosition().down(), var6.getBlock());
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
    } catch (Throwable _st) { throw R1_10._sneakyThrow(_st); } }

   @Override
   public void playPickupAnimation(Entity var1, Entity var2, int var3) {
      EntityLiving var4 = (EntityLiving)((CraftEntity)var1).getHandle();
      var4.receive(((CraftEntity)var2).getHandle(), var3);
   }

   @Override
   public boolean isChunkSectionEmpty(World var1, int var2, int var3, int var4) {
      WorldServer var5 = ((CraftWorld)var1).getHandle();
      ChunkSection var6 = var5.getChunkAt(var2, var3).getSections()[var4];
      if (var6 == null) {
         return true;
      }

      try {
         Field var7 = ChunkSection.class.getDeclaredField("nonEmptyBlockCount");
         var7.setAccessible(true);
         return var7.getInt(var6) == 0;
      } catch (Exception var8) {
         var8.printStackTrace();
         return false;
      }
   }

   @Override
   public CompoundBase parseNbt(String var1) {
      try {
         NBTTagCompound var2 = MojangsonParser.parse(var1);
         return (CompoundBase)(var2 != null ? (CompoundBase)this.wrapValue(var2) : new CompoundValue());
      } catch (MojangsonParseException var3) {
         throw new InvalidParameterException(var3.getMessage());
      }
   }

   @Override
   public ItemStack applyItemNbt(ItemStack var1, CompoundBase var2) {
      net.minecraft.server.v1_10_R1.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      NBTTagCompound var4 = (NBTTagCompound)this.toNmsNbtTag((ValueBase)var2);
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
      net.minecraft.server.v1_10_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      return var2 != null && var2.getTag() != null ? this.formatNbtString(var2.getTag()) : null;
   }

   @Override
   public String nbtToString(CompoundBase var1) {
      NBTBase var2 = this.toNmsNbtTag((ValueBase)var1);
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

            var12.append(this.formatNbtString(var10.h(var14)));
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
      float var3 = var2.o(0.5F);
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
         && !var2.m_()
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
      net.minecraft.server.v1_10_R1.Entity var3 = ((CraftWorld)var1).getHandle().getEntity(var2);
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
      net.minecraft.server.v1_10_R1.ItemStack var2 = CraftItemStack.asNMSCopy(var1);
      Multimap var3 = var2.a(EnumItemSlot.MAINHAND);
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
         SoundEffect var3 = (SoundEffect)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "bV", new Class[0]).invoke(var2);
         return var3 == null ? null : ((MinecraftKey)SoundEffect.a.b(var3)).toString();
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
         SoundEffect var3 = (SoundEffect)ReflectionUtil.getDeclaredMethod(EntityLiving.class, "bW", new Class[0]).invoke(var2);
         return var3 == null ? null : ((MinecraftKey)SoundEffect.a.b(var3)).toString();
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   @Nullable
   @Override
   public Sound getSound(String var1) {
      var1 = Helper.get().replaceFirst(var1, "MINECRAFT:", "");

      try {
         return Sound.valueOf(var1.replace('.', '_'));
      } catch (IllegalArgumentException var3) {
         return null;
      }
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
         Iterable var6 = (Iterable)ReflectionUtil.getDeclaredField(WorldServer.class, "nextTickList").get(var5);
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

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
