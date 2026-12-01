package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class ProxyResultSet implements ResultSet {
   protected final ProxyConnection connection;
   protected final ProxyStatement statement;
   final ResultSet delegate;

   protected ProxyResultSet(ProxyConnection var1, ProxyStatement var2, ResultSet var3) {
      this.connection = var1;
      this.statement = var2;
      this.delegate = var3;
   }

   final SQLException checkException(SQLException var1) {
      return this.connection.checkException(var1);
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName() + '@' + System.identityHashCode(this) + " wrapping " + this.delegate;
   }

   @Override
   public final Statement getStatement() {
      return this.statement;
   }

   @Override
   public void updateRow() { try {
      this.connection.markCommitStateDirty();
      this.delegate.updateRow();
    } catch (Throwable _st) { throw ProxyResultSet._sneakyThrow(_st); } }

   @Override
   public void insertRow() { try {
      this.connection.markCommitStateDirty();
      this.delegate.insertRow();
    } catch (Throwable _st) { throw ProxyResultSet._sneakyThrow(_st); } }

   @Override
   public void deleteRow() { try {
      this.connection.markCommitStateDirty();
      this.delegate.deleteRow();
    } catch (Throwable _st) { throw ProxyResultSet._sneakyThrow(_st); } }

   @Override
   public final <T> T unwrap(Class<T> var1) { try {
      if (var1.isInstance(this.delegate)) {
         return (T)this.delegate;
      } else if (this.delegate != null) {
         return this.delegate.unwrap(var1);
      } else {
         throw new SQLException("Wrapped ResultSet is not an instance of " + var1);
      }
    } catch (Throwable _st) { throw ProxyResultSet._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
