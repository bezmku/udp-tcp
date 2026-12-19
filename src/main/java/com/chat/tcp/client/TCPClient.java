package com.chat.tcp.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class TCPClient {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private volatile boolean connected;
    private Consumer<String> messageListener = message -> System.out.println(message);

    public TCPClient(String host, int port, String username) throws IOException {
        socket = new Socket(host, port);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        output = new PrintWriter(socket.getOutputStream(), true);
        output.println(username);
        connected = true;
    }

    public void start() {
        startReceiver();
        readConsole();
    }

    public void setMessageListener(Consumer<String> messageListener) {
        this.messageListener = messageListener == null
                ? message -> {}
                : messageListener;
    }

    public void startReceiver() {
        Thread receiver = new Thread(this::receive, "tcp-client-receiver");
        receiver.setDaemon(true);
        receiver.start();
    }

    public boolean sendMessage(String message) {
        if (!connected || message == null || message.trim().isEmpty()) {
            return false;
        }
        output.println(message);
        return !output.checkError();
    }

    private void readConsole() {
        try (BufferedReader console =
                     new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while (connected && (line = console.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("/quit")) {
                    break;
                }
                sendMessage(line);
            }
        } catch (IOException e) {
            System.out.println("Console error: " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    private void receive() {
        try {
            String line;
            while (connected && (line = input.readLine()) != null) {
                messageListener.accept(line);
            }
            if (connected) {
                System.out.println("[*] Server closed the connection");
                connected = false;
            }
        } catch (IOException e) {
            if (connected) {
                System.out.println("[err] Connection lost: " + e.getMessage());
            }
            connected = false;
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.out.println("Usage: TCPClient <host> <port> <username>");
            System.out.println("Example: TCPClient 127.0.0.1 5000 Alice");
            return;
        }
        String username = args[2];
        try {
            TCPClient client = new TCPClient(args[0], Integer.parseInt(args[1]), username);
            client.start();
        } catch (NumberFormatException e) {
            System.out.println("Invalid port: " + args[1]);
        } catch (IOException e) {
            System.out.println("Cannot connect: " + e.getMessage());
        }
    }
}
