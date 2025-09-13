package com.stellarwind22.chatlink;

import com.google.common.hash.HashCode;
import com.stellarwind22.chatlink.config.ChatLinkConfig;
import com.stellarwind22.chatlink.event.LChatEvent;
import com.stellarwind22.chatlink.event.LinkedEvent;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.ChatEvent;
import net.minecraft.network.chat.Component;
import org.apache.commons.cli.*;
import org.apache.commons.collections4.BidiMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.*;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.util.List;
import java.util.Scanner;

public class ChatLink {

    //Common
    public static final String MOD_ID = "chatlink";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final char SC = '␂';
    public static final String SS = String.valueOf(SC);

    //Standalone
    protected static int port;
    protected static String passHash;
    protected static boolean useDiscord;
    protected static String token = "";
    protected static ServerSenderThread senderThread;
    protected static BidiMap<String, ServerReceiverThread> receiverThreads;

    private static String senderName = "ChatLink";
    private static boolean stop = false;
    private static final String STOP_CMD = "stop";

    //Mod
    protected static String clientName;
    protected static ClientChatThread clientChatThread = null;

    public static void main(String[] args) {
        Options options = new Options();
        options.addOption(Option.builder("port").hasArg().desc("Server port").type(Integer.class).build());
        options.addOption(Option.builder("password").hasArg().desc("Server password").type(String.class).build());
        options.addOption(Option.builder("token").hasArg().desc("Discord bot token").type(String.class).optionalArg(true).build());
        options.addOption(Option.builder("name").hasArg().desc("Name of chatlink").type(String.class).optionalArg(true).build());

        CommandLineParser parser = new DefaultParser();

        try {
            CommandLine cmd = parser.parse(options, args);

            port = Integer.parseInt(cmd.getOptionValue("port"));
            passHash = HashCode.fromString(cmd.getOptionValue("password")).toString();
            useDiscord = cmd.hasOption("token");
            token = cmd.getOptionValue("token");

            if(cmd.hasOption("name")) {
                senderName = cmd.getOptionValue("name");
            }

        } catch (ParseException e) {
            System.err.println(e.getMessage());
            System.exit(-1);
        }

        LOGGER.info("ChatLink server running on: {}", port);

        while(!stop) {
            Scanner scanner = new Scanner(System.in);
            String raw_inp = "";
            String inp = "";
            if(scanner.hasNext()) {
                raw_inp = scanner.nextLine().strip();
                inp = raw_inp.toLowerCase().strip();
            }

            //Stop
            if(inp.startsWith("stop")) stop = true;

            //Say
            if(inp.startsWith("say")) {
                var s_raw = raw_inp.split(" ");

                if(s_raw.length > 1) {
                    StringBuilder msg = new StringBuilder();
                    for(int i = 1; i < s_raw.length; i++) {
                        msg.append(s_raw[i]);
                    }
                    senderThread.queueMessages(senderThread.senderName(), msg.toString());
                }
            }
        }
    }

    public static void initMod() {

        SSLSocketFactory factory = null;
        clientName = ChatLinkConfig.name;

        try {
            SSLContext ctx;
            KeyManagerFactory kmf;
            KeyStore ks;
            char[] passphrase = HashCode.fromString(ChatLinkConfig.password).toString().toCharArray();

            ctx = SSLContext.getInstance("TLS");
            kmf = KeyManagerFactory.getInstance("SunX509");
            ks = KeyStore.getInstance("JKS");

            ks.load(new FileInputStream("keys"), passphrase);

            kmf.init(ks, passphrase);
            ctx.init(kmf.getKeyManagers(), null, new SecureRandom());

            factory = ctx.getSocketFactory();

            clientChatThread = new ClientChatThread(factory, clientName, () -> ChatLinkConfig.rate_limit, ChatLinkConfig.server_ip, ChatLinkConfig.server_port);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        if(clientChatThread != null) {
            ChatEvent.RECEIVED.register(((player, message) -> {
                var isPlayer = player != null;

                var playerName = "";
                if(isPlayer) playerName = player.getDisplayName().toString();

                LinkedEvent.Result r = LChatEvent.RECEIVED.invoker().onReceive(ChatLinkConfig.name, isPlayer, playerName, componentToString(message));
                if(!r.passing()) {
                    return EventResult.interrupt(true);
                }

                return EventResult.pass();
            }));

            LChatEvent.RECEIVED.register(((client, isPlayer, sender, message) -> {
                clientChatThread.sendMessage(sender, message);
                return LinkedEvent.Result.pass();
            }));

            clientChatThread.start();
        }
    }

    private static String componentToString(Component message) {
        return message.getString();
    }

    public static String cntPlrString(String receiver, String[] players) {
        return "CNT-PLR" + SC + receiver + SC + String.join(",", List.of(players));
    }

    public static String cntString(String receiver) {
        return "CNT" + SC + receiver;
    }

    public static String dctString() {
        return "DCT";
    }

    public static String err(String error) {
        return "ERR" + SC + error;
    }

    public static String msgString(String sender, String msg) {
        return "MSG" + SC + sender + SC + msg.replace(SS, "");
    }

    public static String msgPrvString(String sender, String to, String msg) {
        return "MSG-PRV" + SC + sender + SC + to.replace(SS, "") + SC + msg.replace(SS, "");
    }

    public static String msgPrvPlrString(String sender, String to, String from, String msg) {
        return "MSG-PRV-PLR" + SC + sender + SC + to.replace(SS, "") + SC + from + SC + msg.replace(SS, "");
    }
}
