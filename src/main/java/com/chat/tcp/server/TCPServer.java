
package com.chat.tcp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

/** Accepts connections; one handler thread serves each client. */
public class TCPServer {

    public static final int PORT = 5000;

    private final ServerSocket serverSocket;
    private final ClientRegistry registry = new ClientRegistry();
    private final BroadcastManager broadcaster = new BroadcastManager(registry);
    private Consumer<String> eventListener = message -> {};
    private volatile boolean running;

    public TCPServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
    }

    public void start() {
        running = true;
        System.out.println("TCP server listening on port " + serverSocket.getLocalPort());
        eventListener.accept("TCP server started on port " + serverSocket.getLocalPort());

        while (!serverSocket.isClosed()) {
            try {
                Socket client = serverSocket.accept(); // main thread only
                System.out.println("[tcp ] accepted " + client.getRemoteSocketAddress());
                eventListener.accept("Connection accepted from " + client.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(client, registry, broadcaster);
                handler.setEventListener(eventListener);
                Thread thread = new Thread(handler, "client-handler");
                thread.setDaemon(true); // don't keep the JVM alive after shutdown
                thread.start();
            } catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    System.out.println("[err ] accept failed: " + e.getMessage());
                }
            }
        }
        System.out.println("Server stopped");
    }

    public void shutdown() {
        running = false;
        for (ClientHandler client : registry.snapshot()) {
            client.close();
        }
        try {
            serverSocket.close();
        } catch (IOException ignored) {
        }
    }

    public void setEventListener(Consumer<String> eventListener) {
        this.eventListener = eventListener == null ? message -> {} : eventListener;
    }

    public ClientRegistry getRegistry() {
        return registry;
    }

    public boolean isRunning() {
        return running && !serverSocket.isClosed();
    }

    public static void main(String[] args) throws IOException {
        TCPServer server = new TCPServer(PORT);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdown));
        server.start();
    }
}
