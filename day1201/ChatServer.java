package day1201;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {

    static final int PORT = 9999;

    // 바탕화면의 users.txt 경로
    static final Path USERS_FILE = Paths.get("C:/Users/ella0/Desktop/users.txt");

    // 회원 정보 HashMap
    // Key: ID, Value: PW
    static HashMap<String, String> users = new HashMap<>();

    // 로그인한 사용자 관리
    static ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {

        // 1. 파일에서 회원 정보 읽기
        loadUsers();

        System.out.println("등록된 회원 수: " + users.size());

        // 2. 서버 실행
        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("채팅 서버 실행 중...");

            while (true) {

                Socket socket = server.accept();

                System.out.println("클라이언트 접속");

                ClientHandler client = new ClientHandler(socket);

                new Thread(client).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 회원 정보 파일 읽기
    static void loadUsers() {

        try (BufferedReader br = Files.newBufferedReader(
                USERS_FILE,
                StandardCharsets.UTF_8)) {

            String line;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", 2);

                if (data.length != 2) {
                    System.out.println(
                            "잘못된 회원 정보: " + line);
                    continue;
                }

                String id = data[0].trim();
                String pw = data[1].trim();

                if (!id.isEmpty() && !pw.isEmpty()) {
                    users.put(id, pw);
                }
            }

            System.out.println("회원 정보 읽기 완료");

        } catch (IOException e) {

            System.out.println(
                    "회원 정보 파일을 읽을 수 없습니다.");

            System.out.println(
                    "확인할 경로: " + USERS_FILE);

            e.printStackTrace();
        }
    }

    // 전체 사용자에게 메시지 전달
    static void broadcast(String message) {

        for (ClientHandler client : clients.values()) {
            client.send("CHAT|" + message);
        }
    }

    // 클라이언트 처리 클래스
    static class ClientHandler implements Runnable {

        Socket socket;

        BufferedReader in;
        PrintWriter out;

        String userID;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        // 클라이언트에게 메시지 전송
        synchronized void send(String msg) {

            if (out != null) {
                out.println(msg);
            }
        }

        @Override
        public void run() {

            try {

                in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8));

                out = new PrintWriter(
                        new OutputStreamWriter(
                                socket.getOutputStream(),
                                StandardCharsets.UTF_8),
                        true);

                // 1. 로그인 요청
                send("LOGIN_REQUEST");

                // 2. 로그인 인증
                while (true) {

                    String data = in.readLine();

                    if (data == null) {
                        return;
                    }

                    String[] login = data.split("\\|", 3);

                    if (login.length != 3 ||
                            !login[0].equals("AUTH")) {

                        send("LOGIN_FAIL|로그인 형식 오류");
                        continue;
                    }

                    String id = login[1];
                    String pw = login[2];

                    // 3. HashMap에서 ID/PW 확인
                    if (users.containsKey(id) &&
                            users.get(id).equals(pw)) {

                        // 중복 접속 검사
                        if (clients.putIfAbsent(id, this) != null) {

                            send("LOGIN_FAIL|이미 접속 중인 ID입니다.");
                            continue;
                        }

                        userID = id;

                        // 4. 인증 성공 신호
                        send("LOGIN_OK");

                        System.out.println(
                                id + " 로그인 성공");

                        broadcast(
                                "[알림] " + id + "님이 입장했습니다.");

                        break;

                    } else {

                        // 5. 인증 실패
                        send("LOGIN_FAIL|ID 또는 PW가 틀렸습니다.");
                    }
                }

                // 6. 채팅 메시지 수신
                String message;

                while ((message = in.readLine()) != null) {

                    String trimmedMessage = message.trim();

                    // bye 또는 MSG|bye를 받으면 연결 종료
                    if (trimmedMessage.equalsIgnoreCase("bye")
                            || trimmedMessage.equalsIgnoreCase("MSG|bye")) {

                        System.out.println(
                                userID + "님이 bye를 입력하여 연결을 종료합니다.");

                        break;
                    }

                    // 일반 채팅 메시지 처리
                    if (message.startsWith("MSG|")) {

                        String chat = message.substring(4);

                        broadcast(
                                userID + " : " + chat);
                    }
                }

            } catch (IOException e) {

                System.out.println(
                        userID + " 연결 종료");

            } finally {

                if (userID != null) {

                    clients.remove(userID, this);

                    broadcast(
                            "[알림] " + userID + "님이 퇴장했습니다.");
                }

                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}