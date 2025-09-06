package com.stellarwind22.chatlink.event;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public interface ChatEvent {

    Event<AsyncChat> ASYNC_CHAT = EventFactory.createEventResult();

    interface AsyncChat {
        EventResult onAsyncChat(ServerLevel level, ServerPlayer player, Component message);
    }
}
