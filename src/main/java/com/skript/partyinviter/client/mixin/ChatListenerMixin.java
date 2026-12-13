package com.skript.partyinviter.client.mixin;

import com.skript.partyinviter.client.PartyChatProcessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(EnvType.CLIENT)
@Mixin({ChatComponent.class})
public abstract class ChatListenerMixin {
   @ModifyVariable(
      method = {"addMessage"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private Component partyinviter$rewriteChat(Component msg) {
      return PartyChatProcessor.process(msg, null, false);
   }
}
