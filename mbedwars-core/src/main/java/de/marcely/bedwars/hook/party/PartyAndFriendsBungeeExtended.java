package de.marcely.bedwars.hook.party;

import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.api.hook.PartiesHook.Party;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import de.simonsator.partyandfriendsgui.api.datarequest.DataRequestPlayerInfo;
import de.simonsator.partyandfriendsgui.api.datarequest.party.PartyData;
import de.simonsator.partyandfriendsgui.api.datarequest.party.PartyDataRequestCallbackAPI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.hook.ImplPartiesHook;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.HookTarget;

public final class PartyAndFriendsBungeeExtended extends ImplPartiesHook implements Listener {
   private final Object Cb = new Object();
   private final Map<UUID, PartyAndFriendsBungeeExtended.PendingPartyLookup> Cc = new ConcurrentHashMap<>();

   @Override
   public HookTarget getTarget() {
      return HookTarget.PartyAndFriends_BungeeExtended;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
      Bukkit.getServer().getPluginManager().registerEvents(this, MBedwars.instance);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      HandlerList.unregisterAll(this);
   }

   public void getMember(UUID var1, Consumer<Optional<Member>> var2) {
      Validate.notNull(var1, "playerUUID");
      Validate.notNull(var2, "callback");
      Player var3 = Bukkit.getPlayer(var1);
      if (var3 == null) {
         var2.accept(Optional.empty());
      } else {
         PartyAndFriendsBungeeExtended.PendingPartyLookup var4 = this.Cc.computeIfAbsent(var1, var0 -> new PartyAndFriendsBungeeExtended.PendingPartyLookup());
         synchronized (var4) {
            var4.Cd.add(var2);
            if (!var4.isRequestSent()) {
               this.scheduleTimeout(var4, var3);
               if (Service.bungeecordManager.isPlayerReady(var3)) {
                  var4.Ce = this.fetchPartyData(var4, var3);
               }
            }
         }
      }
   }

   private void scheduleTimeout(PartyAndFriendsBungeeExtended.PendingPartyLookup var1, Player var2) {
      if (var1.timeoutTask == null) {
         var1.timeoutTask = Bukkit.getScheduler().runTaskLater(MBedwars.instance, () -> {
            if (var2.isOnline()) {
               Console.warnHook("PaF API seems to have a bug. Waited 5s, but didn't receive a party info response for " + var2.getName());
            }

            if (this.Cc.remove(var2.getUniqueId(), var1)) {
               synchronized (var1) {
                  if (var1.isRequestSent()) {
                     this.removeCallback(var1.Ce);
                  }

                  var1.Ce = 1;
               }

               var1.completeCallbacks(null);
            }
         }, 100L);
      }
   }

   private int fetchPartyData(PartyAndFriendsBungeeExtended.PendingPartyLookup var1, Player var2) {
      synchronized (this.Cb) {
         return PartyDataRequestCallbackAPI.getInstance().fetchPartyData(var2, (var3, var4, var5) -> {
            Member var6 = null;

            try {
               this.Cc.remove(var2.getUniqueId(), var1);
               synchronized (var1) {
                  var1.timeoutTask.cancel();
                  if (var4.DOES_EXIST) {
                     PartyAndFriendsBungeeExtended.PafBungeeParty var8 = new PartyAndFriendsBungeeExtended.PafBungeeParty(var4);
                     var6 = var8.getMember(var2.getUniqueId());
                     return;
                  }
               }
            } finally {
               var1.completeCallbacks(var6);
            }
         });
      }
   }

   private void removeCallback(int var1) {
      Map var2 = (Map)ReflectionUtil.getDeclaredFieldValue(PartyDataRequestCallbackAPI.class, "partyRunnableAssignment", PartyDataRequestCallbackAPI.getInstance());
      var2.remove(var1);
   }

   @EventHandler
   public void onPlayerRegisterChannel(PlayerRegisterChannelEvent var1) {
      if (var1.getChannel().equals("BungeeCord")) {
         Player var2 = var1.getPlayer();
         PartyAndFriendsBungeeExtended.PendingPartyLookup var3 = this.Cc.get(var2.getUniqueId());
         if (var3 != null) {
            synchronized (var3) {
               if (!var3.isRequestSent()) {
                  var3.Ce = this.fetchPartyData(var3, var2);
               }
            }
         }
      }
   }

