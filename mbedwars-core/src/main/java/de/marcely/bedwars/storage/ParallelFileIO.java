package de.marcely.bedwars.storage;

import de.marcely.bedwars.tools.ThrowingConsumer;
import de.marcely.bedwars.tools.ThrowingRunnable;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.Thread.State;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;
import lombok.Generated;
import org.apache.commons.io.FileUtils;
import de.marcely.bedwars.core.Service;
import de.marcely.bedwars.core.threading.MThread;
import de.marcely.bedwars.core.threading.VirtualableExecutor;
import de.marcely.bedwars.util.io.IOUtil;

public final class ParallelFileIO {
   private final ExecutorService executor;
   private final Map<Path, ParallelFileIO.FileLockEntry> fileLocks = new HashMap<>();
   private final Object locksMonitor = new Object();

   public ParallelFileIO() {
      this.executor = VirtualableExecutor.builder().legacyPoolSize(2).threadType(de.marcely.bedwars.core.threading.MThread.ThreadType.STORAGE_FS).threadDaemon(false).threadPriority(1).build().createExecutor();
   }

   public String dumpDiagnostics() { try {
      StringBuilder var1 = new StringBuilder();
      synchronized (this.locksMonitor) {
         if (this.fileLocks.isEmpty()) {
            var1.append("No locks\n");
         } else {
            for (ParallelFileIO.FileLockEntry var4 : this.fileLocks.values()) {
               var1.append(var4.path.toFile().getCanonicalPath())
                  .append(": available ")
                  .append(var4.semaphore.availablePermits())
                  .append(", waiting ")
                  .append(var4.waitingCount)
                  .append("\n");
            }

            var1.append("\n\n");
         }
      }

      if (this.executor instanceof ThreadPoolExecutor) {
         ThreadPoolExecutor var11 = (ThreadPoolExecutor)this.executor;
         var1.append("Type: ThreadPool\n");
         var1.append("Active threads: ").append(var11.getActiveCount()).append(" / ").append(var11.getMaximumPoolSize()).append("\n");
         var1.append("Queue: ").append(var11.getQueue().size()).append("\n");
         var1.append("Completed: ").append(var11.getTaskCount()).append("\n");
         if (var11.getActiveCount() != 0) {
            var1.append("\n\nStack traces of active threads:\n");

            for (Entry var13 : Thread.getAllStackTraces().entrySet()) {
               Thread var5 = (Thread)var13.getKey();
               if (var5.getState() == State.RUNNABLE && var5 instanceof MThread && var5.getName().contains("STORAGE_FS")) {
                  var1.append(var5.getName()).append(" (id ").append(var5.getId()).append(")\n");

                  for (StackTraceElement var9 : var5.getStackTrace()) {
                     var1.append("  ").append(var9).append("\n");
                  }

                  var1.append("\n");
               }
            }
         }
      } else {
         var1.append("Type: VirtualThreads\n");
         var1.append("Active threads: " + this.executor.getClass().getMethod("threadCount").invoke(this.executor));
      }

      return var1.toString();
    } catch (Throwable _st) { throw ParallelFileIO._sneakyThrow(_st); } }

   public ParallelFileIO.LockedChannel openChannel(File var1, boolean var2) { try {
      FileChannel var3 = null;

      try {
         Path var4 = var1.toPath();
         ParallelFileIO.FileLockEntry var5;
         synchronized (this.locksMonitor) {
            var5 = this.fileLocks.computeIfAbsent(var4, var1x -> new ParallelFileIO.FileLockEntry(var4, new Semaphore(1, true), 0));
         }

         this.acquireLock(var5);
         OpenOption[] var11;
         if (var2) {
            var11 = new OpenOption[]{StandardOpenOption.WRITE, StandardOpenOption.READ, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING};
         } else {
            var11 = new OpenOption[]{StandardOpenOption.WRITE, StandardOpenOption.READ};
         }

         var3 = FileChannel.open(var1.toPath(), var11);
         var3.lock();
         return new ParallelFileIO.LockedChannel(var3, var5);
      } catch (Exception var10) {
         try {
            if (var3 != null) {
               var3.close();
            }
         } catch (Throwable var8) {
            var8.printStackTrace();
         }

         if (var10 instanceof IOException) {
            throw (IOException)var10;
         } else {
            throw new IOException(var10);
         }
      }
    } catch (Throwable _st) { throw ParallelFileIO._sneakyThrow(_st); } }

