package com.stellarwind22.chatlink.event;

public interface LChatEvent {

    LinkedEvent<Received> RECEIVED = LinkedEvent.Factory.create();

    interface Received {
        LinkedEvent.Result onReceive(String client, boolean isPlayer, String player, String message);
    }
}
