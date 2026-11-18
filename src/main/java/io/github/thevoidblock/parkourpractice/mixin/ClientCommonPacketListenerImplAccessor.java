package io.github.thevoidblock.parkourpractice.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ClientCommonPacketListenerImpl.class)
public interface ClientCommonPacketListenerImplAccessor {
    @Accessor
    WorldSessionTelemetryManager getTelemetryManager();

    @Accessor
    Screen getPostDisconnectScreen();

    @Accessor
    Map<Identifier, byte[]> getServerCookies();

    @Accessor
    Map<String, String> getCustomReportDetails();

    @Accessor
    boolean getSeenInsecureChatWarning();
}
