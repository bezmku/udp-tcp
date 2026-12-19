package com.chat.tcp.gui;

import com.chat.tcp.client.TCPClient;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;

public class TCPClientGUI extends JFrame {
    private TCPClient client;
    private final JTextField username = new JTextField("Alice");
    private final JTextField host = new JTextField("127.0.0.1");
    private final JTextField port = new JTextField("5000");
    private final JTextField message = new JTextField();
    private final JLabel status = new JLabel("Disconnected");
    private final JTextArea chat = new JTextArea();

    public TCPClientGUI() {
        super("TCP Chat Client");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(650, 520);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel settings = new JPanel(new GridLayout(2, 4, 6, 6));
        settings.setBorder(BorderFactory.createTitledBorder("Connection"));
        settings.add(new JLabel("Username"));
        settings.add(username);
        settings.add(new JLabel("Server IP"));
        settings.add(host);
        settings.add(new JLabel("Port"));
        settings.add(port);
        settings.add(new JLabel("Status"));
        settings.add(status);

        JButton connect = new JButton("Connect");
        JButton disconnect = new JButton("Disconnect");
        JButton send = new JButton("Send");
        disconnect.setEnabled(false);
        send.setEnabled(false);

        JPanel controls = new JPanel(new BorderLayout(6, 6));
        controls.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JPanel buttons = new JPanel();
        buttons.add(connect);
        buttons.add(disconnect);
        JPanel input = new JPanel(new BorderLayout(6, 6));
        input.add(message, BorderLayout.CENTER);
        input.add(send, BorderLayout.EAST);
        controls.add(buttons, BorderLayout.NORTH);
        controls.add(input, BorderLayout.CENTER);

        chat.setEditable(false);
        JScrollPane chatScroll = new JScrollPane(chat);
        chatScroll.setBorder(BorderFactory.createTitledBorder("Chat"));

        add(settings, BorderLayout.NORTH);
        add(chatScroll, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        connect.addActionListener(event -> connect(connect, disconnect, send));
        disconnect.addActionListener(event -> disconnect(connect, disconnect, send));
        send.addActionListener(event -> sendMessage());
        message.addActionListener(event -> sendMessage());
    }

    private void connect(JButton connect, JButton disconnect, JButton send) {
        connect.setEnabled(false);
        new Thread(() -> {
            try {
                client = new TCPClient(host.getText().trim(),
                        Integer.parseInt(port.getText().trim()),
                        username.getText().trim());
                client.setMessageListener(this::appendChat);
                client.startReceiver();
                SwingUtilities.invokeLater(() -> {
                    status.setText("Connected");
                    disconnect.setEnabled(true);
                    send.setEnabled(true);
                    appendChat("[*] Connected to the TCP server");
                });
            } catch (NumberFormatException e) {
                appendChat("[error] Invalid port");
                SwingUtilities.invokeLater(() -> connect.setEnabled(true));
            } catch (IOException e) {
                appendChat("[error] " + e.getMessage());
                SwingUtilities.invokeLater(() -> connect.setEnabled(true));
            }
        }, "tcp-client-connect").start();
    }

    private void disconnect(JButton connect, JButton disconnect, JButton send) {
        if (client != null) {
            client.disconnect();
        }
        status.setText("Disconnected");
        connect.setEnabled(true);
        disconnect.setEnabled(false);
        send.setEnabled(false);
        appendChat("[*] Disconnected");
    }

    private void sendMessage() {
        String text = message.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        if (client != null && client.sendMessage(text)) {
            message.setText("");
        } else {
            appendChat("[error] Message was not sent");
        }
    }

    private void appendChat(String text) {
        SwingUtilities.invokeLater(() -> {
            chat.append(text + "\n");
            chat.setCaretPosition(chat.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TCPClientGUI().setVisible(true));
    }
}
