/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http.channel;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
public class HttpJob implements Executable {
    private final Socket client;
    private static final String CRLF="\r\n";

    public HttpJob(Socket client) {
        if(Objects.isNull(client)){
            throw new IllegalArgumentException("client Socket is null");
        }
        this.client = client;
    }

    public Socket getClient() {
        return client;
    }

    @Override
    public void execute(){

        //TODO#23 HttpJob는 execute() method를 구현 합니다. step2~3 참고하여 구현합니다.
        //<html><body><h1>thread-0:hello java</h1></body>
        //<html><body><h1>thread-1:hello java</h1></body>
        //<html><body><h1>thread-2:hello java</h1></body>
        //....

        // try-with-resources로 응답 후 socket과 stream이 자동으로 닫힙니다. (Connection: close)
        try(client;
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))
        ){
            // 1. 요청 읽기: request line + header를 빈 줄(header 끝) 또는 연결 종료(null)까지 읽습니다.
            StringBuilder requestBuilder = new StringBuilder();
            String line;
            while((line = bufferedReader.readLine()) != null && !line.isEmpty()){
                requestBuilder.append(line).append(CRLF);
            }
            log.debug("request:{}", requestBuilder);

            // 2. 응답 body: 이 작업을 실행하는 WorkerThread의 이름(thread-1, thread-2 ...)을 넣습니다.
            String responseBody = String.format("<html><body><h1>%s:hello java</h1></body></html>", Thread.currentThread().getName());

            // 3. 응답 header: 상태줄 + header들 + 빈 줄(CRLF)
            //    Content-Length는 글자 수가 아니라 UTF-8 기준 byte 수입니다.
            StringBuilder responseHeader = new StringBuilder();
            responseHeader.append("HTTP/1.0 200 OK").append(CRLF);
            responseHeader.append("Server: HTTP server/0.1").append(CRLF);
            responseHeader.append("Content-Type: text/html; charset=UTF-8").append(CRLF);
            responseHeader.append("Connection: close").append(CRLF);
            responseHeader.append(String.format("Content-Length: %d", responseBody.getBytes(StandardCharsets.UTF_8).length)).append(CRLF);
            responseHeader.append(CRLF);

            // 4. header -> body 순서로 버퍼에 쓰고 flush()로 실제 전송합니다.
            bufferedWriter.write(responseHeader.toString());
            bufferedWriter.write(responseBody);
            bufferedWriter.flush();

            log.debug("header:{}", responseHeader);
            log.debug("body:{}", responseBody);
        } catch (IOException e) {
            log.error("httpJob error:{}", e.getMessage(), e);
        }
    }
}
