package com.chat.tcp.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class BasicTCPServer {
    public static final int port = 5000;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            try (Socket client = serverSocket.accept();
                    BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                    PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
                System.out.println("Client connected: " + client.getRemoteSocketAddress());
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("Received: " + line);
                    out.println("ECHO: " + line);
                }
                System.out.println("Client disconnected");
            } catch (IOException e) {
                System.out.println("Server error: " + e.getMessage());
            }
        } catch (IOException e1) {
        }
    }

}
