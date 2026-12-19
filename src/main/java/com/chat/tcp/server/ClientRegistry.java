package com.chat.tcp.server;

import java.util.List;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {
    private final ConcurrentHashMap<Socket, ClientHandler> clients = new ConcurrentHashMap<>();

    public void register(ClientHandler client) {
        clients.put(client.getSocket(), client);
    }

    public void remove(ClientHandler client) {
        clients.remove(client.getSocket());
    }

    public List<ClientHandler> snapshot() {
        return new ArrayList<>(clients.values());
    }

    public int size() {
        return clients.size();
    }

}
