package com.stellarwind22.chatlink;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;

public class ClientChatThread extends Thread{

    protected SSLSocket client;
    protected PrintWriter writer;
    protected BufferedReader reader;

    private final String sendName;
    private final Queue<String> queue;
    private final ChatRateLimiter rateLimiter;

    private boolean stop;

    ClientChatThread(SSLSocketFactory factory, String name, Supplier<Integer> rateLimit, String ip, int port) throws IOException {
        super("CHATLINK-SENDER");
        this.sendName = name;
        client = (SSLSocket) factory.createSocket(ip, port);
        this.queue = new ConcurrentLinkedDeque<>();
        this.rateLimiter = new ChatRateLimiter(rateLimit);
    }

    public void clearQueue() {
        while(!queue.isEmpty()) queue.poll();
    }

    public void connect() {
        clearQueue();
        queue.offer(ChatLink.cntString(sendName));
    }

    public void disconnect() {
        queue.offer(ChatLink.dctString());
        stop = true;
    }

    public void sendMessage(String sender, String msg) {
        queue.offer(ChatLink.msgString(sender, msg));
    }

    public void sendPrivateMessage(String player, String msg) {
        queue.offer("MSG_PRV" + ChatLink.SC + player + ChatLink.SC + msg);
    }

    @Override
    public void run() {

        try {
            client.startHandshake();

            writer = new PrintWriter(new BufferedWriter(
                    new OutputStreamWriter(
                            client.getOutputStream()
                    )
            ));

        } catch (IOException e) {
            System.out.println(e.getMessage());
            stop = true;
        }

        while(!stop) {

            if(rateLimiter.canSend() && !queue.isEmpty()) {
                var msg = queue.poll();
                writer.println(msg);
                writer.println();
                writer.flush();
            }
        }
    }
}
