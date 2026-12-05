# ☕ Javap

### Java Application Programming · Course Practice

**자바프로그래밍응용** 수업에서 작성한 실습 코드를 날짜별로 정리한 저장소입니다. 클래스와 상속에서 시작해 Swing 화면 구성과 이벤트 처리, 컬렉션, 파일 입출력을 실습했습니다. 마지막 실습에서는 TCP 소켓과 스레드를 활용해 **여러 사용자가 접속할 수 있는 Swing 채팅 프로그램**을 구현했습니다.

![Java](https://img.shields.io/badge/Java-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java-Swing-555555?style=for-the-badge)
![TCP](https://img.shields.io/badge/TCP-Sockets-00599C?style=for-the-badge)
![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github)

---

## 📚 Learning Records

|        날짜         | 학습 주제                              | 대표 실습                                                                                  |
| :-----------------: | -------------------------------------- | ------------------------------------------------------------------------------------------ |
| [09/01](./day0901/) | 클래스, 생성자, 객체 생성              | [곡 정보 출력](./day0901/Song.java)                                                        |
| [09/08](./day0908/) | 상속과 메서드 재정의, 배열 처리        | [정렬 상태를 유지하는 배열 삽입](./day0908/SortedArray.java)                               |
| [09/15](./day0915/) | Swing 컨테이너, 배치 관리자            | [그리드 레이아웃](./day0915/GridLayoutEx.java)                                             |
| [09/22](./day0922/) | 이벤트 리스너, 마우스 이벤트           | [MouseAdapter 예제](./day0922/MouseAdapterEx.java)                                         |
| [09/29](./day0929/) | 버튼 이벤트와 컴포넌트 상태 갱신       | [버튼별 클릭 횟수 표시](./day0929/ClickCount.java)                                         |
| [10/06](./day1006/) | Swing 컴포넌트와 이벤트 처리           | [카드 교환 게임](./day1006/CardSwitchGame.java)                                            |
| [10/13](./day1013/) | 리스트·콤보박스·슬라이더, 수식 입력    | [Swing 계산기](./day1013/Calculator.java)                                                  |
| [10/27](./day1027/) | 객체 비교, 문자열, 래퍼 클래스         | [문자열 토큰 분리](./day1027/StringTokenizerEx.java)                                       |
| [11/03](./day1103/) | 제네릭, 컬렉션, 반복자                 | [토익 점수 관리](./day1103/ToeicScoreManager.java)                                         |
| [11/10](./day1110/) | Swing과 컬렉션 연동                    | [품목 선택 및 할인 계산](./day1110/Week11com.java)                                         |
| [11/24](./day1124/) | 파일 입출력, 로그인 UI, 소켓 통신 기초 | [로그인 실습](./day1124/LoginProgram.java) · [소켓 서버 예제](./day1124/ServerEx.java)     |
| [12/01](./day1201/) | 스레드와 다중 접속 채팅                | [채팅 서버](./day1201/ChatServer.java) · [Swing 클라이언트](./day1201/ChattingClient.java) |

## 🛠 Tech Stack

| 기술              | 적용 내용                                                                                            |
| ----------------- | ---------------------------------------------------------------------------------------------------- |
| Java              | 클래스와 상속, 예외 처리, 입출력 스트림을 활용한 실습                                                |
| Swing · AWT       | 배치 관리자와 이벤트 리스너를 활용한 데스크톱 UI 구현                                                |
| Java Collections  | `ArrayList`, `Vector`, `HashMap`을 활용한 데이터 관리, `ConcurrentHashMap`을 활용한 채팅 접속자 관리 |
| Java I/O · NIO    | UTF-8 계정 파일 읽기 및 소켓 스트림의 줄 단위 메시지 처리                                            |
| TCP 소켓 · 스레드 | `ServerSocket`과 `Socket`으로 통신하고, 접속별 처리와 클라이언트 메시지 수신을 별도 스레드로 실행    |

## 🚀 Applied Practice · Swing 채팅 프로그램

TCP 서버와 Swing 클라이언트로 구성된 채팅 프로그램입니다. 로그인한 사용자가 메시지를 보내면 서버가 접속 중인 사용자에게 전달합니다.

| 구현 항목       | 적용 내용                                                                                                                      |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| 다중 접속       | 서버가 연결마다 별도 스레드를 실행하고, `ConcurrentHashMap`으로 접속자를 관리해 같은 아이디의 중복 접속을 막습니다.            |
| 메시지 처리     | 로그인과 채팅 메시지를 구분해 처리하고, 채팅 및 입장·퇴장 알림을 접속자에게 전달합니다.                                        |
| Swing 화면 갱신 | 네트워크 수신은 별도 스레드에서 처리하고, 채팅 화면 갱신은 `SwingUtilities.invokeLater()`로 이벤트 디스패치 스레드에 넘깁니다. |
| 연결 종료       | `bye` 명령으로 연결 종료를 요청할 수 있으며, 서버는 종료된 연결을 접속자 목록에서 제거합니다.                                  |

[서버 소스](./day1201/ChatServer.java) · [클라이언트 소스](./day1201/ChattingClient.java)

## ▶️ Getting Started

JDK가 설치된 환경에서 저장소 최상위 폴더를 열고 원하는 예제를 컴파일합니다. Swing 예제는 GUI를 표시할 수 있는 데스크톱 환경에서 실행합니다.

```bash
javac -encoding UTF-8 -d out day0901/Song.java
java -cp out day0901.Song
```

### 채팅 프로그램 실행

1. `day1201/ChatServer.java`의 `USERS_FILE`을 자신의 환경에 맞는 경로로 수정합니다. 해당 경로에 UTF-8 `users.txt`를 만들고, 테스트 계정을 `아이디,비밀번호` 형식으로 한 줄에 하나씩 넣습니다. 여러 클라이언트를 테스트하려면 서로 다른 아이디를 준비합니다.
2. 저장소 최상위에서 서버와 클라이언트를 컴파일하고 서버를 실행합니다.

   ```bash
   javac -encoding UTF-8 -d out day1201/ChatServer.java day1201/ChattingClient.java
   java -cp out day1201.ChatServer
   ```

3. 같은 컴퓨터의 다른 터미널에서 클라이언트를 실행합니다. 기본 접속 주소는 `localhost:9999`입니다.

   ```bash
   java -cp out day1201.ChattingClient
   ```

> 이 채팅 프로그램은 로컬 실습용입니다. 계정 파일과 소켓 통신에 암호화를 적용하지 않았으므로 실제 계정이나 비밀번호를 사용하지 않습니다.
