package com.stellarwind22.chatlink.neoforge;

import com.stellarwind22.chatlink.ChatLink;
import net.neoforged.fml.common.Mod;

@Mod(ChatLink.MOD_ID)
public final class ChatLinkNeoForge {
    public ChatLinkNeoForge() {
        // Run our common setup.
        ChatLink.initMod();
    }
}
