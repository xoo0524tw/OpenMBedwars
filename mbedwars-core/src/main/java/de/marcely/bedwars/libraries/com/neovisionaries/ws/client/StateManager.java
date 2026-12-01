package de.marcely.bedwars.libraries.com.neovisionaries.ws.client;

class StateManager {
   private WebSocketState mState;
   private StateManager.CloseInitiator mCloseInitiator = StateManager.CloseInitiator.NONE;

   public StateManager() {
      this.mState = WebSocketState.CREATED;
   }

   public WebSocketState getState() {
      return this.mState;
   }

   public void setState(WebSocketState var1) {
      this.mState = var1;
   }

   public void changeToClosing(StateManager.CloseInitiator var1) {
      this.mState = WebSocketState.CLOSING;
      if (this.mCloseInitiator == StateManager.CloseInitiator.NONE) {
         this.mCloseInitiator = var1;
      }
   }

   public boolean getClosedByServer() {
      return this.mCloseInitiator == StateManager.CloseInitiator.SERVER;
   }

   enum CloseInitiator {
      NONE,
      SERVER,
      CLIENT;
   }
}
