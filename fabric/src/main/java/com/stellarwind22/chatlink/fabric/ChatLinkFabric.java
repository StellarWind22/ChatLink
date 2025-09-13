package com.stellarwind22.chatlink.fabric;

import com.stellarwind22.chatlink.ChatLink;
import net.fabricmc.api.ModInitializer;

public final class ChatLinkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ChatLink.initMod();
    }
}
