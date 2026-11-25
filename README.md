<div align="center">
  <img width="160" height="160" alt="서버 캐릭터 4단계" src="images/logo.png" />
  <h1>simple-http-server step4</h1>
  <p><strong>요청 채널과 워커 스레드 풀</strong></p>
  <p>요청을 `RequestChannel`에 담고 워커 스레드 풀이 꺼내 처리하는 HTTP 서버입니다.<br/>
  Java 소켓으로 HTTP 서버를 단계별로 구현하는 수업 과제의 4단계입니다.<br/>
  📅 <b>개발 기간</b> : 2026.10.15</p>
</div>

## 구현 내용

- `RequestChannel`이 `Executable` 작업을 큐(기본 최대 10개)에 담고, 가득 차거나 비면 `wait()`·`notifyAll()`로 대기합니다.
- `WorkerThreadPool`이 기본 5개 스레드(`thread-1`~`thread-5`)를 만들고, `stop()`에서 interrupt 후 `join`합니다.
- `HttpJob`이 요청을 읽고 처리한 스레드 이름이 들어간 `hello java` 응답을 보냅니다.
- `SimpleHttpServer`는 연결을 받아 `HttpJob`을 채널에 넣기만 합니다.

## 화면

서버를 띄우고 브라우저에서 확인한 결과입니다.

| /index.html 요청: 처리한 스레드 이름과 함께 응답 |
|---|
| <img alt="/index.html 요청: 처리한 스레드 이름과 함께 응답" src="images/screen-index-html.png" /> |

## Tech Stacks

| 구분 | 기술 스택 |
|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=flat) ![Logback](https://img.shields.io/badge/Logback-1D1D1D?style=flat) |

## 디렉터리 구조

`src/main/java/com/nhnacademy/` 아래입니다.

| 경로 | 내용 |
|---|---|
| `App.java` | 서버 시작 |
| `http/SimpleHttpServer.java` | 연결 수락, 채널에 작업 등록 |
| `http/WorkerThreadPool.java` | 워커 스레드 생성·종료 |
| `http/HttpRequestHandler.java` | 채널에서 작업을 꺼내 실행 |
| `http/channel/` | `RequestChannel`, `HttpJob`, `Executable` |

테스트는 `src/test/java`에 있습니다. `RequestChannelTest`, `WorkerThreadPoolTest`, `HttpRequestHandlerTest`.

## 실행 방법

Java 21과 Maven이 필요합니다.

```bash
mvn test
```

`App` 클래스의 `main`을 실행하면 서버가 8080 포트에서 시작합니다.
