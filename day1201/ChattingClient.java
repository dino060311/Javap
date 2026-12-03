package day1201;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ChattingClient extends JFrame {

    Socket socket;
    BufferedReader in;
    PrintWriter out;

    JTextArea chatArea;
    JTextField inputField;
    JButton sendButton;

    String userID;

    // bye 전송 여부
    volatile boolean byeSent = false;

    // 서버 접속
    public ChattingClient() {

        setTitle("자바 채팅 클라이언트");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        connectServer();
    }

    // 서버 연결
    void connectServer() {

        try {

            // 서버 IP와 포트
            socket = new Socket("localhost", 9999);

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream(),
                            "UTF-8"));

            out = new PrintWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            "UTF-8"),
                    true);

            System.out.println("서버 접속 성공");

            // 서버 메시지 수신 스레드
            Thread receiver = new Thread(() -> receiveMessage());

            receiver.start();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "서버 접속 실패",
                    "접속 오류",
                    JOptionPane.ERROR_MESSAGE);

            System.exit(0);
        }
    }

    // 서버 메시지 수신
    void receiveMessage() {

        try {

            String msg;

            while ((msg = in.readLine()) != null) {

                // 로그인 요청
                if (msg.equals("LOGIN_REQUEST")) {

                    SwingUtilities.invokeLater(
                            () -> showLoginDialog());
                }

                // 로그인 성공
                else if (msg.equals("LOGIN_OK")) {

                    SwingUtilities.invokeLater(
                            () -> showChatGUI());
                }

                // 로그인 실패
                else if (msg.startsWith("LOGIN_FAIL|")) {

                    String error = msg.substring(11);

                    SwingUtilities.invokeLater(() -> {

                        JOptionPane.showMessageDialog(
                                this,
                                error,
                                "로그인 실패",
                                JOptionPane.ERROR_MESSAGE);

                        showLoginDialog();
                    });
                }

                // 채팅 메시지
                else if (msg.startsWith("CHAT|")) {

                    String message = msg.substring(5);

                    SwingUtilities.invokeLater(
                            () -> appendMessage(message));
                }
            }

        } catch (IOException e) {

            System.out.println("서버 연결 종료");

        } finally {

            SwingUtilities.invokeLater(() -> {

                if (byeSent) {
                    JOptionPane.showMessageDialog(
                            this,
                            "bye 메시지를 보내 서버와의 연결이 종료되었습니다.");
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "서버와 연결이 종료되었습니다.");
                }

                dispose();
            });
        }
    }

    // 로그인 대화상자
    void showLoginDialog() {

        JTextField idField = new JTextField(15);
        JPasswordField pwField = new JPasswordField(15);

        JPanel panel = new JPanel(
                new GridLayout(2, 2, 5, 5));

        panel.add(new JLabel("아이디"));
        panel.add(idField);

        panel.add(new JLabel("비밀번호"));
        panel.add(pwField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "로그인",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {

            String id = idField.getText().trim();
            String pw = new String(
                    pwField.getPassword());

            if (id.isEmpty() || pw.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this, "ID와 PW를 입력하세요.");

                showLoginDialog();
                return;
            }

            userID = id;

            // 서버로 ID와 PW 전송
            out.println("AUTH|" + id + "|" + pw);

        } else {

            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

            dispose();
        }
    }

    // 채팅 GUI
    void showChatGUI() {

        setTitle("채팅 프로그램 - " + userID);

        setLayout(new BorderLayout(5, 5));

        // 채팅 내용 표시 영역
        chatArea = new JTextArea(20, 40);

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        // 스크롤바
        JScrollPane scrollPane = new JScrollPane(chatArea);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        add(scrollPane, BorderLayout.CENTER);

        // 메시지 입력 영역
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        inputField = new JTextField();
        sendButton = new JButton("전송");

        bottomPanel.add(
                inputField, BorderLayout.CENTER);

        bottomPanel.add(
                sendButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // 전송 버튼
        sendButton.addActionListener(
                e -> sendMessage());

        // Enter 키
        inputField.addActionListener(
                e -> sendMessage());

        setLocationRelativeTo(null);
        setVisible(true);

        inputField.requestFocus();
    }

    // 메시지 전송
    void sendMessage() {

        String msg = inputField.getText().trim();

        if (msg.isEmpty()) {
            inputField.requestFocus();
            return;
        }

        // bye 입력 시 서버에 bye를 전송
        if (msg.equalsIgnoreCase("bye")) {

            byeSent = true;

            // 서버에는 MSG|bye가 아닌 bye를 그대로 전송
            out.println("bye");

            appendMessage(userID + " : bye");
            appendMessage("[알림] 서버에 연결 종료를 요청했습니다.");

            inputField.setEnabled(false);
            sendButton.setEnabled(false);

            return;
        }

        // 일반 채팅 메시지
        out.println("MSG|" + msg);

        inputField.setText("");
        inputField.requestFocus();
    }

    // 채팅 내용 출력
    void appendMessage(String msg) {

        if (chatArea == null) {
            return;
        }

        chatArea.append(msg + "\n");

        // 마지막 메시지로 스크롤
        chatArea.setCaretPosition(
                chatArea.getDocument().getLength());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ChattingClient();
        });
    }
}