package de.marcely.bedwars.hook.party;

import com.alessiodp.parties.api.interfaces.PartiesAPI;
import com.alessiodp.parties.api.interfaces.Party;
import com.alessiodp.parties.api.interfaces.PartyPlayer;
import com.alessiodp.parties.common.PartiesPlugin;
import com.alessiodp.parties.common.api.ApiHandler;
import com.alessiodp.parties.common.parties.PartyManager;
import com.alessiodp.parties.common.players.PlayerManager;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.hook.ImplPartiesHook;
import de.marcely.bedwars.core.Console;
import de.marcely.bedwars.util.ReflectionUtil;
import de.marcely.bedwars.hook.HookTarget;

public final class Parties extends ImplPartiesHook {
   private PlayerManager Bw;
   private PartyManager Bx;
   private final Map<UUID, Parties.PendingMemberLookup> By = new ConcurrentHashMap<>();
   private final Parties.UsernameCache Bz = new Parties.UsernameCache();

   @Override
   public HookTarget getTarget() {
      return HookTarget.Parties;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
      this.Bw = getPartiesPlugin().getPlayerManager();
      this.Bx = getPartiesPlugin().getPartyManager();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.Bz.clear();
   }

   public void getMember(UUID var1, Consumer<Optional<Member>> var2) {
      PartyPlayer var3 = this.getCachedPlayer(var1);
      if (var3 != null) {
         this.resolveMember(var3, false, var2);
      } else {
         Parties.PendingMemberLookup var4 = this.By.computeIfAbsent(var1, var1x -> new Parties.PendingMemberLookup(var1x));
         boolean var5;
         synchronized (var4) {
            var5 = var4.callbacks.isEmpty();
            var4.callbacks.add(var2);
         }

         if (var5) {
            var4.timeoutTask
               .set(
                  Bukkit.getScheduler()
                     .runTaskLater(
                        MBedwars.instance,
                        () -> {
                           if (var4.timeoutTask.getAndSet(null) != null) {
                              var4.completeCallbacks(Optional.empty());
                              Console.warnHook(
                                 "Your Parties' database seems to be overloaded. Waited 5s for party info (player "
                                    + var1
                                    + ") but Parties' API didn't respond in time"
                              );
                           }
                        },
                        100L
                     )
               );
            Bukkit.getScheduler().runTaskAsynchronously(MBedwars.instance, () -> {
               PartyPlayer var3x = getApi().getPartyPlayer(var1);
               BukkitTask var4x = var4.timeoutTask.getAndSet(null);
               if (var4x != null) {
                  var4x.cancel();
                  if (var3x == null) {
                     var4.completeCallbacks(Optional.empty());
                  } else {
                     this.resolveMember(var3x, true, var4::completeCallbacks);
                  }
               }
            });
         }
      }
   }

   private void resolveMember(PartyPlayer var1, boolean var2, Consumer<Optional<Member>> var3) {
      UUID var4 = var1.getPartyId();
      if (var4 == null) {
         var3.accept(Optional.empty());
      } else {
         this.Bz.cachePlayer(var1);
         new Parties.PartyFetchTask(var4, var2, var2x -> {
            if (!var2x.isPresent()) {
               var3.accept(Optional.empty());
            } else {
               Member var3x = var2x.get().getMember(var1.getPlayerUUID());
               var3.accept(Optional.ofNullable(var3x));
            }
         }).fetch();
      }
   }

   @Nullable
   private PartyPlayer getCachedPlayer(UUID var1) {
      return (PartyPlayer)this.Bw.getCachePlayers().get(var1);
   }

   @Nullable
   private com.alessiodp.parties.api.interfaces.Party getCachedParty(UUID var1) {
      return (com.alessiodp.parties.api.interfaces.Party)this.Bx.getCacheParties().get(var1);
   }

   private static PartiesAPI getApi() {
      return com.alessiodp.parties.api.Parties.getApi();
   }

   private static PartiesPlugin getPartiesPlugin() {
      return (PartiesPlugin)ReflectionUtil.getDeclaredFieldValue(ApiHandler.class, "plugin", getApi());
   }

   public static final class UsernameCache {
      private final Cache<UUID, String> usernameCache = CacheBuilder.newBuilder().expireAfterAccess(10L, TimeUnit.MINUTES).build();

      private UsernameCache() {
      }

      @Nullable
      public String getCachedUsername(UUID var1) {
         return (String)this.usernameCache.getIfPresent(var1);
      }

      public void cacheUsername(UUID var1, String var2) {
         this.usernameCache.put(var1, var2);
      }

      public void cachePlayer(PartyPlayer var1) {
         this.cacheUsername(var1.getPlayerUUID(), var1.getName());
      }

      public void clear() {
         this.usernameCache.invalidateAll();
         this.usernameCache.cleanUp();
      }
   }

   public final class PartyFetchTask {
      private final UUID partyId;
      private boolean async;
      private final Consumer<Optional<Parties.PartiesParty>> callback;
      private com.alessiodp.parties.api.interfaces.Party party = null;
      private final Parties.PartiesParty partyImpl = new Parties.PartiesParty();
      private final Queue<UUID> pendingMemberIds = new ArrayDeque<>();
      private final Map<UUID, Parties.PartiesMember> membersById = new HashMap<>();

      public PartyFetchTask(UUID var2, boolean var3, Consumer<Optional<Parties.PartiesParty>> var4) {
         this.partyId = var2;
         this.async = var3;
         this.callback = var4;
      }

