package de.marcely.bedwars.hook.party;

import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.api.hook.PartiesHook.Party;
import de.marcely.bedwars.tools.Validate;
import de.simonsator.partyandfriends.spigot.api.pafplayers.PAFPlayer;
import de.simonsator.partyandfriends.spigot.api.pafplayers.PAFPlayerManager;
import de.simonsator.partyandfriends.spigot.api.party.PartyManager;
import de.simonsator.partyandfriends.spigot.api.party.PlayerParty;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.api.impl.hook.ImplPartiesHook;
import de.marcely.bedwars.hook.HookTarget;

public final class PartyAndFriendsApi extends ImplPartiesHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.PartyAndFriends_SpigotApi;
   }

   @Override
   public void onEnable(Plugin var1) {
      super.onEnable(var1);
   }

   @Override
   public void onDisable() {
      super.onDisable();
   }

   public void getMember(UUID var1, Consumer<Optional<Member>> var2) {
      Validate.notNull(var1, "playerUUID");
      Validate.notNull(var2, "callback");
      Bukkit.getScheduler().runTaskAsynchronously(MBedwars.instance, () -> {
         PartyAndFriendsApi.PafParty var2x = null;

         try {
            PAFPlayer var3 = PAFPlayerManager.getInstance().getPlayer(var1);
            PlayerParty var4 = PartyManager.getInstance().getParty(var3);
            if (var4 != null) {
               var2x = new PartyAndFriendsApi.PafParty(var4);
            }
         } finally {
            if (var2x == null) {
               var2.accept(Optional.empty());
            } else {
               var2.accept(Optional.ofNullable(var2x.getMember(var1)));
            }
         }
      });
   }

   public static final class PafMember implements Member {
      public final PartyAndFriendsApi.PafParty partyImpl;
      public final UUID uniqueId;
      public final String username;
      public final boolean leader;

      public PafMember(PAFPlayer var1, boolean var2, PartyAndFriendsApi.PafParty var3) {
         this(var1.getUniqueId(), var1.getName(), var2, var3);
      }

      public PafMember(UUID var1, String var2, boolean var3, PartyAndFriendsApi.PafParty var4) {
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

         if (!(var1 instanceof PartyAndFriendsApi.PafMember)) {
            return false;
         }

         PartyAndFriendsApi.PafMember var2 = (PartyAndFriendsApi.PafMember)var1;
         if (this.isLeader() != var2.isLeader()) {
            return false;
         }

         PartyAndFriendsApi.PafParty var3 = this.getPartyImpl();
         PartyAndFriendsApi.PafParty var4 = var2.getPartyImpl();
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
         PartyAndFriendsApi.PafParty var3 = this.getPartyImpl();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         UUID var4 = this.getUniqueId();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         String var5 = this.getUsername();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      public PartyAndFriendsApi.PafParty getPartyImpl() {
         return this.partyImpl;
      }

      @Override
      public Party getParty() {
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

   public static final class PafParty implements Party {
      public final Collection<Member> membersWithoutLeader;
      public final Collection<Member> allMembers;
      public final Member Ca;

      public PafParty(PlayerParty var1) {
         this.membersWithoutLeader = var1.getPlayers().stream().map(var1x -> new PartyAndFriendsApi.PafMember(var1x, false, this)).collect(Collectors.toList());
         if (var1.getLeader() != null) {
            this.Ca = new PartyAndFriendsApi.PafMember(var1.getLeader(), true, this);
         } else {
            this.Ca = null;
         }

         if (this.Ca != null) {
            ArrayList var2 = new ArrayList<>(this.membersWithoutLeader);
            var2.add(this.Ca);
            this.allMembers = Collections.unmodifiableCollection(var2);
         } else {
            this.allMembers = this.membersWithoutLeader;
         }
      }

      public Collection<Member> getMembers(boolean var1) {
         return var1 ? this.allMembers : this.membersWithoutLeader;
      }

      public Collection<Member> getLeaders() {
         return this.Ca != null ? Collections.singleton(this.Ca) : Collections.emptyList();
      }
   }
}
