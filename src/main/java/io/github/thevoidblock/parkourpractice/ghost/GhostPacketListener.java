package io.github.thevoidblock.parkourpractice.ghost;

import com.mojang.authlib.GameProfile;
import io.github.thevoidblock.parkourpractice.mixin.ClientCommonPacketListenerImplAccessor;
import io.github.thevoidblock.parkourpractice.mixin.ClientPacketListenerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.protocol.Packet;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class GhostPacketListener extends ClientPacketListener {
    public GhostPacketListener(Minecraft client, ClientPacketListener handler) {
        super(
                client,
                handler.getConnection(),
                new CommonListenerCookie(
                        ((ClientPacketListenerAccessor) handler).getLevelLoadTracker(),
                        new GameProfile(UUID.randomUUID(), "Parkour Practice by Ghost", handler.getLocalGameProfile().properties()),
                        ((ClientCommonPacketListenerImplAccessor) handler).getTelemetryManager(),
                        handler.registryAccess(),
                        handler.enabledFeatures(),
                        handler.serverBrand(),
                        handler.getServerData(),
                        ((ClientCommonPacketListenerImplAccessor) handler).getPostDisconnectScreen(),
                        ((ClientCommonPacketListenerImplAccessor) handler).getServerCookies(),
                        client.gui.hud.getChat().storeState(),
                        ((ClientCommonPacketListenerImplAccessor) handler).getCustomReportDetails(),
                        handler.serverLinks(),
                        handler.getSeenPlayers(),
                        ((ClientCommonPacketListenerImplAccessor) handler).getSeenInsecureChatWarning(),
                        handler.commandSuggestions()
                )
        );
    }

    @Override
    public boolean hasClientLoaded() {
        return true;
    }

    @Override
    public void send(@NonNull Packet<?> packet) {}
}
