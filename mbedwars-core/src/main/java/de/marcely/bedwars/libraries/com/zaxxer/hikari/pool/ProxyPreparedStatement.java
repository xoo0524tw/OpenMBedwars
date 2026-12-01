package de.marcely.bedwars.libraries.com.zaxxer.hikari.pool;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public abstract class ProxyPreparedStatement extends ProxyStatement implements PreparedStatement {
   ProxyPreparedStatement(ProxyConnection var1, PreparedStatement var2) {
      super(var1, var2);
   }

   @Override
   public boolean execute() { try {
      this.connection.markCommitStateDirty();
      return ((PreparedStatement)this.delegate).execute();
    } catch (Throwable _st) { throw ProxyPreparedStatement._sneakyThrow(_st); } }

   @Override
   public ResultSet executeQuery() { try {
      this.connection.markCommitStateDirty();
      ResultSet var1 = ((PreparedStatement)this.delegate).executeQuery();
      return ProxyFactory.getProxyResultSet(this.connection, this, var1);
    } catch (Throwable _st) { throw ProxyPreparedStatement._sneakyThrow(_st); } }

   @Override
   public int executeUpdate() { try {
      this.connection.markCommitStateDirty();
      return ((PreparedStatement)this.delegate).executeUpdate();
    } catch (Throwable _st) { throw ProxyPreparedStatement._sneakyThrow(_st); } }

   @Override
   public long executeLargeUpdate() { try {
      this.connection.markCommitStateDirty();
      return ((PreparedStatement)this.delegate).executeLargeUpdate();
    } catch (Throwable _st) { throw ProxyPreparedStatement._sneakyThrow(_st); } }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