   public static final class PendingPartyLookup {
      public final Collection<Consumer<Optional<Member>>> Cd = new ArrayList<>(4);
      public volatile int Ce = -1;
      public BukkitTask timeoutTask = null;

      private PendingPartyLookup() {
      }

      public boolean isRequestSent() {
         return this.Ce != -1;
      }

      public void completeCallbacks(@Nullable Member var1) {
         synchronized (this) {
            for (Consumer var4 : this.Cd) {
               try {
                  var4.accept(Optional.ofNullable(var1));
               } catch (Throwable var7) {
                  var7.printStackTrace();
               }
            }

            this.Cd.clear();
         }
      }
   }

   public static final class PafBungeeMember implements Member {
      public final PartyAndFriendsBungeeExtended.PafBungeeParty Cf;
      public final UUID Cg;
      public final String Ch;
      public final boolean Ci;

      public PafBungeeMember(DataRequestPlayerInfo var1, boolean var2, PartyAndFriendsBungeeExtended.PafBungeeParty var3) {
         this(var1.PLAYER_UUID, var1.PLAYER_NAME, var2, var3);
      }

      public PafBungeeMember(UUID var1, String var2, boolean var3, PartyAndFriendsBungeeExtended.PafBungeeParty var4) {
         this.Cg = var1;
         this.Ch = var2;
         this.Ci = var3;
         this.Cf = var4;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof PartyAndFriendsBungeeExtended.PafBungeeMember)) {
            return false;
         }

         PartyAndFriendsBungeeExtended.PafBungeeMember var2 = (PartyAndFriendsBungeeExtended.PafBungeeMember)var1;
         if (this.isLeader() != var2.isLeader()) {
            return false;
         }

         PartyAndFriendsBungeeExtended.PafBungeeParty var3 = this.getPartyImpl();
         PartyAndFriendsBungeeExtended.PafBungeeParty var4 = var2.getPartyImpl();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            UUID var5 = this.getUniqueId();
            UUID var6 = var2.getUniqueId();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               String var7 = this.getUsername();
               String var8 = var2.getUsername();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         int var2 = 1;
         var2 = var2 * 59 + (this.isLeader() ? 79 : 97);
         PartyAndFriendsBungeeExtended.PafBungeeParty var3 = this.getPartyImpl();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         UUID var4 = this.getUniqueId();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         String var5 = this.getUsername();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      public PartyAndFriendsBungeeExtended.PafBungeeParty getPartyImpl() {
         return this.Cf;
      }

      @Override
      public Party getParty() {
         return this.getPartyImpl();
      }

      @Generated
      public UUID getUniqueId() {
         return this.Cg;
      }

      @Generated
      public String getUsername() {
         return this.Ch;
      }

      @Generated
      public boolean isLeader() {
         return this.Ci;
      }
   }

   public static final class PafBungeeParty implements Party {
      public final Collection<Member> Cj;
      public final Collection<Member> Ck;
      public final Member Cl;

      public PafBungeeParty(PartyData var1) {
         this.Cj = var1.getPartyMembers().stream().map(var1x -> new PartyAndFriendsBungeeExtended.PafBungeeMember(var1x, false, this)).collect(Collectors.toList());
         if (var1.getPartyLeader() != null) {
            this.Cl = new PartyAndFriendsBungeeExtended.PafBungeeMember(var1.getPartyLeader(), true, this);
         } else {
            this.Cl = null;
         }

         if (this.Cl != null) {
            ArrayList var2 = new ArrayList<>(this.Cj);
            var2.add(this.Cl);
            this.Ck = Collections.unmodifiableCollection(var2);
         } else {
            this.Ck = this.Cj;
         }
      }

      public Collection<Member> getMembers(boolean var1) {
         return var1 ? this.Ck : this.Cj;
      }

      public Collection<Member> getLeaders() {
         return this.Cl != null ? Collections.singleton(this.Cl) : Collections.emptyList();
      }
   }
}
