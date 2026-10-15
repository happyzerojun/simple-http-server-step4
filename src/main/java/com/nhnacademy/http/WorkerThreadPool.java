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

import com.nhnacademy.http.channel.RequestChannel;

import java.util.Objects;

public class WorkerThreadPool {
    private final int poolSize;

    private final static int DEFAULT_POOL_SIZE=5;

    private final Thread[] workerThreads;
    private final RequestChannel requestChannel;

    public WorkerThreadPool(RequestChannel requestChannel){
        this(DEFAULT_POOL_SIZE, requestChannel);
    }
    public WorkerThreadPool(int poolSize, RequestChannel requestChannel) {
        //TODO#1 poolSize <1 다면 IllegalArgumentException이 발생합니다. 적절히 ErrorMessage를 작성하세요
        // 일할 thread가 0개 이하이면 요청을 처리할 수 없습니다.
        if(poolSize < 1){
            throw new IllegalArgumentException(String.format("poolSize must be greater than 0 : %d", poolSize));
        }

        //TODO#2 requestChannel null check. 적절히 ErrorMessage를 작성하세요
        // 작업을 꺼내올 큐가 없으면 WorkerThread가 할 일이 없습니다.
        if(Objects.isNull(requestChannel)){
            throw new IllegalArgumentException("requestChannel is null");
        }

        //TODO#3 pooSize, requestChannel 초기화
        this.poolSize = poolSize;
        this.requestChannel = requestChannel;

        //TODO#4 requestChannel을 이용하여 httpRequestHandler 객체를 생성 합니다.
        // HttpRequestHandler는 상태(필드)가 requestChannel뿐이고, 동기화는 RequestChannel이 담당하므로
        // Runnable 하나를 여러 thread가 공유해도 안전합니다.
        HttpRequestHandler httpRequestHandler = new HttpRequestHandler(this.requestChannel);

        //TODO#5 workerThreads를 초기화 합니다. poolSize 만큼 Thread를 생성 합니다.
        workerThreads = new Thread[poolSize];

        for(int i=0; i<poolSize; i++){
            //TODO#6 workerThread 생성및 이름 설정 :  thread-1,thread-2, thread-3 ...
            // 이름이 HttpJob 응답 body에 "thread-1:hello java" 형태로 들어갑니다.
            workerThreads[i] = new Thread(httpRequestHandler);
            workerThreads[i].setName(String.format("thread-%d", i + 1));
        }
    }
    public synchronized void start(){
        //TODO#7 workerThreads에 초가화된 모든 Thread를 start 합니다.
        // start()를 호출해야 새 thread가 만들어져 run()이 실행됩니다. (run() 직접 호출은 현재 thread에서 실행됨)
        for(Thread workerThread : workerThreads){
            workerThread.start();
        }
    }

    public synchronized void stop(){

        /*TODO#8 interrupt()를 실행해서 thread를 종료 합니다.
            - thread가 종료되는 과정에서 동기화 되어야 합니다.
         */
        // getHttpJob()의 wait()에서 대기 중인 thread는 interrupt()로 InterruptedException이 발생하여 깨어나고,
        // HttpRequestHandler가 인터럽트 상태를 복구해 while 루프를 빠져나갑니다.
        // 메서드가 synchronized이므로 start()/stop()이 동시에 실행되지 않습니다.
        for(Thread workerThread : workerThreads){
            if(workerThread.isAlive()){
                workerThread.interrupt();
            }
        }

        //TODO#9 join()를 호출해서 모든 thread가 종료될 떄 까지 대기 합니다.
        // join()은 해당 thread가 끝날(TERMINATED) 때까지 호출한 thread를 대기시킵니다.
        for(Thread workerThread : workerThreads){
            try {
                workerThread.join();
            } catch (InterruptedException e) {
                // stop()을 호출한 thread 자신이 인터럽트되면 상태를 복구하고 대기를 중단합니다.
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
