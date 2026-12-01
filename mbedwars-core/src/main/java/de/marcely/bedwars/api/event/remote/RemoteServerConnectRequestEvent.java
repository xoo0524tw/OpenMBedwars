package de.marcely.bedwars.api.event.remote;

import lombok.Generated;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RemoteServerConnectRequestEvent extends Event implements Cancellable {
   private static final HandlerList HANDLERS = new HandlerList();
   private final String bungeeChannelName;
   private final boolean isHub;
   private final int playersCount;
   private final int maxPlayersCount;
   private final int bedwarsAPIVersion;
   private final String bedwarsPluginVersion;
   private final String addonPluginVersion;
   private boolean cancelled = false;

   public RemoteServerConnectRequestEvent(String var1, boolean var2, int var3, int var4, int var5, String var6, String var7) {
      super(true);
      this.bungeeChannelName = var1;
      this.isHub = var2;
      this.playersCount = var3;
      this.maxPlayersCount = var4;
      this.bedwarsAPIVersion = var5;
      this.bedwarsPluginVersion = var6;
      this.addonPluginVersion = var7;
   }

   public String getBungeeChannelName() {
      return this.bungeeChannelName;
   }

   public boolean isHub() {
      return this.isHub;
   }

   public int getPlayersCount() {
      return this.playersCount;
   }

   public int getMaxPlayersCount() {
      return this.maxPlayersCount;
   }

   public int getBedwarsAPIVersion() {
      return this.bedwarsAPIVersion;
   }

   public String getBedwarsPluginVersion() {
      return this.bedwarsPluginVersion;
   }

   public String getAddonPluginVersion() {
      return this.addonPluginVersion;
   }

   public HandlerList getHandlers() {
      return HANDLERS;
   }

   public static HandlerList getHandlerList() {
      return HANDLERS;
   }

   @Generated
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Generated
   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }
}