   public void openChannelAsync(File var1, boolean var2, Consumer<ParallelFileIO.LockedChannel> var3) {
      this.executeSafe(() -> var3.accept(this.openChannel(var1, var2)));
   }

   public void execute(Runnable var1) {
      if (!this.executor.isShutdown()) {
         this.executor.execute(var1);
      }
   }

   public void executeSafe(ThrowingRunnable var1) {
      this.execute(() -> {
         try {
            var1.run();
         } catch (InterruptedException var2) {
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      });
   }

   public void shutdown() {
      IOUtil.awaitAndShutdown(this.executor);
   }

   public boolean read(File var1, ThrowingConsumer<BufferedReader> var2) {
      return this.readWithRetry(var1, var2, true);
   }

   private boolean readWithRetry(File var1, ThrowingConsumer<BufferedReader> var2, boolean var3) { try {
      File var4 = getTempFile(var1);
      long var5 = var1.exists() && var1.isFile() ? var1.length() : -1L;
      long var7 = var4.exists() && var4.isFile() ? var4.length() : -1L;
      if (var5 == -1L && var7 == -1L) {
         return false;
      }

      File var9 = var5 >= var7 ? var1 : var4;
      boolean var10 = false;

      try {
         ParallelFileIO.LockedChannel var11 = this.openChannel(var9, false);

         try {
            BufferedReader var12 = var11.newBufferedReader();

            try {
               var2.accept(var12);
            } catch (Throwable var19) {
               if (var12 != null) {
                  try {
                     var12.close();
                  } catch (Throwable var17) {
                     var19.addSuppressed(var17);
                  }
               }

               throw var19;
            }

            if (var12 != null) {
               var12.close();
            }

            if (var4.exists()) {
               if (var9 == var4) {
                  ParallelFileIO.LockedChannel var22 = this.openChannel(var1, true);

                  try {
                     var11.channel.transferTo(0L, var11.channel.size(), var22.channel);
                  } catch (Throwable var18) {
                     if (var22 != null) {
                        try {
                           var22.close();
                        } catch (Throwable var16) {
                           var18.addSuppressed(var16);
                        }
                     }

                     throw var18;
                  }

                  if (var22 != null) {
                     var22.close();
                  }
               }

               var10 = true;
            }
         } catch (Throwable var20) {
            if (var11 != null) {
               try {
                  var11.close();
               } catch (Throwable var15) {
                  var20.addSuppressed(var15);
               }
            }

            throw var20;
         }

         if (var11 != null) {
            var11.close();
         }
      } catch (NoSuchFileException var21) {
         if (var3) {
            return this.readWithRetry(var1, var2, false);
         }

         return false;
      }

      if (var10) {
         var4.delete();
      }

      return true;
    } catch (Throwable _st) { throw ParallelFileIO._sneakyThrow(_st); } }

   public void writeAtomic(File var1, ThrowingConsumer<BufferedWriter> var2) { try {
      File var3 = getTempFile(var1);
      var1.getParentFile().mkdirs();
      ParallelFileIO.LockedChannel var4 = this.openChannel(var3, true);

      try {
         BufferedWriter var5 = var4.newBufferedWriter();

         try {
            var2.accept(var5);
         } catch (Throwable var12) {
            if (var5 != null) {
               try {
                  var5.close();
               } catch (Throwable var10) {
                  var12.addSuppressed(var10);
               }
            }

            throw var12;
         }

         if (var5 != null) {
            var5.close();
         }

         var4.channel.force(false);
         ParallelFileIO.LockedChannel var14 = this.openChannel(var1, true);

         try {
            var4.transferTo(var14);
         } catch (Throwable var11) {
            if (var14 != null) {
               try {
                  var14.close();
               } catch (Throwable var9) {
                  var11.addSuppressed(var9);
               }
            }

            throw var11;
         }

         if (var14 != null) {
            var14.close();
         }

         var3.delete();
      } catch (Throwable var13) {
         if (var4 != null) {
            try {
               var4.close();
            } catch (Throwable var8) {
               var13.addSuppressed(var8);
            }
         }

         throw var13;
      }

      if (var4 != null) {
         var4.close();
      }
    } catch (Throwable _st) { throw ParallelFileIO._sneakyThrow(_st); } }

   public void move(File var1, File var2) {
      if (var1.exists()) {
         if (var1.isDirectory()) {
            while (true) {
               ParallelFileIO.FileLockEntry[] var16;
               synchronized (this.locksMonitor) {
                  var16 = this.fileLocks.values().stream().filter(var1x -> var1x.path.startsWith(var1.toPath())).toArray(ParallelFileIO.FileLockEntry[]::new);

                  for (ParallelFileIO.FileLockEntry var8 : var16) {
                     var8.waitingCount++;
                  }
               }

               if (var16.length == 0) {
                  FileUtils.moveDirectory(var1, var2);
                  return;
               }

               for (ParallelFileIO.FileLockEntry var21 : var16) {
                  try { if (false) throw (InterruptedException)null;
                     this.acquireLock(var21);
                     this.releaseLock(var21);
                  } catch (InterruptedException var12) {
                  }
               }
            }
         } else {
            ParallelFileIO.LockedChannel var3 = Service.parallelFileIO.openChannel(var1, false);

            try {
               ParallelFileIO.LockedChannel var4 = Service.parallelFileIO.openChannel(var2, true);

               try {
                  var3.transferTo(var4);
               } catch (Throwable var13) {
                  if (var4 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var11) {
                        var13.addSuppressed(var11);
                     }
                  }

                  throw var13;
               }

               if (var4 != null) {
                  var4.close();
               }
            } catch (Throwable var15) {
               if (var3 != null) {
                  try {
                     var3.close();
                  } catch (Throwable var10) {
                     var15.addSuppressed(var10);
                  }
               }

               throw var15;
            }

            if (var3 != null) {
               var3.close();
            }

            var1.delete();
         }
      }
   }

