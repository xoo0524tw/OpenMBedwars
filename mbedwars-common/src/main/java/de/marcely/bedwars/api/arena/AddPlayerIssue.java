package de.marcely.bedwars.api.arena;

import com.google.common.collect.ImmutableMap;
import de.marcely.bedwars.api.message.Message;
import de.marcely.bedwars.api.remote.RemoteArena;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.tools.Validate;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class AddPlayerIssue {
   public static final AddPlayerIssue FULL = constructByKey("bedwars:full", "JoinMessage_full");
   public static final AddPlayerIssue ALREADY_INSIDE = constructByKey("bedwars:already_inside", "JoinMessage_alreadyInside");
   public static final AddPlayerIssue VOTING_PARTICIPATING = constructByKey("bedwars:voting_participating", "Arena_JoinIssue_VotingParticipating");
   public static final AddPlayerIssue NOT_BETA_USER = constructByKey("bedwars:not_beta_user", "Only_BetaMember");
   public static final AddPlayerIssue LEFT_SERVER = constructByKey("bedwars:left_server", null);
   public static final AddPlayerIssue BROKEN_LOBBY = constructByKey("bedwars:broken_lobby", null);
   private static final Map<String, AddPlayerIssue> defaults = constructDefaultsMap();
   private final String id;
   private final Message hintMessage;

   private AddPlayerIssue(String var1, @Nullable Message var2) {
      Validate.notNull(var1, "id");
      this.id = var1;
      this.hintMessage = var2 != null ? var2.cloneNonUpcyable() : null;
   }

   public String getId() {
      return this.id;
   }

   public Message getUnformattedHintMessage() {
      return this.hintMessage;
   }

   @Nullable
   public Message getHintMessage(Arena var1) {
      Validate.notNull(var1, "arena");
      return this.getHintMessage(var1.asRemote());
   }

   @Nullable
   public Message getHintMessage(RemoteArena var1) {
      Validate.notNull(var1, "arena");
      return this.hintMessage == null ? null : this.hintMessage.clone().placeholder("arena", var1.getDisplayName());
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else {
         return !(var1 instanceof AddPlayerIssue) ? false : ((AddPlayerIssue)var1).id.equals(this.id);
      }
   }

   @Override
   public int hashCode() {
      return this.id.hashCode();
   }

   public static AddPlayerIssue construct(String var0, @Nullable String var1) {
      return construct(var0, var1 != null ? Message.build(var1) : null);
   }

   public static AddPlayerIssue construct(String var0, @Nullable Message var1) {
      AddPlayerIssue var2 = defaults.get(var0);
      return var2 != null ? var2 : new AddPlayerIssue(var0, var1 != null ? var1 : null);
   }

   private static AddPlayerIssue constructByKey(String var0, @Nullable String var1) {
      return new AddPlayerIssue(var0, var1 != null ? Message.buildByKey(var1) : null);
   }

   public static Collection<AddPlayerIssue> getDefaults() {
      return defaults.values();
   }

   private static Map<String, AddPlayerIssue> constructDefaultsMap() {
      HashMap var0 = new HashMap();

      try {
         for (Field var4 : AddPlayerIssue.class.getFields()) {
            if (Modifier.isStatic(var4.getModifiers()) && var4.getType() == AddPlayerIssue.class) {
               AddPlayerIssue var5 = (AddPlayerIssue)var4.get(null);
               var0.put(var5.id, var5);
            }
         }
      } catch (Exception var6) {
         throw new RuntimeException(var6);
      }

      return ImmutableMap.copyOf(var0);
   }
}
