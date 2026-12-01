package de.marcely.bedwars.api.impl;

import de.marcely.bedwars.api.message.DefaultMessageMappings;
import de.marcely.bedwars.api.message.MessageAPI;
import de.marcely.bedwars.api.message.MessageProcessor;
import de.marcely.bedwars.api.message.PlayerLocaleFetcher;
import de.marcely.bedwars.tools.Validate;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import lombok.Generated;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.message.DefaultMessageProcessor;
import de.marcely.bedwars.message.DefaultPlayerLocaleFetcher;
import de.marcely.bedwars.message.Messages;
import de.marcely.bedwars.util.Util;

public final class ImplMessageAPI implements MessageAPI {
   private final MessageProcessor Eu = new DefaultMessageProcessor();
   private MessageProcessor Ev = this.Eu;
   private Runnable Ew;
   private final PlayerLocaleFetcher Ex = new DefaultPlayerLocaleFetcher();
   private PlayerLocaleFetcher Ey = this.Ex;
   private Runnable Ez;

   public void setProcessor(MessageProcessor var1) {
      Validate.notNull(var1, "processor");
      if (!this.Ev.isDefault()) {
         Util.unregisterDisableHook(this.Ev.getPlugin(), this.Ew);
      }

      if (!var1.isDefault()) {
         this.Ew = () -> this.setProcessor(this.getDefaultProcessor());
         Util.registerDisableHook(var1.getPlugin(), this.Ew);
      }

      this.Ev = var1;
   }

   public void setLocaleFetcher(PlayerLocaleFetcher var1) {
      Validate.notNull(var1, "fetcher");
      if (!this.Ey.isDefault()) {
         Util.unregisterDisableHook(this.Ey.getPlugin(), this.Ez);
      }

      if (!var1.isDefault()) {
         this.Ez = () -> this.setLocaleFetcher(this.getDefaultLocaleFetcher());
         Util.registerDisableHook(var1.getPlugin(), this.Ez);
      }

      this.Ey = var1;
   }

   public Set<String> getStoredLocales() {
      return Collections.unmodifiableSet(Messages.getLocalesPack().getContainers().keySet());
   }

   public boolean registerDefaultMappings(DefaultMessageMappings var1) {
      Validate.notNull(var1, "mappings");
      if (Registry.DEFAULT_MESSAGE_MAPPINGS.containsKey(var1)) {
         return false;
      }

      Runnable var2 = () -> this.unregisterDefaultMappings(var1);
      Registry.DEFAULT_MESSAGE_MAPPINGS.put(var1, var2);
      Util.registerDisableHook(var1.getPlugin(), var2);
      return true;
   }

   public boolean unregisterDefaultMappings(DefaultMessageMappings var1) {
      Validate.notNull(var1, "mappings");
      Optional var2 = Registry.DEFAULT_MESSAGE_MAPPINGS.remove(var1);
      if (!var2.isPresent()) {
         return false;
      }

      Util.unregisterDisableHook(var1.getPlugin(), (Runnable)var2.get());
      return true;
   }

   public Collection<DefaultMessageMappings> getDefaultMappings() {
      return Collections.unmodifiableCollection(Registry.DEFAULT_MESSAGE_MAPPINGS.getKeys());
   }

   @Generated
   public MessageProcessor getDefaultProcessor() {
      return this.Eu;
   }

   @Generated
   public MessageProcessor getProcessor() {
      return this.Ev;
   }

   @Generated
   public PlayerLocaleFetcher getDefaultLocaleFetcher() {
      return this.Ex;
   }

   @Generated
   public PlayerLocaleFetcher getLocaleFetcher() {
      return this.Ey;
   }
}
