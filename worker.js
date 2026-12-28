export class Room {
  constructor(state, env) {
    this.state = state;
  }
  async fetch(request) {
    const pair = new WebSocketPair();
    const [client, server] = Object.values(pair);
    this.state.acceptWebSocket(server);
    return new Response(null, { status: 101, webSocket: client });
  }
  webSocketMessage(ws, message) {
    for (const s of this.state.getWebSockets()) {
      if (s !== ws) s.send(message);
    }
  }
  webSocketClose(ws, code) {
    ws.close(code);
  }
}

export default {
  async fetch(request, env) {
    if (request.headers.get("Upgrade") !== "websocket") {
      return new Response("Signaling OK");
    }
    const id = env.ROOM.idFromName("main");
    return env.ROOM.get(id).fetch(request);
  },
};