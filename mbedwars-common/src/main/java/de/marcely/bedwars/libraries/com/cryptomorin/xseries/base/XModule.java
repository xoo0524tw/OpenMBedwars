package de.marcely.bedwars.libraries.com.cryptomorin.xseries.base;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.NotNull;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.ApiStatus.Experimental;
import de.marcely.bedwars.libraries.org.jetbrains.annotations.ApiStatus.Internal;
import java.util.Arrays;

public abstract class XModule<XForm extends XModule<XForm, BukkitForm>, BukkitForm> implements XBase<XForm, BukkitForm> {
   private final BukkitForm bukkitForm;
   private final String[] names;

   @Internal
   public XModule(BukkitForm var1, String[] var2) {
      this.bukkitForm = (BukkitForm)var1;
      this.names = var2;
   }

   @NotNull
   public final String name() {
      return this.names[0];
   }

   @Experimental
   protected void setEnumName(XRegistry<XForm, BukkitForm> var1, String var2) {
      if (this.names[0] != null) {
         throw new IllegalStateException("Enum name already set " + var2 + " -> " + Arrays.toString(this.names));
      }

      this.names[0] = var2;
      Object var3 = var1.getBukkit(this.names);
      if (this.bukkitForm != var3) {
         var1.std((XForm)this);
      }
   }

   @Internal
   public String[] getNames() {
      return this.names;
   }

   @Nullable
   public final BukkitForm get() {
      return this.bukkitForm;
   }

   @Override
   public final String toString() {
      return (this.isSupported() ? "" : "!") + this.getClass().getSimpleName() + '(' + this.name() + ')';
   }

   @Override
   public final int hashCode() {
      return super.hashCode();
   }

   @Deprecated
   @Override
   public final boolean equals(Object var1) {
      return super.equals(var1);
   }
}