      public void fetch() {
         this.loadParty();
      }

      private void loadParty() {
         com.alessiodp.parties.api.interfaces.Party var1 = Parties.this.getCachedParty(this.partyId);
         if (var1 != null) {
            this.party = var1;
            this.loadMembers();
         } else {
            if (this.async) {
               this.fetchPartyAsync();
            } else {
               this.async = true;
               Bukkit.getScheduler().runTaskAsynchronously(MBedwars.instance, this::fetchPartyAsync);
            }
         }
      }

      private void fetchPartyAsync() {
         this.party = Parties.getApi().getParty(this.partyId);
         if (this.party == null) {
            this.callback.accept(Optional.empty());
         } else {
            this.loadMembers();
         }
      }

      private void loadMembers() {
         for (UUID var2 : this.party.getMembers()) {
            PartyPlayer var3 = Parties.this.getCachedPlayer(var2);
            if (var3 != null) {
               this.addMember(var3);
            } else {
               String var4 = Parties.this.Bz.getCachedUsername(var2);
               if (var4 != null) {
                  this.addMember(var2, var4);
               } else {
                  this.pendingMemberIds.add(var2);
               }
            }
         }

         if (this.pendingMemberIds.isEmpty()) {
            this.complete();
         } else {
            if (this.async) {
               this.fetchMissingMembers();
            } else {
               Bukkit.getScheduler().runTaskAsynchronously(MBedwars.instance, this::fetchMissingMembers);
            }
         }
      }

      private void addMember(PartyPlayer var1) {
         this.addMember(var1.getPlayerUUID(), var1.getName());
         Parties.this.Bz.cachePlayer(var1);
      }

      private void addMember(UUID var1, String var2) {
         boolean var3 = var1.equals(this.party.getLeader());
         Parties.PartiesMember var4 = new Parties.PartiesMember(var1, var2, var3, this.partyImpl);
         if (var3) {
            this.partyImpl.leader = var4;
         } else {
            this.membersById.put(var1, var4);
         }
      }

      private void fetchMissingMembers() {
         UUID var1;
         while ((var1 = this.pendingMemberIds.poll()) != null) {
            PartyPlayer var2 = Parties.getApi().getPartyPlayer(var1);
            if (var2 != null) {
               this.addMember(var2);
            }
         }

         this.complete();
      }

      private void complete() {
         this.partyImpl.membersWithoutLeader = Collections.unmodifiableCollection(new ArrayList<>(this.membersById.values()));
         if (this.partyImpl.leader != null) {
            this.partyImpl.allMembers = new ArrayList<>(this.membersById.values());
            this.partyImpl.allMembers.add(this.partyImpl.leader);
            this.partyImpl.allMembers = Collections.unmodifiableCollection(this.partyImpl.allMembers);
         } else {
            this.partyImpl.allMembers = this.partyImpl.membersWithoutLeader;
         }

         this.callback.accept(Optional.of(this.partyImpl));
      }
   }

   public final class PendingMemberLookup {
      public final UUID playerUuid;
      public final Collection<Consumer<Optional<Member>>> callbacks = new ArrayList<>(4);
      public final AtomicReference<BukkitTask> timeoutTask = new AtomicReference<>();

      public void completeCallbacks(Optional<Member> var1) {
         Parties.this.By.remove(this.playerUuid, this);
         synchronized (this) {
            for (Consumer var4 : this.callbacks) {
               try {
                  var4.accept(var1);
               } catch (Throwable var7) {
                  var7.printStackTrace();
               }
            }

            this.callbacks.clear();
         }
      }

      @Generated
      public PendingMemberLookup(UUID var2) {
         this.playerUuid = var2;
      }
   }

   public static final class PartiesMember implements Member {
      public final Parties.PartiesParty partyImpl;
      public final UUID uniqueId;
      public final String username;
      public final boolean leader;

      public PartiesMember(UUID var1, String var2, boolean var3, Parties.PartiesParty var4) {
         this.uniqueId = var1;
         this.username = var2;
         this.leader = var3;
         this.partyImpl = var4;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Parties.PartiesMember)) {
            return false;
         }

         Parties.PartiesMember var2 = (Parties.PartiesMember)var1;
         if (this.isLeader() != var2.isLeader()) {
            return false;
         }

         Parties.PartiesParty var3 = this.getPartyImpl();
         Parties.PartiesParty var4 = var2.getPartyImpl();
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
         Parties.PartiesParty var3 = this.getPartyImpl();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         UUID var4 = this.getUniqueId();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         String var5 = this.getUsername();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      public Parties.PartiesParty getPartyImpl() {
         return this.partyImpl;
      }

      @Override
      public de.marcely.bedwars.api.hook.PartiesHook.Party getParty() {
         return this.getPartyImpl();
      }

      @Generated
      public UUID getUniqueId() {
         return this.uniqueId;
      }

      @Generated
      public String getUsername() {
         return this.username;
      }

      @Generated
      public boolean isLeader() {
         return this.leader;
      }
   }

   public static final class PartiesParty implements de.marcely.bedwars.api.hook.PartiesHook.Party {
      public Collection<Member> membersWithoutLeader;
      public Collection<Member> allMembers;
      public Member leader;

      private PartiesParty() {
      }

      public Collection<Member> getMembers(boolean var1) {
         return var1 ? this.allMembers : this.membersWithoutLeader;
      }

      public Collection<Member> getLeaders() {
         return this.leader != null ? Collections.singleton(this.leader) : Collections.emptyList();
      }
   }
}
