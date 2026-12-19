package com.chat.tcp.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class ClientHandler implements Runnable {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ClientRegistry registry;
    private final BroadcastManager broadcast;
    private String username = "unknown";
    private boolean registered = false;
    private Consumer<String> eventListener = message -> {};

    public ClientHandler(Socket socket, ClientRegistry registry, BroadcastManager broadcast) throws IOException {
        this.socket = socket;
        this.registry = registry;
        this.broadcast = broadcast;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            String requested = in.readLine();
            if (requested == null)
                return;
            username = validateUsername(requested);
            if (username == null) {
                out.println("Error: username must be 1-20 non blank characters");
                return;
            }
            registry.register(this);
            registered = true;
            System.out.println("[join] " + describe() + " | clients: " + registry.size());
            eventListener.accept(username + " joined");
            broadcast.broadcast("[*] " + username + " joined");

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String message = "[" + LocalTime.now().format(TIME) + "] " + username + ": " + line;
                System.out.println("[msg ]" + message);
                eventListener.accept(message);
                broadcast.broadcast(message);
            }
        } catch (IOException e) {
            System.out.println("[err ] " + describe() + ": " + e.getMessage());

        } finally {
            if (registered) {
                registry.remove(this);
                System.out.println("[left] " + username + " | clients: " + registry.size());
                eventListener.accept(username + " left");
                broadcast.broadcast("[*] " + username + " left");
            }
        }
        close();
    }

    public boolean send(String line) {
        out.println(line);
        return !out.checkError();
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public Socket getSocket() {
        return socket;
    }

    public void setEventListener(Consumer<String> eventListener) {
        this.eventListener = eventListener == null ? message -> {} : eventListener;
    }

    public String describe() {
        return username + " " + socket.getRemoteSocketAddress();
    }

    private static String validateUsername(String raw) {
        String name = raw.trim();
        if (name.isEmpty() || name.length() > 20) {
            return null;
        }
        for (int i = 0; i < name.length(); i++) {
            if (Character.isISOControl(name.charAt(i)))
                return null;
        }
        return name;
    }
}
