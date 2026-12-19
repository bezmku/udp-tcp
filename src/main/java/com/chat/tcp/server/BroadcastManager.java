package com.chat.tcp.server;

public class BroadcastManager {
    private final ClientRegistry registry;

    public BroadcastManager(ClientRegistry registry) {
        this.registry = registry;
    }

    public void broadcast(String line) {
        for (ClientHandler client : registry.snapshot()) {
            if (!client.send(line)) {
                System.out.println("[dead] removing " + client.describe());
                registry.remove(client);
                client.close();
            }
        }
    }
}
