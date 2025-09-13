package com.stellarwind22.chatlink;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;

public class ChatRateLimiter {

    final Supplier<Integer> limit;
    final Queue<Long> log = new ConcurrentLinkedDeque<>();

    public ChatRateLimiter(Supplier<Integer> limit) {
        this.limit = limit;
    }

    public boolean canSend() {
        long time = System.currentTimeMillis();

        //Remove expired timestamps
        while(!log.isEmpty() && time - log.peek() > 1000) {
            log.poll();
        }

        //If below current limit allow
        if(log.size() < limit.get()) {
            log.offer(time); //Record allowed request
            return true;
        }

        return false;
    }
}