   private void acquireLock(ParallelFileIO.FileLockEntry var1) { try {
      synchronized (this.locksMonitor) {
         var1.waitingCount++;
      }

      var1.semaphore.acquire();
    } catch (Throwable _st) { throw ParallelFileIO._sneakyThrow(_st); } }

   private void releaseLock(ParallelFileIO.FileLockEntry var1) {
      var1.semaphore.release();
      synchronized (this.locksMonitor) {
         if (--var1.waitingCount == 0) {
            this.fileLocks.remove(var1.path);
         }
      }
   }

   private static File getTempFile(File var0) {
      return new File(var0.getParentFile(), var0.getName() + ".tmp");
   }

   public final class LockedChannel implements Closeable, AutoCloseable {
      private final FileChannel channel;
      private final ParallelFileIO.FileLockEntry lockEntry;

      public InputStream newInputStream() {
         InputStream var1 = Channels.newInputStream(this.channel);
         return new FilterInputStream(var1) {
            @Override
            public void close() {
            }
         };
      }

      public BufferedReader newBufferedReader() {
         return new BufferedReader(new InputStreamReader(this.newInputStream(), StandardCharsets.UTF_8));
      }

      public OutputStream newOutputStream() {
         OutputStream var1 = Channels.newOutputStream(this.channel);
         return new FilterOutputStream(var1) {
            @Override
            public void close() {
            }
         };
      }

      public BufferedWriter newBufferedWriter() {
         return new BufferedWriter(new OutputStreamWriter(this.newOutputStream(), StandardCharsets.UTF_8));
      }

      @Override
      public void close() {
         try {
            this.channel.close();
            ParallelFileIO var1 = ParallelFileIO.this;
            var1.releaseLock(this.lockEntry);
         } catch (Throwable _st) {
            throw ParallelFileIO._sneakyThrow(_st);
         }
      }

      public void closeQuietly() {
         try { if (false) throw (IOException)null;
            this.close();
         } catch (IOException var2) {
            var2.printStackTrace();
         }
      }

      public void transferTo(ParallelFileIO.LockedChannel var1) {
         try {
            this.channel.transferTo(0L, this.channel.size(), var1.channel);
         } catch (Throwable _st) {
            throw ParallelFileIO._sneakyThrow(_st);
         }
      }

      @Generated
      private LockedChannel(FileChannel var2, ParallelFileIO.FileLockEntry var3) {
         this.channel = var2;
         this.lockEntry = var3;
      }
   }

   public static final class FileLockEntry {
      public final Path path;
      public final Semaphore semaphore;
      public volatile int waitingCount;

      @Generated
      public FileLockEntry(Path var1, Semaphore var2, int var3) {
         this.path = var1;
         this.semaphore = var2;
         this.waitingCount = var3;
      }
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
