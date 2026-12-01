package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import de.marcely.bedwars.libraries.com.zaxxer.hikari.util.FastList;
import java.sql.Array;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.NClob;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Struct;
import java.sql.Wrapper;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

public final class HikariProxyConnection extends ProxyConnection implements AutoCloseable, Connection, Wrapper {
   @Override
   public Statement createStatement() { try {
      try { if (false) throw (SQLException)null;
         return super.createStatement();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareCall(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public String nativeSQL(String var1) { try {
      try {
         return super.delegate.nativeSQL(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setAutoCommit(boolean var1) { try {
      try { if (false) throw (SQLException)null;
         super.setAutoCommit(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public boolean getAutoCommit() { try {
      try {
         return super.delegate.getAutoCommit();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void commit() { try {
      try { if (false) throw (SQLException)null;
         super.commit();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void rollback() { try {
      try { if (false) throw (SQLException)null;
         super.rollback();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public boolean isClosed() { try {
      try { if (false) throw (SQLException)null;
         return super.isClosed();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public DatabaseMetaData getMetaData() { try {
      try { if (false) throw (SQLException)null;
         return super.getMetaData();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setReadOnly(boolean var1) { try {
      try { if (false) throw (SQLException)null;
         super.setReadOnly(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public boolean isReadOnly() { try {
      try {
         return super.delegate.isReadOnly();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setCatalog(String var1) { try {
      try { if (false) throw (SQLException)null;
         super.setCatalog(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public String getCatalog() { try {
      try {
         return super.delegate.getCatalog();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setTransactionIsolation(int var1) { try {
      try { if (false) throw (SQLException)null;
         super.setTransactionIsolation(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public int getTransactionIsolation() { try {
      try {
         return super.delegate.getTransactionIsolation();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public SQLWarning getWarnings() { try {
      try {
         return super.delegate.getWarnings();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void clearWarnings() { try {
      try {
         super.delegate.clearWarnings();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Statement createStatement(int var1, int var2) { try {
      try { if (false) throw (SQLException)null;
         return super.createStatement(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2, int var3) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1, int var2, int var3) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareCall(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Map getTypeMap() { try {
      try {
         return super.delegate.getTypeMap();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setTypeMap(Map var1) { try {
      try {
         super.delegate.setTypeMap(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setHoldability(int var1) { try {
      try {
         super.delegate.setHoldability(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public int getHoldability() { try {
      try {
         return super.delegate.getHoldability();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Savepoint setSavepoint() { try {
      try {
         return super.delegate.setSavepoint();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Savepoint setSavepoint(String var1) { try {
      try {
         return super.delegate.setSavepoint(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void rollback(Savepoint var1) { try {
      try { if (false) throw (SQLException)null;
         super.rollback(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void releaseSavepoint(Savepoint var1) { try {
      try {
         super.delegate.releaseSavepoint(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Statement createStatement(int var1, int var2, int var3) { try {
      try { if (false) throw (SQLException)null;
         return super.createStatement(var1, var2, var3);
      } catch (SQLException var5) {
         throw this.checkException(var5);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2, int var3, int var4) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public CallableStatement prepareCall(String var1, int var2, int var3, int var4) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareCall(var1, var2, var3, var4);
      } catch (SQLException var6) {
         throw this.checkException(var6);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int var2) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, int[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public PreparedStatement prepareStatement(String var1, String[] var2) { try {
      try { if (false) throw (SQLException)null;
         return super.prepareStatement(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Clob createClob() { try {
      try {
         return super.delegate.createClob();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Blob createBlob() { try {
      try {
         return super.delegate.createBlob();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public NClob createNClob() { try {
      try {
         return super.delegate.createNClob();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public SQLXML createSQLXML() { try {
      try {
         return super.delegate.createSQLXML();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public boolean isValid(int var1) { try {
      try {
         return super.delegate.isValid(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setClientInfo(String var1, String var2) { try {
      super.delegate.setClientInfo(var1, var2);
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setClientInfo(Properties var1) { try {
      super.delegate.setClientInfo(var1);
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public String getClientInfo(String var1) { try {
      try {
         return super.delegate.getClientInfo(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Properties getClientInfo() { try {
      try {
         return super.delegate.getClientInfo();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Array createArrayOf(String var1, Object[] var2) { try {
      try {
         return super.delegate.createArrayOf(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public Struct createStruct(String var1, Object[] var2) { try {
      try {
         return super.delegate.createStruct(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setSchema(String var1) { try {
      try { if (false) throw (SQLException)null;
         super.setSchema(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public String getSchema() { try {
      try {
         return super.delegate.getSchema();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void abort(Executor var1) { try {
      try {
         super.delegate.abort(var1);
      } catch (SQLException var3) {
         throw this.checkException(var3);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public void setNetworkTimeout(Executor var1, int var2) { try {
      try { if (false) throw (SQLException)null;
         super.setNetworkTimeout(var1, var2);
      } catch (SQLException var4) {
         throw this.checkException(var4);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   @Override
   public int getNetworkTimeout() { try {
      try {
         return super.delegate.getNetworkTimeout();
      } catch (SQLException var2) {
         throw this.checkException(var2);
      }
    } catch (Throwable _st) { throw HikariProxyConnection._sneakyThrow(_st); } }

   protected HikariProxyConnection(PoolEntry var1, Connection var2, FastList var3, ProxyLeakTask var4, long var5, boolean var7, boolean var8) {
      super(var1, var2, var3, var4, var5, var7, var8);
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
