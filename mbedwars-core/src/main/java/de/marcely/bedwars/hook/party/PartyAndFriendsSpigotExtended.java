package de.marcely.bedwars.hook.party;

import de.marcely.bedwars.api.hook.PartiesHook.Member;
import de.marcely.bedwars.api.hook.PartiesHook.Party;
import de.marcely.bedwars.tools.Validate;
import de.simonsator.partyandfriends.api.pafplayers.OnlinePAFPlayer;
import de.simonsator.partyandfriends.api.party.PartyManager;
import de.simonsator.partyandfriends.api.party.PlayerParty;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.Generated;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.api.impl.hook.ImplPartiesHook;
import de.marcely.bedwars.hook.HookTarget;

public final class PartyAndFriendsSpigotExtended extends ImplPartiesHook {
   @Override
   public HookTarget getTarget() {
      return HookTarget.PartyAndFriends_SpigotExtended;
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
      PartyAndFriendsSpigotExtended.PafSpigotParty var3 = null;

      try {
         PlayerParty var4 = PartyManager.getInstance().getParty(var1);
         if (var4 != null) {
            var3 = new PartyAndFriendsSpigotExtended.PafSpigotParty(var4);
         }
      } finally {
         if (var3 == null) {
            var2.accept(Optional.empty());
         } else {
            var2.accept(Optional.ofNullable(var3.getMember(var1)));
         }
      }
   }

   public static final class PafSpigotMember implements Member {
      public final PartyAndFriendsSpigotExtended.PafSpigotParty Cm;
      public final UUID Cn;
      public final String Co;
      public final boolean Cp;

      public PafSpigotMember(OnlinePAFPlayer var1, boolean var2, PartyAndFriendsSpigotExtended.PafSpigotParty var3) {
         this(var1.getUniqueId(), var1.getName(), var2, var3);
      }

      public PafSpigotMember(UUID var1, String var2, boolean var3, PartyAndFriendsSpigotExtended.PafSpigotParty var4) {
         this.Cn = var1;
         this.Co = var2;
         this.Cp = var3;
         this.Cm = var4;
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof PartyAndFriendsSpigotExtended.PafSpigotMember)) {
            return false;
         }

         PartyAndFriendsSpigotExtended.PafSpigotMember var2 = (PartyAndFriendsSpigotExtended.PafSpigotMember)var1;
         if (this.isLeader() != var2.isLeader()) {
            return false;
         }

         PartyAndFriendsSpigotExtended.PafSpigotParty var3 = this.getPartyImpl();
         PartyAndFriendsSpigotExtended.PafSpigotParty var4 = var2.getPartyImpl();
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
         PartyAndFriendsSpigotExtended.PafSpigotParty var3 = this.getPartyImpl();
         var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
         UUID var4 = this.getUniqueId();
         var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
         String var5 = this.getUsername();
         return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      }

      @Generated
      public PartyAndFriendsSpigotExtended.PafSpigotParty getPartyImpl() {
         return this.Cm;
      }

      @Override
      public Party getParty() {
         return this.getPartyImpl();
      }

      @Generated
      public UUID getUniqueId() {
         return this.Cn;
      }

      @Generated
      public String getUsername() {
         return this.Co;
      }

      @Generated
      public boolean isLeader() {
         return this.Cp;
      }
   }

   public static final class PafSpigotParty implements Party {
      public final Collection<Member> Cq;
      public final Collection<Member> Cr;
      public final Member Cs;

      public PafSpigotParty(PlayerParty var1) {
         this.Cq = var1.getPlayers().stream().map(var1x -> new PartyAndFriendsSpigotExtended.PafSpigotMember(var1x, false, this)).collect(Collectors.toList());
         if (var1.getLeader() != null) {
            this.Cs = new PartyAndFriendsSpigotExtended.PafSpigotMember(var1.getLeader(), true, this);
         } else {
            this.Cs = null;
         }

         if (this.Cs != null) {
            ArrayList var2 = new ArrayList<>(this.Cq);
            var2.add(this.Cs);
            this.Cr = Collections.unmodifiableCollection(var2);
         } else {
            this.Cr = this.Cq;
         }
      }

      public Collection<Member> getMembers(boolean var1) {
         return var1 ? this.Cr : this.Cq;
      }

      public Collection<Member> getLeaders() {
         return this.Cs != null ? Collections.singleton(this.Cs) : Collections.emptyList();
      }
   }
}
