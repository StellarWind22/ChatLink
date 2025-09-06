package com.stellarwind22.chatlink;

import net.minecraft.resources.ResourceLocation;
import org.apache.commons.cli.*;

public class ChatLink {

    public static final String MOD_ID = "chatlink";

    public static final ResourceLocation LINKED_CHAT_MESSAGE = ResourceLocation.fromNamespaceAndPath(MOD_ID, "linked_chat_message");

    protected static int port;
    protected static String passHash;
    protected static boolean useDiscord;
    protected static String token;

    public static int main(String[] args) {
        Options options = new Options();
        options.addOption(Option.builder("port").hasArg().desc("Server port").type(Integer.class).build());
        options.addOption(Option.builder("password").hasArg().desc("Server password").type(String.class).build());
        options.addOption(Option.builder("token").hasArg().desc("Discord bot token").optionalArg(true).build());

        CommandLineParser parser = new DefaultParser();

        try {
            CommandLine cmd = parser.parse(options, args);

            port = Integer.parseInt(cmd.getOptionValue("port"));
            passHash = cmd.getOptionValue("password");
            useDiscord = cmd.hasOption("token");
            token = cmd.getOptionValue("token");

        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        return 0;
    }

    public static void initMod() {

    }
}
