package com.stellarwind22.chatlink.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class ChatLinkConfig extends MidnightConfig {

    public static final String MAIN = "main";
    public static final String SERVER = "server";

    @Entry(category = MAIN) public static String server_ip = "127.0.0.1";
    @Entry(category = MAIN) public static int server_port = 23353;
    @Entry(category = MAIN, min = 1, max = 20) public static int rate_limit = 5;
    @Entry(category = MAIN) public static String message_format = "(%sender%): %message%";
    @Entry(category = MAIN) public static String player_message_format = "(%sender%): <%player%> %message%";

    @Comment(category = SERVER) public static Comment server_warning;
    @Entry(category = SERVER) public static String name = "myserver";
    @Entry(category = SERVER) public static String password = "serverpass";
}
