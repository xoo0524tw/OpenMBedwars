package de.marcely.bedwars.libraries.com.cryptomorin.xseries.base;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Contract;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.ApiStatus.Internal;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public interface XBase<XForm extends XBase<XForm, BukkitForm>, BukkitForm> {
   @NotNull
   @Contract(pure = true)
   String name();

   @Internal
   @Contract(pure = true)
   String[] getNames();

   @NotNull
   @Contract(pure = true)
   default String friendlyName() {
      return Arrays.stream(this.name().split("_")).map(var0 -> var0.charAt(0) + var0.substring(1).toLowerCase(Locale.ENGLISH)).collect(Collectors.joining(" "));
   }

   @Nullable
   @Contract(pure = true)
   BukkitForm get();

   @Contract(pure = true)
   default boolean isSupported() {
      return this.get() != null;
   }

   @NotNull
   @Contract(pure = true)
   default XForm or(XForm var1) {
      return (XForm)(this.isSupported() ? this : var1);
   }

   @Internal
   default XModuleMetadata getMetadata() {
      XRegistry var1 = XRegistry.registryOf(this.getClass());
      return var1.getOrRegisterMetadata(this, var1.getBackingField(this), false);
   }
}
