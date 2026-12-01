package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import de.marcely.bedwars.libraries.com.zaxxer.hikari.SQLExceptionOverride;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.util.ClockSource;
import de.marcely.bedwars.libraries.com.zaxxer.hikari.util.FastList;
import de.marcely.bedwars.libraries.org.slf4j.Logger;
import de.marcely.bedwars.libraries.org.slf4j.LoggerFactory;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executor;

public abstract class ProxyConnection implements Connection {
   static final int DIRTY_BIT_READONLY = 1;
   static final int DIRTY_BIT_AUTOCOMMIT = 2;
   static final int DIRTY_BIT_ISOLATION = 4;
   static final int DIRTY_BIT_CATALOG = 8;
   static final int DIRTY_BIT_NETTIMEOUT = 16;
   static final int DIRTY_BIT_SCHEMA = 32;
   private static final Logger LOGGER = LoggerFactory.getLogger(ProxyConnection.class);
   private static final Set<String> ERROR_STATES = new HashSet<>();
   private static final Set<Integer> ERROR_CODES = new HashSet<>();
   protected Connection delegate;
   private final PoolEntry poolEntry;
   private final ProxyLeakTask leakTask;
   private final FastList<Statement> openStatements;
   private int dirtyBits;
   private long lastAccess;
   private boolean isCommitStateDirty;
   private boolean isReadOnly;
   private boolean isAutoCommit;
   private int networkTimeout;
   private int transactionIsolation;
   private String dbcatalog;
   private String dbschema;

   protected ProxyConnection(PoolEntry var1, Connection var2, FastList<Statement> var3, ProxyLeakTask var4, long var5, boolean var7, boolean var8) {
      this.poolEntry = var1;
      this.delegate = var2;
      this.openStatements = var3;
      this.leakTask = var4;
      this.lastAccess = var5;
      this.isReadOnly = var7;
      this.isAutoCommit = var8;
   }

   @Override
   public final String toString() {
      return this.getClass().getSimpleName() + '@' + System.identityHashCode(this) + " wrapping " + this.delegate;
   }

   final boolean getAutoCommitState() {
      return this.isAutoCommit;
   }

   final String getCatalogState() {
      return this.dbcatalog;
   }

   final String getSchemaState() {
      return this.dbschema;
   }

   final int getTransactionIsolationState() {
      return this.transactionIsolation;
   }

   final boolean getReadOnlyState() {
      return this.isReadOnly;
   }

   final int getNetworkTimeoutState() {
      return this.networkTimeout;
   }

   final PoolEntry getPoolEntry() {
      return this.poolEntry;
   }

   final SQLException checkException(SQLException var1) {
      boolean var2 = false;
      SQLException var3 = var1;
      SQLExceptionOverride var4 = this.poolEntry.getPoolBase().exceptionOverride;

      for (int var5 = 0; this.delegate != ProxyConnection.ClosedConnection.CLOSED_CONNECTION && var3 != null && var5 < 10; var5++) {
         String var6 = var3.getSQLState();
         if (var6 != null && var6.startsWith("08")
            || var3 instanceof SQLTimeoutException
            || ERROR_STATES.contains(var6)
            || ERROR_CODES.contains(var3.getErrorCode())) {
            if (var4 == null || var4.adjudicate(var3) != SQLExceptionOverride.Override.DO_NOT_EVICT) {
               var2 = true;
            }
            break;
         }

         var3 = var3.getNextException();
      }

      if (var2) {
         SQLException var7 = var3 != null ? var3 : var1;
         LOGGER.warn(
            "{} - Connection {} marked as broken because of SQLSTATE({}), ErrorCode({})",
            new Object[]{this.poolEntry.getPoolName(), this.delegate, var7.getSQLState(), var7.getErrorCode(), var7}
         );
         this.leakTask.cancel();
         this.poolEntry.evict("(connection is broken)");
         this.delegate = ProxyConnection.ClosedConnection.CLOSED_CONNECTION;
      }

      return var1;
   }

   final synchronized void untrackStatement(Statement var1) {
      this.openStatements.remove(var1);
   }

   final void markCommitStateDirty() {
      if (this.isAutoCommit) {
         this.lastAccess = ClockSource.currentTime();
      } else {
         this.isCommitStateDirty = true;
      }
   }

   void cancelLeakTask() {
      this.leakTask.cancel();
   }

   private synchronized <T extends Statement> T trackStatement(T var1) {
      this.openStatements.add(var1);
      return (T)var1;
   }

   private synchronized void closeStatements() {
      int var1 = this.openStatements.size();
      if (var1 > 0) {
         for (int var2 = 0; var2 < var1 && this.delegate != ProxyConnection.ClosedConnection.CLOSED_CONNECTION; var2++) {
            try {
               Statement var3 = (Statement)this.openStatements.get(var2);
               if (var3 != null) {
                  var3.close();
               }
            } catch (SQLException var4) {
               LOGGER.warn(
                  "{} - Connection {} marked as broken because of an exception closing open statements during Connection.close()",
                  this.poolEntry.getPoolName(),
                  this.delegate
               );
               this.leakTask.cancel();
               this.poolEntry.evict("(exception closing Statements during Connection.close())");
               this.delegate = ProxyConnection.ClosedConnection.CLOSED_CONNECTION;
            }
         }

         this.openStatements.clear();
      }
   }

