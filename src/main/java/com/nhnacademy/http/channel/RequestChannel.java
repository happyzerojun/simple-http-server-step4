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

import java.util.LinkedList;
import java.util.Queue;

public class RequestChannel {
    private final Queue<Executable> requestQueue;
    private static final long QUEUE_MAX_SIZE = 10;

    private final long queueSize;

    public RequestChannel() {
        this(QUEUE_MAX_SIZE);
    }

    public RequestChannel(long queueSize){
        //TODO#16 queueSize < 0  IllegalArgumentException 발생 합니다. 적절히 Error Message를 작성하세요.

        // 크기가 0인 큐는 아무것도 넣을 수 없어 addHttpJob()이 영원히 대기하므로 0도 함께 막습니다.
        if(queueSize <= 0){
            throw new IllegalArgumentException(String.format("queueSize must be greater than 0 : %d", queueSize));
        }

        //TODO#17 queueSize, requestQueue를 초기화 합니다.
        // FIFO(먼저 들어온 작업이 먼저 나감) 순서로 작업을 보관하기 위해 LinkedList를 사용합니다.
        this.queueSize = queueSize;
        this.requestQueue = new LinkedList<>();
    }

    public synchronized void addHttpJob(Executable executable){
         /* TODO#18 queueSize >= MAX_QUEUE_SIZE 대기 합니다.
            즉 queue에 데이터가 소비될 때 까지 client Socket을 Queue에 등록하는 작업을 대기 합니다.
        */
        // 큐가 가득 차면 consumer가 꺼내갈 때까지 wait() (깨어난 뒤에도 조건을 다시 확인하려고 if가 아닌 while 사용)
        while(requestQueue.size() >= queueSize){
            try {
                wait();
            } catch (InterruptedException e) {
                // RuntimeException(e)의 message는 "java.lang.InterruptedException"이 되므로
                // HttpRequestHandler의 catch에서 인터럽트로 인식하고 thread를 종료할 수 있습니다.
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        //TODO#19 requestQueue에 executable를 추가 합니다.
        requestQueue.add(executable);

        //TODO#20 대기하고 있는 Thread를 깨웁니다.
        // 큐가 비어서 getHttpJob()에서 대기 중인 consumer(WorkerThread)를 깨웁니다.
        notifyAll();
    }

    public synchronized Executable getHttpJob(){

        //TODO#21 requestQueue가 비어 있다면 대기 합니다.
        // 꺼낼 작업이 없으면 producer가 추가할 때까지 wait() -> 이때 thread 상태는 WAITING
        while(requestQueue.isEmpty()){
            try {
                wait();
            } catch (InterruptedException e) {
                // WorkerThreadPool.stop()의 interrupt()로 깨어나면 예외를 던져 작업 루프를 끝냅니다.
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }

        //TODO#22 대기하고 있는 Thread를 깨우고, requestQueue에서 Executable을 반환 합니다.
        // 큐가 가득 차서 addHttpJob()에서 대기 중인 producer를 깨우고, 가장 먼저 들어온 작업을 꺼냅니다.
        // (synchronized 메서드가 끝나야 lock이 풀리므로 poll() 전에 notifyAll()을 호출해도 안전합니다)
        notifyAll();
        return requestQueue.poll();
    }
}
