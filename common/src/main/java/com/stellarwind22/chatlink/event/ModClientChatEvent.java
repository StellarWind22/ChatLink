package com.stellarwind22.chatlink.event;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;

public interface ModClientChatEvent {

    Event<ModClientChat> ON_CHAT = EventFactory.createEventResult();

    interface ModClientChat {
        EventResult onChat(String player, String message);
    }
}