   @Override
   public final void close() { try {
      this.closeStatements();
      if (this.delegate != ProxyConnection.ClosedConnection.CLOSED_CONNECTION) {
         this.leakTask.cancel();

         try {
            if (this.isCommitStateDirty && !this.isAutoCommit) {
               this.delegate.rollback();
               this.lastAccess = ClockSource.currentTime();
               LOGGER.debug("{} - Executed rollback on connection {} due to dirty commit state on close().", this.poolEntry.getPoolName(), this.delegate);
            }

            if (this.dirtyBits != 0) {
               this.poolEntry.resetConnectionState(this, this.dirtyBits);
               this.lastAccess = ClockSource.currentTime();
            }

            this.delegate.clearWarnings();
         } catch (SQLException var5) {
            if (!this.poolEntry.isMarkedEvicted()) {
               throw this.checkException(var5);
            }
         } finally {
            this.delegate = ProxyConnection.ClosedConnection.CLOSED_CONNECTION;
            this.poolEntry.recycle(this.lastAccess);
         }
      }
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public boolean isClosed() {
      return this.delegate == ProxyConnection.ClosedConnection.CLOSED_CONNECTION;
   }

   @Override
   public Statement createStatement() { try {
      return ProxyFactory.getProxyStatement(this, this.trackStatement(this.delegate.createStatement()));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public Statement createStatement(int var1, int var2) { try {
      return ProxyFactory.getProxyStatement(this, this.trackStatement(this.delegate.createStatement(var1, var2)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public Statement createStatement(int var1, int var2, int var3) { try {
      return ProxyFactory.getProxyStatement(this, this.trackStatement(this.delegate.createStatement(var1, var2, var3)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1) { try {
      return ProxyFactory.getProxyCallableStatement(this, this.trackStatement(this.delegate.prepareCall(var1)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1, int var2, int var3) { try {
      return ProxyFactory.getProxyCallableStatement(this, this.trackStatement(this.delegate.prepareCall(var1, var2, var3)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1, int var2, int var3, int var4) { try {
      return ProxyFactory.getProxyCallableStatement(this, this.trackStatement(this.delegate.prepareCall(var1, var2, var3, var4)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1, var2)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2, int var3) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1, var2, var3)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2, int var3, int var4) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1, var2, var3, var4)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int[] var2) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1, var2)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, String[] var2) { try {
      return ProxyFactory.getProxyPreparedStatement(this, this.trackStatement(this.delegate.prepareStatement(var1, var2)));
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public DatabaseMetaData getMetaData() { try {
      this.markCommitStateDirty();
      return ProxyFactory.getProxyDatabaseMetaData(this, this.delegate.getMetaData());
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void commit() { try {
      this.delegate.commit();
      this.isCommitStateDirty = false;
      this.lastAccess = ClockSource.currentTime();
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void rollback() { try {
      this.delegate.rollback();
      this.isCommitStateDirty = false;
      this.lastAccess = ClockSource.currentTime();
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void rollback(Savepoint var1) { try {
      this.delegate.rollback(var1);
      this.isCommitStateDirty = false;
      this.lastAccess = ClockSource.currentTime();
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setAutoCommit(boolean var1) { try {
      this.delegate.setAutoCommit(var1);
      this.isAutoCommit = var1;
      this.dirtyBits |= 2;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setReadOnly(boolean var1) { try {
      this.delegate.setReadOnly(var1);
      this.isReadOnly = var1;
      this.isCommitStateDirty = false;
      this.dirtyBits |= 1;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setTransactionIsolation(int var1) { try {
      this.delegate.setTransactionIsolation(var1);
      this.transactionIsolation = var1;
      this.dirtyBits |= 4;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setCatalog(String var1) { try {
      this.delegate.setCatalog(var1);
      this.dbcatalog = var1;
      this.dirtyBits |= 8;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setNetworkTimeout(Executor var1, int var2) { try {
      this.delegate.setNetworkTimeout(var1, var2);
      this.networkTimeout = var2;
      this.dirtyBits |= 16;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setSchema(String var1) { try {
      this.delegate.setSchema(var1);
      this.dbschema = var1;
      this.dirtyBits |= 32;
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public final boolean isWrapperFor(Class<?> var1) { try {
      return var1.isInstance(this.delegate) || this.delegate != null && this.delegate.isWrapperFor(var1);
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   @Override
   public final <T> T unwrap(Class<T> var1) { try {
      if (var1.isInstance(this.delegate)) {
         return (T)this.delegate;
      } else if (this.delegate != null) {
         return this.delegate.unwrap(var1);
      } else {
         throw new SQLException("Wrapped connection is not an instance of " + var1);
      }
    } catch (Throwable _st) { throw ProxyConnection._sneakyThrow(_st); } }

   static {
      ERROR_STATES.add("0A000");
      ERROR_STATES.add("57P01");
      ERROR_STATES.add("57P02");
      ERROR_STATES.add("57P03");
      ERROR_STATES.add("01002");
      ERROR_STATES.add("JZ0C0");
      ERROR_STATES.add("JZ0C1");
      ERROR_CODES.add(500150);
      ERROR_CODES.add(2399);
   }

   static final class ClosedConnection {
      static final Connection CLOSED_CONNECTION = getClosedConnection();

      private ClosedConnection() {
      }

      private static Connection getClosedConnection() {
         InvocationHandler var0 = (var0x, var1, var2) -> {
            String var3 = var1.getName();
            if ("isClosed".equals(var3)) {
               return Boolean.TRUE;
            } else if ("isValid".equals(var3)) {
               return Boolean.FALSE;
            } else if ("abort".equals(var3)) {
               return void.class;
            } else if ("close".equals(var3)) {
               return void.class;
            } else if ("toString".equals(var3)) {
               return ProxyConnection.ClosedConnection.class.getCanonicalName();
            } else {
               throw new SQLException("Connection is closed");
            }
         };
         return (Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(), new Class[]{Connection.class}, var0);
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
