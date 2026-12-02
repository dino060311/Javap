package day1124;

import java.awt.*;
import javax.swing.*;

public class ChatGUI extends JFrame {
    public ChatGUI() {
        setTitle("채팅 GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 세로로 긴 배경
        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(400, 500));
        panel.setBackground(new Color(49, 83, 108));

        // 채팅 영역: 60px 높이의 행을 5개 표시
        JList<String> chatList = new JList<>();
        chatList.setBackground(Color.WHITE);
        chatList.setFont(new Font("Dialog", Font.PLAIN, 20));
        chatList.setFixedCellHeight(60);
        chatList.setVisibleRowCount(5);

        JScrollPane scrollPane = new JScrollPane(chatList);
        scrollPane.setBounds(30, 25, 340, 300);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // 입력 버튼: 모양만 생성
        JButton inputButton = new JButton("입력");
        inputButton.setBounds(30, 400, 340, 60);
        inputButton.setBackground(new Color(218, 146, 57));
        inputButton.setForeground(Color.WHITE);
        inputButton.setFont(new Font("Dialog", Font.BOLD, 22));
        inputButton.setOpaque(true);
        inputButton.setBorderPainted(false);
        inputButton.setFocusPainted(false);

        panel.add(scrollPane);
        panel.add(inputButton);
        add(panel);

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatGUI());
    }
}