package com.stellarwind22.chatlink;

import org.apache.commons.collections4.BidiMap;
import org.apache.commons.collections4.bidimap.DualHashBidiMap;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

public class ServerSenderThread extends Thread {

    protected SSLServerSocket server;
    protected PrintWriter writer;
    protected BufferedReader reader;

    private final String senderName;
    private final Queue<String> queue;
    private final ChatRateLimiter discordLimiter;
    private final BidiMap<String, ServerReceiverThread> receiverThreads;
    private final Map<String, String> playerMap;

    public ServerSenderThread(String senderName, SSLSocketFactory factory, int port, Supplier<Integer> rateLimit) {
        super("CHATLINK-" + senderName.toUpperCase().trim().replace(' ', '-'));
        this.senderName = senderName;
        this.receiverThreads = new DualHashBidiMap<>();
        this.queue = new ConcurrentLinkedQueue<>();
        this.discordLimiter = new ChatRateLimiter(rateLimit);
        this.playerMap = new HashMap<>();
    }

    public String senderName() {
        return this.senderName;
    }

    public void connect(ServerReceiverThread receiver, String[] players) {
        var rName = receiver.getReceiverName();
        receiverThreads.put(rName, receiver);
        for(String player : players) {
            playerMap.put(player, rName);
        }
    }

    public void disconnect(ServerReceiverThread receiver) {
        receiver.disconnect();
        var rName = receiver.getReceiverName();
        receiverThreads.removeValue(receiver);
        while(playerMap.containsValue(rName)) {
            playerMap.remove(rName);
        }
    }

    public void queueMessages(String sender, String msg) {
        for(ServerReceiverThread receiverThread : receiverThreads.values()) {
            if(receiverThread.getReceiverName().equals(sender)) continue;

            receiverThread.queueMessage(sender, msg);
        }
        ChatLink.LOGGER.info("Queued MSG: \"{}\" sender: \"{}\" on: ALL", msg, sender);
    }

    public void queuePrivateMessage(String sender, String to, String msg) {
        if(playerMap.containsKey(to)) {
            var receiver = playerMap.get(to);

            if(receiverThreads.containsKey(receiver)) {
                receiverThreads.get(receiver).queuePrivateMessage(sender, to, msg);
                ChatLink.LOGGER.info("Queued MSG_PRV: \"{}\" to: \"{}\" on: \"{}\"", msg, to, receiver);
            } else {
                noReceiver(receiver);
            }

        } else {
            noPlayer(to);
        }
    }

    public void queuePrivatePlayerMessage(String sender, String to, String from, String msg) {
        if(playerMap.containsKey(to)) {
            var receiver = playerMap.get(to);

            if(receiverThreads.containsKey(receiver)) {

                receiverThreads.get(receiver).queuePrivatePlayerMessage(sender, to, from, msg);
                ChatLink.LOGGER.info("Queued MSG_PRV_PL: \"{}\" from \"{}\" to: \"{}\" on: \"{}\"", msg, from, to, receiver);
            } else {
                noReceiver(receiver);
            }

        } else {
            queuePrivateMessage(this.senderName, from, "Unable to find player \"" + to + "\".");
            noPlayer(to);
        }
    }

    private void noPlayer(String player) {
        ChatLink.LOGGER.info("Unable to find: \"{}\" on: ANY", player);
    }

    private void noReceiver(String receiver) {
        ChatLink.LOGGER.error("Unable to find: \"{}\" in receivers!", receiver);
    }

    @Override
    public void run() {

    }
}
