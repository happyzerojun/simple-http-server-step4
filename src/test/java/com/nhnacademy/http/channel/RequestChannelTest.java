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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.function.Try;
import org.junit.platform.commons.util.ReflectionUtils;

import java.util.Queue;

@Slf4j
class RequestChannelTest {
    @Test
    @DisplayName("default queueSize : 10")
    void constructorTest1() throws Exception {
        RequestChannel requestChannel = new RequestChannel();

        Try<Object> readFieldValue = ReflectionUtils.tryToReadFieldValue(RequestChannel.class, "queueSize", requestChannel);
        long queueSize = (long) readFieldValue.get();

        //TODO#113 기본 생성자를 이용해서 생성된 requestChannel의 queueSize가 10인지 검증 합니다.
        // 기본 생성자는 QUEUE_MAX_SIZE(10)를 사용합니다.
        Assertions.assertEquals(10, queueSize);
    }

    @Test
    @DisplayName("queueSize=-5")
    void constructorTest2(){
        //TODO#114 RequestChannel 객체 생성시 queueSize -5 이면 IllegalArgumentException 발생하는지 검증 합니다.
        Assertions.assertThrows(IllegalArgumentException.class, ()->{
            new RequestChannel(-5);
        });
    }

    @Test
    @DisplayName("addRequest : 5 times")
    void addRequest_5_times() throws Exception {
        RequestChannel requestChannel = new RequestChannel();
        //TODO#115 requestChannel에 5개의 아무것도 실행하지 않는 작업을(Executable) 등록 합니다. Executable : ()->{} 사용합니다.
        // Executable은 메서드가 하나뿐인 인터페이스라서 ()->{} 람다로 구현할 수 있습니다.
        // 5개 < queueSize(10) 이므로 대기 없이 바로 추가됩니다.
        for(int i=0; i<5; i++){
            requestChannel.addHttpJob(()->{});
        }

        Try<Object> readFieldValue = ReflectionUtils.tryToReadFieldValue(RequestChannel.class, "requestQueue", requestChannel);
        Queue queue = (Queue) readFieldValue.get();

        Assertions.assertEquals(5,queue.size());
    }
    @Test
    @DisplayName("addRequest : 11 times, waiting")
    void addRequest_11tiems() throws Exception {

        RequestChannel requestChannel = new RequestChannel(10);

        //TODO#116 requestChannel에 11개의 빈 작업을 등록하는 thread를 구현 하세요. 빈 작업: ()->{}
        // 10개까지는 바로 들어가고, 11번째에서 큐가 가득 차 wait() 상태로 멈춥니다.
        // (테스트 마지막 thread.interrupt()로 대기가 풀리면 RuntimeException이 발생하므로 잡아서 종료합니다)
        Thread thread = new Thread(()->{
            try {
                for(int i=0; i<11; i++){
                    requestChannel.addHttpJob(()->{});
                }
            } catch (RuntimeException e) {
                log.debug("addHttpJob interrupted : {}", e.getMessage());
            }
        });

        thread.start();
        Thread.sleep(2000);

        Try<Object> readFieldValue = ReflectionUtils.tryToReadFieldValue(RequestChannel.class, "requestQueue", requestChannel);
        Queue queue = (Queue) readFieldValue.get();

        //requestChannel의 queueSize =10, 11번재 executable 객체를 추가할 수 없어 대기 함니다.
        log.debug("11-queueSize:{}",queue.size());
        Assertions.assertEquals(10,queue.size());
        thread.interrupt();
    }

    @Test
    @DisplayName("getRequest, from queue(size:5)")
    void getRequest() throws Exception {
        RequestChannel requestChannel = new RequestChannel(10);
        for(int i=1; i<=5; i++){
            requestChannel.addHttpJob(()->{});
        }
        //TODO#117 requestChannel 작업을 할당 받아 실행 하세요.
        // getHttpJob()으로 하나를 꺼내면(poll) 큐에서 제거되어 5 -> 4개가 됩니다.
        Executable executable = requestChannel.getHttpJob();
        executable.execute();

        Try<Object> readFieldValue = ReflectionUtils.tryToReadFieldValue(RequestChannel.class, "requestQueue", requestChannel);
        Queue queue = (Queue) readFieldValue.get();

        log.debug("queue-size:{}",queue.size());

        Assertions.assertEquals(4,queue.size());
    }

    @Test
    @DisplayName("getRequest from empty queue")
    void getRequest_from_empty_queue() throws InterruptedException {
        RequestChannel requestChannel = new RequestChannel(10);

        Thread thread = new Thread(()->{
            requestChannel.getHttpJob();
        });
        thread.setName("my-thread");
        thread.start();

        Thread.sleep(2000);

        log.debug("{} : {}", thread.getName(),thread.getState());

        //TODO#118 thread의 상태가 WAITING 상태인지 검증 합니다.
        // 빈 큐에서 getHttpJob()을 호출하면 wait()로 대기 -> 시간 제한 없는 wait()는 WAITING 상태입니다.
        // (sleep(ms)/wait(ms)처럼 시간을 주면 TIMED_WAITING, synchronized lock을 기다리면 BLOCKED)
        Assertions.assertEquals(Thread.State.WAITING, thread.getState());

        thread.interrupt();
    }
}