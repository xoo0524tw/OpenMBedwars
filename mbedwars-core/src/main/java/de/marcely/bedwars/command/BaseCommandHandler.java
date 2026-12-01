package de.marcely.bedwars.command;

import de.marcely.bedwars.api.arena.Team;
import de.marcely.bedwars.api.command.CommandHandler;
import de.marcely.bedwars.api.command.SubCommand;
import de.marcely.bedwars.api.remote.RemoteAPI;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import de.marcely.bedwars.MBedwars;
import de.marcely.bedwars.config.BackupFile;
import de.marcely.bedwars.core.Registry;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.util.StringUtil;

public abstract class BaseCommandHandler implements CommandHandler {
   public Plugin getPlugin() {
      return MBedwars.instance;
   }

   public void onRegister(SubCommand var1) {
   }

   public List<String> completeArenas() {
      return this.completeArenas(false);
   }

   public List<String> completeArenas(boolean var1) {
      return this.completeArenas(var1, "");
   }

   public List<String> completeArenas(String var1) {
      return this.completeArenas(false, var1);
   }

   public List<String> completeArenas(boolean var1, String var2) {
      String var3 = var2.toLowerCase();
      return !var1 && !(this instanceof BaseCommandHandlerWrappedSender)
         ? RemoteAPI.get().getArenas().stream().map(var0 -> var0.getName()).filter(var1x -> var1x.toLowerCase().startsWith(var3)).collect(Collectors.toList())
         : RemoteAPI.get().getArenas().stream().map(var0 -> var0.getName()).filter(var1x -> var1x.toLowerCase().startsWith(var3)).collect(Collectors.toList());
   }

   public List<String> completeArenasOrWildcard() {
      return this.completeArenasOrWildcard("");
   }

   public List<String> completeArenasOrWildcard(String var1) {
      ArrayList var2 = new ArrayList(Service.arenasContainer.getAll().size() + 1);
      if ("*".startsWith(var1)) {
         var2.add("*");
      }

      var2.addAll(this.completeArenas(var1));
      return var2;
   }

   public List<String> completePlayers() {
      return this.completePlayers(false, "");
   }

   public List<String> completePlayers(String var1) {
      return this.completePlayers(false, var1);
   }

   public List<String> completePlayers(boolean var1) {
      return this.completePlayers(var1, "");
   }

   public List<String> completePlayers(boolean var1, String var2) {
      String var3 = var2.toLowerCase();
      return var1
         ? RemoteAPI.get()
            .getOnlinePlayers()
            .stream()
            .map(var0 -> var0.getName())
            .filter(var1x -> var1x.toLowerCase().startsWith(var3))
            .collect(Collectors.toList())
         : Bukkit.getOnlinePlayers().stream().map(var0 -> var0.getName()).filter(var1x -> var1x.toLowerCase().startsWith(var3)).collect(Collectors.toList());
   }

   public List<String> completeDropTypes() {
      return new ArrayList<>(Registry.DROP_TYPE.getKeys());
   }

   public List<String> completeDropTypes(String var1) {
      String var2 = var1.toLowerCase();
      return Registry.DROP_TYPE.getKeys().stream().filter(var1x -> var1x.toLowerCase().startsWith(var2)).collect(Collectors.toList());
   }

   public List<String> completeTeams(@Nullable CommandSender var1) {
      return Arrays.stream(Team.VALUES).map(var1x -> var1x.getDisplayName(var1)).collect(Collectors.toList());
   }

   public List<String> completeTeams(@Nullable CommandSender var1, String var2, int var3) {
      String var4 = var2.toLowerCase();
      return Arrays.stream(Team.VALUES)
         .map(var1x -> var1x.getDisplayName(var1))
         .filter(var1x -> var1x.toLowerCase().startsWith(var4))
         .map(var1x -> StringUtil.split(var1x, ' ')[var3])
         .collect(Collectors.toList());
   }

   public List<String> completeBackups() {
      return Arrays.stream(BackupFile.getAll()).map(var0 -> var0.getName()).collect(Collectors.toList());
   }

   public List<String> completeBackups(String var1) {
      String var2 = var1.toLowerCase();
      return Arrays.stream(BackupFile.getAll())
         .filter(var1x -> var1x.getName().toLowerCase().startsWith(var2))
         .map(var0 -> var0.getName())
         .collect(Collectors.toList());
   }

   public List<String> completeOptions(String var1, String... var2) {
      String var3 = var1.toLowerCase();
      return Arrays.stream(var2).filter(var1x -> var1x.toLowerCase().startsWith(var3)).collect(Collectors.toList());
   }

   public List<String> completeWorlds() {
      return this.completeWorlds("");
   }

   public List<String> completeWorlds(String var1) {
      String var2 = var1.toLowerCase();
      return Bukkit.getWorlds()
         .stream()
         .filter(var1x -> var1x.getName().toLowerCase().startsWith(var2))
         .map(var0 -> var0.getName())
         .collect(Collectors.toList());
   }

   public List<String> completeArenasGuiLayouts() {
      return this.completeArenasGuiLayouts("");
   }

   public List<String> completeArenasGuiLayouts(String var1) {
      String var2 = var1.toLowerCase();
      return Registry.BEDWARS_ADDON
         .getValues()
         .stream()
         .filter(var1x -> var1x.getName().toLowerCase().startsWith(var2))
         .map(var0 -> var0.getName())
         .collect(Collectors.toList());
   }

   public List<String> completeArenaPickerVariables() {
      return this.completeArenaPickerVariables("");
   }

   public List<String> completeArenaPickerVariables(String var1) {
      String var2 = var1.toLowerCase();
      return Registry.ARENAS_GUI_LAYOUT
         .getValues()
         .stream()
         .filter(var1x -> var1x.getName().toLowerCase().startsWith(var2))
         .map(var0 -> var0.getName())
         .collect(Collectors.toList());
   }

   public List<String> completeIntRange(int var1, int var2) {
      return this.completeIntRange("", var1, var2);
   }

   public List<String> completeIntRange(String var1, int var2, int var3) {
      ArrayList var4 = new ArrayList(var3 - var2);

      for (int var5 = var2; var5 <= var3; var5++) {
         if (("" + var5).startsWith(var1)) {
            var4.add("" + var5);
         }
      }

      return var4;
   }
}
