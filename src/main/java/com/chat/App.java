package com.chat;

import com.chat.tcp.gui.TCPClientGUI;
import com.chat.tcp.gui.TCPServerGUI;
import com.chat.udp.gui.UDPClientGUI;
import com.chat.udp.gui.UDPServerGUI;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.GridLayout;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::showLauncher);
    }

    private static void showLauncher() {
        JFrame frame = new JFrame("Java TCP/UDP Chat");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(430, 220);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.add(new JLabel("Choose an application", JLabel.CENTER));

        JButton tcpServer = new JButton("TCP Server");
        JButton tcpClient = new JButton("TCP Client");
        JButton udpServer = new JButton("UDP Server");
        JButton udpClient = new JButton("UDP Client");

        tcpServer.addActionListener(event -> new TCPServerGUI().setVisible(true));
        tcpClient.addActionListener(event -> new TCPClientGUI().setVisible(true));
        udpServer.addActionListener(event -> new UDPServerGUI().setVisible(true));
        udpClient.addActionListener(event -> new UDPClientGUI().setVisible(true));

        panel.add(tcpServer);
        panel.add(tcpClient);
        panel.add(udpServer);
        panel.add(udpClient);

        frame.add(panel);
        frame.setVisible(true);
    }
}
