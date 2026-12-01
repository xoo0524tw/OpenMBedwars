package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.sql.Wrapper;

public final class HikariProxyStatement extends ProxyStatement implements AutoCloseable, Statement, Wrapper {
   @Override
   public boolean isWrapperFor(Class var1) { try {
      try {
         return super.delegate.isWrapperFor(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet executeQuery(String var1) { try {
      try { if (false) throw (SQLException)null;
         return super.executeQuery(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1) { try {
      try { if (false) throw (SQLException)null;
         return super.executeUpdate(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getMaxFieldSize() { try {
      try {
         return super.delegate.getMaxFieldSize();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setMaxFieldSize(int var1) { try {
      try {
         super.delegate.setMaxFieldSize(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getMaxRows() { try {
      try {
         return super.delegate.getMaxRows();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setMaxRows(int var1) { try {
      try {
         super.delegate.setMaxRows(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setEscapeProcessing(boolean var1) { try {
      try {
         super.delegate.setEscapeProcessing(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getQueryTimeout() { try {
      try {
         return super.delegate.getQueryTimeout();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setQueryTimeout(int var1) { try {
      try {
         super.delegate.setQueryTimeout(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void cancel() { try {
      try {
         super.delegate.cancel();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public SQLWarning getWarnings() { try {
      try {
         return super.delegate.getWarnings();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void clearWarnings() { try {
      try {
         super.delegate.clearWarnings();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setCursorName(String var1) { try {
      try {
         super.delegate.setCursorName(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1) { try {
      try { if (false) throw (SQLException)null;
         return super.execute(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet getResultSet() { try {
      try { if (false) throw (SQLException)null;
         return super.getResultSet();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getUpdateCount() { try {
      try {
         return super.delegate.getUpdateCount();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean getMoreResults() { try {
      try {
         return super.delegate.getMoreResults();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setFetchDirection(int var1) { try {
      try {
         super.delegate.setFetchDirection(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getFetchDirection() { try {
      try {
         return super.delegate.getFetchDirection();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setFetchSize(int var1) { try {
      try {
         super.delegate.setFetchSize(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getFetchSize() { try {
      try {
         return super.delegate.getFetchSize();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getResultSetConcurrency() { try {
      try {
         return super.delegate.getResultSetConcurrency();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getResultSetType() { try {
      try {
         return super.delegate.getResultSetType();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void addBatch(String var1) { try {
      try {
         super.delegate.addBatch(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void clearBatch() { try {
      try {
         super.delegate.clearBatch();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int[] executeBatch() { try {
      try { if (false) throw (SQLException)null;
         return super.executeBatch();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public Connection getConnection() { try {
      try { if (false) throw (SQLException)null;
         return super.getConnection();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean getMoreResults(int var1) { try {
      try {
         return super.delegate.getMoreResults(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet getGeneratedKeys() { try {
      try { if (false) throw (SQLException)null;
         return super.getGeneratedKeys();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, int var2) { try {
      try { if (false) throw (SQLException)null;
         return super.executeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, int[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.executeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate(String var1, String[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.executeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, int var2) { try {
      try { if (false) throw (SQLException)null;
         return super.execute(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, int[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.execute(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean execute(String var1, String[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.execute(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public int getResultSetHoldability() { try {
      try {
         return super.delegate.getResultSetHoldability();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean isClosed() { try {
      try {
         return super.delegate.isClosed();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setPoolable(boolean var1) { try {
      try {
         super.delegate.setPoolable(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean isPoolable() { try {
      try {
         return super.delegate.isPoolable();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void closeOnCompletion() { try {
      try {
         super.delegate.closeOnCompletion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public boolean isCloseOnCompletion() { try {
      try {
         return super.delegate.isCloseOnCompletion();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long getLargeUpdateCount() { try {
      try {
         return super.delegate.getLargeUpdateCount();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public void setLargeMaxRows(long var1) { try {
      try {
         super.delegate.setLargeMaxRows(var1);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long getLargeMaxRows() { try {
      try {
         return super.delegate.getLargeMaxRows();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long[] executeLargeBatch() { try {
      try {
         return super.delegate.executeLargeBatch();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1) { try {
      try {
         return super.delegate.executeLargeUpdate(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, int var2) { try {
      try {
         return super.delegate.executeLargeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, int[] var2) { try {
      try {
         return super.delegate.executeLargeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate(String var1, String[] var2) { try {
      try {
         return super.delegate.executeLargeUpdate(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyStatement._sneakyThrow(_st); } }

   HikariProxyStatement(ProxyConnection var1, Statement var2) {
      super(var1, var2);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
