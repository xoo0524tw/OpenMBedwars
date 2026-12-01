package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

import de.marcely.bedwars.libraries.com.neovisionaries.ws.client.StateManager.CloseInitiator;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class WebSocket {
   private static final long DEFAULT_CLOSE_DELAY = 10000L;
   private final WebSocketFactory mWebSocketFactory;
   private final SocketConnector mSocketConnector;
   private final StateManager mStateManager;
   private HandshakeBuilder mHandshakeBuilder;
   private final ListenerManager mListenerManager;
   private final PingSender mPingSender;
   private final PongSender mPongSender;
   private final Object mThreadsLock = new Object();
   private WebSocketInputStream mInput;
   private WebSocketOutputStream mOutput;
   private ReadingThread mReadingThread;
   private WritingThread mWritingThread;
   private Map<String, List<String>> mServerHeaders;
   private List<WebSocketExtension> mAgreedExtensions;
   private String mAgreedProtocol;
   private boolean mExtended;
   private boolean mAutoFlush = true;
   private boolean mMissingCloseFrameAllowed = true;
   private boolean mDirectTextMessage;
   private int mFrameQueueSize;
   private int mMaxPayloadSize;
   private boolean mOnConnectedCalled;
   private Object mOnConnectedCalledLock = new Object();
   private boolean mReadingThreadStarted;
   private boolean mWritingThreadStarted;
   private boolean mReadingThreadFinished;
   private boolean mWritingThreadFinished;
   private WebSocketFrame mServerCloseFrame;
   private WebSocketFrame mClientCloseFrame;
   private PerMessageCompressionExtension mPerMessageCompressionExtension;

   WebSocket(WebSocketFactory var1, boolean var2, String var3, String var4, String var5, SocketConnector var6) {
      this.mWebSocketFactory = var1;
      this.mSocketConnector = var6;
      this.mStateManager = new StateManager();
      this.mHandshakeBuilder = new HandshakeBuilder(var2, var3, var4, var5);
      this.mListenerManager = new ListenerManager(this);
      this.mPingSender = new PingSender(this, new CounterPayloadGenerator());
      this.mPongSender = new PongSender(this, new CounterPayloadGenerator());
   }

   public WebSocket recreate() {
      return this.recreate(this.mSocketConnector.getConnectionTimeout());
   }

   public WebSocket recreate(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("The given timeout value is negative.");
      }

      WebSocket var2 = this.mWebSocketFactory.createSocket(this.getURI(), var1);
      var2.mHandshakeBuilder = new HandshakeBuilder(this.mHandshakeBuilder);
      var2.setPingInterval(this.getPingInterval());
      var2.setPongInterval(this.getPongInterval());
      var2.setPingPayloadGenerator(this.getPingPayloadGenerator());
      var2.setPongPayloadGenerator(this.getPongPayloadGenerator());
      var2.mExtended = this.mExtended;
      var2.mAutoFlush = this.mAutoFlush;
      var2.mMissingCloseFrameAllowed = this.mMissingCloseFrameAllowed;
      var2.mDirectTextMessage = this.mDirectTextMessage;
      var2.mFrameQueueSize = this.mFrameQueueSize;
      List var3 = this.mListenerManager.getListeners();
      synchronized (var3) {
         var2.addListeners(var3);
         return var2;
      }
   }

   @Override
   protected void finalize() { try {
      if (this.isInState(WebSocketState.CREATED)) {
         this.finish();
      }

      super.finalize();
    } catch (Throwable _st) { throw WebSocket._sneakyThrow(_st); } }

   public WebSocketState getState() {
      synchronized (this.mStateManager) {
         return this.mStateManager.getState();
      }
   }

   public boolean isOpen() {
      return this.isInState(WebSocketState.OPEN);
   }

   private boolean isInState(WebSocketState var1) {
      synchronized (this.mStateManager) {
         return this.mStateManager.getState() == var1;
      }
   }

   public WebSocket addProtocol(String var1) {
      this.mHandshakeBuilder.addProtocol(var1);
      return this;
   }

   public WebSocket removeProtocol(String var1) {
      this.mHandshakeBuilder.removeProtocol(var1);
      return this;
   }

   public WebSocket clearProtocols() {
      this.mHandshakeBuilder.clearProtocols();
      return this;
   }

   public WebSocket addExtension(WebSocketExtension var1) {
      this.mHandshakeBuilder.addExtension(var1);
      return this;
   }

   public WebSocket addExtension(String var1) {
      this.mHandshakeBuilder.addExtension(var1);
      return this;
   }

   public WebSocket removeExtension(WebSocketExtension var1) {
      this.mHandshakeBuilder.removeExtension(var1);
      return this;
   }

   public WebSocket removeExtensions(String var1) {
      this.mHandshakeBuilder.removeExtensions(var1);
      return this;
   }

   public WebSocket clearExtensions() {
      this.mHandshakeBuilder.clearExtensions();
      return this;
   }

   public WebSocket addHeader(String var1, String var2) {
      this.mHandshakeBuilder.addHeader(var1, var2);
      return this;
   }

   public WebSocket removeHeaders(String var1) {
      this.mHandshakeBuilder.removeHeaders(var1);
      return this;
   }

   public WebSocket clearHeaders() {
      this.mHandshakeBuilder.clearHeaders();
      return this;
   }

   public WebSocket setUserInfo(String var1) {
      this.mHandshakeBuilder.setUserInfo(var1);
      return this;
   }

   public WebSocket setUserInfo(String var1, String var2) {
      this.mHandshakeBuilder.setUserInfo(var1, var2);
      return this;
   }

   public WebSocket clearUserInfo() {
      this.mHandshakeBuilder.clearUserInfo();
      return this;
   }

   public boolean isExtended() {
      return this.mExtended;
   }

   public WebSocket setExtended(boolean var1) {
      this.mExtended = var1;
      return this;
   }

   public boolean isAutoFlush() {
      return this.mAutoFlush;
   }

   public WebSocket setAutoFlush(boolean var1) {
      this.mAutoFlush = var1;
      return this;
   }

   public boolean isMissingCloseFrameAllowed() {
      return this.mMissingCloseFrameAllowed;
   }

   public WebSocket setMissingCloseFrameAllowed(boolean var1) {
      this.mMissingCloseFrameAllowed = var1;
      return this;
   }

   public boolean isDirectTextMessage() {
      return this.mDirectTextMessage;
   }

   public WebSocket setDirectTextMessage(boolean var1) {
      this.mDirectTextMessage = var1;
      return this;
   }

   public WebSocket flush() {
      synchronized (this.mStateManager) {
         WebSocketState var2 = this.mStateManager.getState();
         if (var2 != WebSocketState.OPEN && var2 != WebSocketState.CLOSING) {
            return this;
         }
      }

      WritingThread var5 = this.mWritingThread;
      if (var5 != null) {
         var5.queueFlush();
      }

      return this;
   }

   public int getFrameQueueSize() {
      return this.mFrameQueueSize;
   }

   public WebSocket setFrameQueueSize(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("size must not be negative.");
      }

      this.mFrameQueueSize = var1;
      return this;
   }

   public int getMaxPayloadSize() {
      return this.mMaxPayloadSize;
   }

   public WebSocket setMaxPayloadSize(int var1) {
      if (var1 < 0) {
         throw new IllegalArgumentException("size must not be negative.");
      }

      this.mMaxPayloadSize = var1;
      return this;
   }

   public long getPingInterval() {
      return this.mPingSender.getInterval();
   }

   public WebSocket setPingInterval(long var1) {
      this.mPingSender.setInterval(var1);
      return this;
   }

   public long getPongInterval() {
      return this.mPongSender.getInterval();
   }

   public WebSocket setPongInterval(long var1) {
      this.mPongSender.setInterval(var1);
      return this;
   }

   public PayloadGenerator getPingPayloadGenerator() {
      return this.mPingSender.getPayloadGenerator();
   }

   public WebSocket setPingPayloadGenerator(PayloadGenerator var1) {
      this.mPingSender.setPayloadGenerator(var1);
      return this;
   }

   public PayloadGenerator getPongPayloadGenerator() {
      return this.mPongSender.getPayloadGenerator();
   }

   public WebSocket setPongPayloadGenerator(PayloadGenerator var1) {
      this.mPongSender.setPayloadGenerator(var1);
      return this;
   }

   public String getPingSenderName() {
      return this.mPingSender.getTimerName();
   }

   public WebSocket setPingSenderName(String var1) {
      this.mPingSender.setTimerName(var1);
      return this;
   }

   public String getPongSenderName() {
      return this.mPongSender.getTimerName();
   }

   public WebSocket setPongSenderName(String var1) {
      this.mPongSender.setTimerName(var1);
      return this;
   }

   public WebSocket addListener(WebSocketListener var1) {
      this.mListenerManager.addListener(var1);
      return this;
   }

   public WebSocket addListeners(List<WebSocketListener> var1) {
      this.mListenerManager.addListeners(var1);
      return this;
   }

   public WebSocket removeListener(WebSocketListener var1) {
      this.mListenerManager.removeListener(var1);
      return this;
   }

   public WebSocket removeListeners(List<WebSocketListener> var1) {
      this.mListenerManager.removeListeners(var1);
      return this;
   }

   public WebSocket clearListeners() {
      this.mListenerManager.clearListeners();
      return this;
   }

   public Socket getSocket() {
      return this.mSocketConnector.getSocket();
   }

   public Socket getConnectedSocket() {
      return this.mSocketConnector.getConnectedSocket();
   }

   public URI getURI() {
      return this.mHandshakeBuilder.getURI();
   }

   public WebSocket connect() {
      this.changeStateOnConnect();

      Map var1;
      try { if (false) throw (WebSocketException)null;
         Socket var2 = this.mSocketConnector.connect();
         var1 = this.shakeHands(var2);
      } catch (WebSocketException var3) {
         this.mSocketConnector.closeSilently();
         this.mStateManager.setState(WebSocketState.CLOSED);
         this.mListenerManager.callOnStateChanged(WebSocketState.CLOSED);
         throw WebSocket._sneakyThrow(var3);
      }

      this.mServerHeaders = var1;
      this.mPerMessageCompressionExtension = this.findAgreedPerMessageCompressionExtension();
      this.mStateManager.setState(WebSocketState.OPEN);
      this.mListenerManager.callOnStateChanged(WebSocketState.OPEN);
      this.startThreads();
      return this;
   }

   public Future<WebSocket> connect(ExecutorService var1) {
      return var1.submit(this.connectable());
   }

   public Callable<WebSocket> connectable() {
      return new Connectable(this);
   }

   public WebSocket connectAsynchronously() {
      ConnectThread var1 = new ConnectThread(this);
      ListenerManager var2 = this.mListenerManager;
      if (var2 != null) {
         var2.callOnThreadCreated(ThreadType.CONNECT_THREAD, var1);
      }

      var1.start();
      return this;
   }

   public WebSocket disconnect() {
      return this.disconnect(1000, null);
   }

   public WebSocket disconnect(int var1) {
      return this.disconnect(var1, null);
   }

   public WebSocket disconnect(String var1) {
      return this.disconnect(1000, var1);
   }

   public WebSocket disconnect(int var1, String var2) {
      return this.disconnect(var1, var2, 10000L);
   }

   public WebSocket disconnect(int var1, String var2, long var3) {
      synchronized (this.mStateManager) {
         switch (this.mStateManager.getState()) {
            case CREATED:
               this.finishAsynchronously();
               return this;
            case OPEN:
               this.mStateManager.changeToClosing(CloseInitiator.CLIENT);
               WebSocketFrame var6 = WebSocketFrame.createCloseFrame(var1, var2);
               this.sendFrame(var6);
               break;
            default:
               return this;
         }
      }

      this.mListenerManager.callOnStateChanged(WebSocketState.CLOSING);
      if (var3 < 0L) {
         var3 = 10000L;
      }

      this.stopThreads(var3);
      return this;
   }

   public List<WebSocketExtension> getAgreedExtensions() {
      return this.mAgreedExtensions;
   }

   public String getAgreedProtocol() {
      return this.mAgreedProtocol;
   }

   public WebSocket sendFrame(WebSocketFrame var1) {
      if (var1 == null) {
         return this;
      }

      synchronized (this.mStateManager) {
         WebSocketState var3 = this.mStateManager.getState();
         if (var3 != WebSocketState.OPEN && var3 != WebSocketState.CLOSING) {
            return this;
         }
      }

      WritingThread var7 = this.mWritingThread;
      if (var7 == null) {
         return this;
      }

      List<WebSocketFrame> var8 = this.splitIfNecessary(var1);
      if (var8 == null) {
         var7.queueFrame(var1);
      } else {
         for (WebSocketFrame var5 : var8) {
            var7.queueFrame(var5);
         }
      }

      return this;
   }

   private List<WebSocketFrame> splitIfNecessary(WebSocketFrame var1) {
      return WebSocketFrame.splitIfNecessary(var1, this.mMaxPayloadSize, this.mPerMessageCompressionExtension);
   }

   public WebSocket sendContinuation() {
      return this.sendFrame(WebSocketFrame.createContinuationFrame());
   }

   public WebSocket sendContinuation(boolean var1) {
      return this.sendFrame(WebSocketFrame.createContinuationFrame().setFin(var1));
   }

   public WebSocket sendContinuation(String var1) {
      return this.sendFrame(WebSocketFrame.createContinuationFrame(var1));
   }

   public WebSocket sendContinuation(String var1, boolean var2) {
      return this.sendFrame(WebSocketFrame.createContinuationFrame(var1).setFin(var2));
   }

   public WebSocket sendContinuation(byte[] var1) {
      return this.sendFrame(WebSocketFrame.createContinuationFrame(var1));
   }

   public WebSocket sendContinuation(byte[] var1, boolean var2) {
      return this.sendFrame(WebSocketFrame.createContinuationFrame(var1).setFin(var2));
   }

   public WebSocket sendText(String var1) {
      return this.sendFrame(WebSocketFrame.createTextFrame(var1));
   }

   public WebSocket sendText(String var1, boolean var2) {
      return this.sendFrame(WebSocketFrame.createTextFrame(var1).setFin(var2));
   }

   public WebSocket sendBinary(byte[] var1) {
      return this.sendFrame(WebSocketFrame.createBinaryFrame(var1));
   }

   public WebSocket sendBinary(byte[] var1, boolean var2) {
      return this.sendFrame(WebSocketFrame.createBinaryFrame(var1).setFin(var2));
   }

   public WebSocket sendClose() {
      return this.sendFrame(WebSocketFrame.createCloseFrame());
   }

   public WebSocket sendClose(int var1) {
      return this.sendFrame(WebSocketFrame.createCloseFrame(var1));
   }

   public WebSocket sendClose(int var1, String var2) {
      return this.sendFrame(WebSocketFrame.createCloseFrame(var1, var2));
   }

   public WebSocket sendPing() {
      return this.sendFrame(WebSocketFrame.createPingFrame());
   }

   public WebSocket sendPing(byte[] var1) {
      return this.sendFrame(WebSocketFrame.createPingFrame(var1));
   }

   public WebSocket sendPing(String var1) {
      return this.sendFrame(WebSocketFrame.createPingFrame(var1));
   }

   public WebSocket sendPong() {
      return this.sendFrame(WebSocketFrame.createPongFrame());
   }

   public WebSocket sendPong(byte[] var1) {
      return this.sendFrame(WebSocketFrame.createPongFrame(var1));
   }

   public WebSocket sendPong(String var1) {
      return this.sendFrame(WebSocketFrame.createPongFrame(var1));
   }

   private void changeStateOnConnect() { try {
      synchronized (this.mStateManager) {
         if (this.mStateManager.getState() != WebSocketState.CREATED) {
            throw new WebSocketException(WebSocketError.NOT_IN_CREATED_STATE, "The current state of the WebSocket is not CREATED.");
         }

         this.mStateManager.setState(WebSocketState.CONNECTING);
      }

      this.mListenerManager.callOnStateChanged(WebSocketState.CONNECTING);
    } catch (Throwable _st) { throw WebSocket._sneakyThrow(_st); } }

   private Map<String, List<String>> shakeHands(Socket var1) {
      WebSocketInputStream var2 = this.openInputStream(var1);
      WebSocketOutputStream var3 = this.openOutputStream(var1);
      String var4 = generateWebSocketKey();
      this.writeHandshake(var3, var4);
      Map var5 = this.readHandshake(var2, var4);
      this.mInput = var2;
      this.mOutput = var3;
      return var5;
   }

   private WebSocketInputStream openInputStream(Socket var1) { try {
      try {
         return new WebSocketInputStream(new BufferedInputStream(var1.getInputStream()));
      } catch (IOException var3) {
         throw new WebSocketException(
            WebSocketError.SOCKET_INPUT_STREAM_FAILURE, "Failed to get the input stream of the raw socket: " + var3.getMessage(), var3
         );
      }
    } catch (Throwable _st) { throw WebSocket._sneakyThrow(_st); } }

   private WebSocketOutputStream openOutputStream(Socket var1) { try {
      try {
         return new WebSocketOutputStream(new BufferedOutputStream(var1.getOutputStream()));
      } catch (IOException var3) {
         throw new WebSocketException(
            WebSocketError.SOCKET_OUTPUT_STREAM_FAILURE, "Failed to get the output stream from the raw socket: " + var3.getMessage(), var3
         );
      }
    } catch (Throwable _st) { throw WebSocket._sneakyThrow(_st); } }

   private static String generateWebSocketKey() {
      byte[] var0 = new byte[16];
      Misc.nextBytes(var0);
      return Base64.encode(var0);
   }

   private void writeHandshake(WebSocketOutputStream var1, String var2) { try {
      this.mHandshakeBuilder.setKey(var2);
      String var3 = this.mHandshakeBuilder.buildRequestLine();
      List var4 = this.mHandshakeBuilder.buildHeaders();
      String var5 = HandshakeBuilder.build(var3, var4);
      this.mListenerManager.callOnSendingHandshake(var3, var4);

      try {
         var1.write(var5);
         var1.flush();
      } catch (IOException var7) {
         throw new WebSocketException(
            WebSocketError.OPENING_HAHDSHAKE_REQUEST_FAILURE, "Failed to send an opening handshake request to the server: " + var7.getMessage(), var7
         );
      }
    } catch (Throwable _st) { throw WebSocket._sneakyThrow(_st); } }

   private Map<String, List<String>> readHandshake(WebSocketInputStream var1, String var2) {
      return new HandshakeReader(this).readHandshake(var1, var2);
   }

   private void startThreads() {
      ReadingThread var1 = new ReadingThread(this);
      WritingThread var2 = new WritingThread(this);
      synchronized (this.mThreadsLock) {
         this.mReadingThread = var1;
         this.mWritingThread = var2;
      }

      var1.callOnThreadCreated();
      var2.callOnThreadCreated();
      var1.start();
      var2.start();
   }

   private void stopThreads(long var1) {
      ReadingThread var3;
      WritingThread var4;
      synchronized (this.mThreadsLock) {
         var3 = this.mReadingThread;
         var4 = this.mWritingThread;
         this.mReadingThread = null;
         this.mWritingThread = null;
      }

      if (var3 != null) {
         var3.requestStop(var1);
      }

      if (var4 != null) {
         var4.requestStop();
      }
   }

   WebSocketInputStream getInput() {
      return this.mInput;
   }

   WebSocketOutputStream getOutput() {
      return this.mOutput;
   }

   StateManager getStateManager() {
      return this.mStateManager;
   }

   ListenerManager getListenerManager() {
      return this.mListenerManager;
   }

   HandshakeBuilder getHandshakeBuilder() {
      return this.mHandshakeBuilder;
   }

   void setAgreedExtensions(List<WebSocketExtension> var1) {
      this.mAgreedExtensions = var1;
   }

   void setAgreedProtocol(String var1) {
      this.mAgreedProtocol = var1;
   }

   void onReadingThreadStarted() {
      boolean var1 = false;
      synchronized (this.mThreadsLock) {
         this.mReadingThreadStarted = true;
         if (this.mWritingThreadStarted) {
            var1 = true;
         }
      }

      this.callOnConnectedIfNotYet();
      if (var1) {
         this.onThreadsStarted();
      }
   }

   void onWritingThreadStarted() {
      boolean var1 = false;
      synchronized (this.mThreadsLock) {
         this.mWritingThreadStarted = true;
         if (this.mReadingThreadStarted) {
            var1 = true;
         }
      }

      this.callOnConnectedIfNotYet();
      if (var1) {
         this.onThreadsStarted();
      }
   }

   private void callOnConnectedIfNotYet() {
      synchronized (this.mOnConnectedCalledLock) {
         if (this.mOnConnectedCalled) {
            return;
         }

         this.mOnConnectedCalled = true;
      }

      this.mListenerManager.callOnConnected(this.mServerHeaders);
   }

   private void onThreadsStarted() {
      this.mPingSender.start();
      this.mPongSender.start();
   }

   void onReadingThreadFinished(WebSocketFrame var1) {
      synchronized (this.mThreadsLock) {
         this.mReadingThreadFinished = true;
         this.mServerCloseFrame = var1;
         if (!this.mWritingThreadFinished) {
            return;
         }
      }

      this.onThreadsFinished();
   }

   void onWritingThreadFinished(WebSocketFrame var1) {
      synchronized (this.mThreadsLock) {
         this.mWritingThreadFinished = true;
         this.mClientCloseFrame = var1;
         if (!this.mReadingThreadFinished) {
            return;
         }
      }

      this.onThreadsFinished();
   }

   private void onThreadsFinished() {
      this.finish();
   }

   void finish() {
      this.mPingSender.stop();
      this.mPongSender.stop();
      Socket var1 = this.mSocketConnector.getSocket();
      if (var1 != null) {
         try {
            var1.close();
         } catch (Throwable var5) {
         }
      }

      synchronized (this.mStateManager) {
         this.mStateManager.setState(WebSocketState.CLOSED);
      }

      this.mListenerManager.callOnStateChanged(WebSocketState.CLOSED);
      this.mListenerManager.callOnDisconnected(this.mServerCloseFrame, this.mClientCloseFrame, this.mStateManager.getClosedByServer());
   }

   private void finishAsynchronously() {
      FinishThread var1 = new FinishThread(this);
      var1.callOnThreadCreated();
      var1.start();
   }

   private PerMessageCompressionExtension findAgreedPerMessageCompressionExtension() {
      if (this.mAgreedExtensions == null) {
         return null;
      }

      for (WebSocketExtension var2 : this.mAgreedExtensions) {
         if (var2 instanceof PerMessageCompressionExtension) {
            return (PerMessageCompressionExtension)var2;
         }
      }

      return null;
   }

   PerMessageCompressionExtension getPerMessageCompressionExtension() {
      return this.mPerMessageCompressionExtension;
   }

   @SuppressWarnings("unchecked")
   private static <E extends Throwable> RuntimeException _sneakyThrow(Throwable _e) throws E {
      throw (E)_e;
   }
}
