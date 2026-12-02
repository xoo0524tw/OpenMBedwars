package de.marcely.bedwars.tools;

import de.marcely.bedwars.libraries.org.jetbrains.annotations.Nullable;
import lombok.Generated;

public interface Either<L, R> {
   boolean hasLeft();

   boolean hasRight();

   @Nullable
   L left();

   @Nullable
   R right();

   static <L, R> Either<L, R> left(L var0) {
      Validate.notNull(var0, "left");
      return new Either.Left<>((L)var0);
   }

   static <L, R> Either<L, R> right(R var0) {
      Validate.notNull(var0, "right");
      return new Either.Right<>((R)var0);
   }

   class Left<L, R> implements Either<L, R> {
      private final L entry;

      public Left(L var1) {
         this.entry = (L)var1;
      }

      @Override
      public boolean hasLeft() {
         return true;
      }

      @Override
      public boolean hasRight() {
         return false;
      }

      @Override
      public L left() {
         return this.entry;
      }

      @Override
      public R right() {
         return null;
      }

      @Generated
      @Override
      public String toString() {
         return "Either.Left(entry=" + this.entry + ")";
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Either.Left)) {
            return false;
         }

         Either.Left var2 = (Either.Left)var1;
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.entry;
         Object var4 = var2.entry;
         return var3 == null ? var4 == null : var3.equals(var4);
      }

      @Generated
      protected boolean canEqual(Object var1) {
         return var1 instanceof Either.Left;
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         byte var2 = 1;
         Object var3 = this.entry;
         return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      }
   }

   class Right<L, R> implements Either<L, R> {
      private final R entry;

      public Right(R var1) {
         this.entry = (R)var1;
      }

      @Override
      public boolean hasLeft() {
         return false;
      }

      @Override
      public boolean hasRight() {
         return true;
      }

      @Override
      public L left() {
         return null;
      }

      @Override
      public R right() {
         return this.entry;
      }

      @Generated
      @Override
      public String toString() {
         return "Either.Right(entry=" + this.entry + ")";
      }

      @Generated
      @Override
      public boolean equals(Object var1) {
         if (var1 == this) {
            return true;
         }

         if (!(var1 instanceof Either.Right)) {
            return false;
         }

         Either.Right var2 = (Either.Right)var1;
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.entry;
         Object var4 = var2.entry;
         return var3 == null ? var4 == null : var3.equals(var4);
      }

      @Generated
      protected boolean canEqual(Object var1) {
         return var1 instanceof Either.Right;
      }

      @Generated
      @Override
      public int hashCode() {
         byte var1 = 59;
         byte var2 = 1;
         Object var3 = this.entry;
         return var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      }
   }
}
