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

package com.nhnacademy.http;

import com.nhnacademy.http.channel.HttpJob;
import com.nhnacademy.http.channel.RequestChannel;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;


@Slf4j
public class SimpleHttpServer {

    private final int port;
    private static final int DEFAULT_PORT=8080;

    private final RequestChannel requestChannel;

    public SimpleHttpServer(){
        this(DEFAULT_PORT);
    }
    private WorkerThreadPool workerThreadPool;

    public SimpleHttpServer(int port) {
        if(port<=0){
            throw new IllegalArgumentException(String.format("Invalid Port:%d",port));
        }
        this.port = port;
        //TODO#10 RequestChannel() 초기화 합니다.
        // 서버(producer)와 WorkerThread(consumer)가 작업을 주고받는 공유 큐입니다.
        requestChannel = new RequestChannel();

        //TODO#11 workerThreadPool 초기화 합니다.
        // 같은 requestChannel을 넘겨야 서버가 넣은 작업을 WorkerThread들이 꺼내갈 수 있습니다.
        workerThreadPool = new WorkerThreadPool(requestChannel);
    }

    public void start(){
        //TODO#12 workerThreadPool을 시작 합니다.
        // 요청을 받기 전에 WorkerThread들을 미리 실행해서 작업 대기 상태로 만듭니다.
        workerThreadPool.start();

        // 8080 고정이 아니라 생성자에서 받은 port를 사용해야 SimpleHttpServer(9999) 같은 설정이 적용됩니다.
        try(ServerSocket serverSocket = new ServerSocket(port);){
            while(true){
                Socket client = serverSocket.accept();
                //TODO#13 Queue(requestChannel)에 HttpJob 객체를 배치 합니다.
                // main thread는 큐에 넣기만 하고 바로 다음 accept()로 돌아갑니다. 실제 응답은 WorkerThread가 처리합니다.
                requestChannel.addHttpJob(new HttpJob(client));
            }
        }catch (IOException e){
            log.error("server error:{}",e);
        }
    }
}