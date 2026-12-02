package de.marcely.bedwars.tools;

@FunctionalInterface
public interface ThrowingSupplier<T> {
   T get() throws Exception;
}
