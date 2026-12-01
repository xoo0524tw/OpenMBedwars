package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class ProxyStatement implements Statement {
   protected final ProxyConnection connection;
   final Statement delegate;
   private boolean isClosed;
   private ResultSet proxyResultSet;

   ProxyStatement(ProxyConnection var1, Statement var2) {
      this.connection = var1;
      this.delegate = var2;
   }

   final SQLException checkException(SQLException var1) {
      return this.connection.checkException(var1);
   }

   @Override
   public final String toString() {
      String var1 = this.delegate.toString();
      return this.getClass().getSimpleName() + '@' + System.identityHashCode(this) + " wrapping " + var1;
   }

   @Override
   public final void close() { try {
      synchronized (this) {
         if (this.isClosed) {
            return;
         }

         this.isClosed = true;
      }

      this.connection.untrackStatement(this.delegate);

      try {
         this.delegate.close();
      } catch (SQLException var3) {
         throw this.connection.checkException(var3);
      }
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public Connection getConnection() {
      return this.connection;
   }

   @Override
   public boolean execute(String var1) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.execute(var1);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, int var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.execute(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet executeQuery(String var1) { try {
      this.connection.markCommitStateDirty();
      ResultSet var2 = this.delegate.executeQuery(var1);
      return ProxyFactory.getProxyResultSet(this.connection, this, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeUpdate(var1);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public int[] executeBatch() { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeBatch();
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, int var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, int[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, String[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, int[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.execute(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, String[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.execute(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public long[] executeLargeBatch() { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeLargeBatch();
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeLargeUpdate(var1);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, int var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeLargeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, int[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeLargeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, String[] var2) { try {
      this.connection.markCommitStateDirty();
      return this.delegate.executeLargeUpdate(var1, var2);
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet getResultSet() { try {
      ResultSet var1 = this.delegate.getResultSet();
      if (var1 != null) {
         if (this.proxyResultSet == null || ((ProxyResultSet)this.proxyResultSet).delegate != var1) {
            this.proxyResultSet = ProxyFactory.getProxyResultSet(this.connection, this, var1);
         }
      } else {
         this.proxyResultSet = null;
      }

      return this.proxyResultSet;
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet getGeneratedKeys() { try {
      ResultSet var1 = this.delegate.getGeneratedKeys();
      if (this.proxyResultSet == null || ((ProxyResultSet)this.proxyResultSet).delegate != var1) {
         this.proxyResultSet = ProxyFactory.getProxyResultSet(this.connection, this, var1);
      }

      return this.proxyResultSet;
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @Override
   public final <T> T unwrap(Class<T> var1) { try {
      if (var1.isInstance(this.delegate)) {
         return (T)this.delegate;
      } else if (this.delegate != null) {
         return this.delegate.unwrap(var1);
      } else {
         throw new SQLException("Wrapped statement is not an instance of " + var1);
      }
    } catch (Throwable _st) { throw ProxyStatement._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
