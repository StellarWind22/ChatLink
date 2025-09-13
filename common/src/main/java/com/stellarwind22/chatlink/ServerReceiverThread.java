package com.stellarwind22.chatlink;

import javax.net.ssl.SSLSocket;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

public class ServerReceiverThread extends Thread {

    private final ServerSenderThread owner;
    private final String receiveName;
    private final SSLSocket client;
    private final Queue<String> queue;
    private final ChatRateLimiter sendLimiter;
    private final ChatRateLimiter recieveLimiter;

    private PrintWriter writer;
    private BufferedReader reader;

    public ServerReceiverThread(ServerSenderThread owner, String receiveName, SSLSocket client, Supplier<Integer> sendLimit, Supplier<Integer> receiveLimit) {
        super("CHATLINK-RECEIVER-" + receiveName.toUpperCase().strip().replace(' ', '-'));
        this.owner = owner;
        this.receiveName = receiveName;
        this.client = client;
        this.queue = new ConcurrentLinkedQueue<>();
        this.sendLimiter = new ChatRateLimiter(sendLimit);
        this.recieveLimiter = new ChatRateLimiter(receiveLimit);
    }

    public String getReceiverName() {
        return this.receiveName;
    }

    public void disconnect() {

    }

    public void queueMessage(String sender, String msg) {

    }

    public void queuePrivatePlayerMessage(String sender, String from, String to, String msg) {

    }

    public void queuePrivateMessage(String sender, String to, String msg) {

    }

    @Override
    public void run() {

    }
}
