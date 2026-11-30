package com.btrmod.network;

import com.btrmod.entity.BtrEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: "the rider pressed the fire button". Carries no data. */
public class ShootPacket {
    public ShootPacket() {
    }

    public static void encode(ShootPacket message, FriendlyByteBuf buffer) {
    }

    public static ShootPacket decode(FriendlyByteBuf buffer) {
        return new ShootPacket();
    }

    public static void handle(ShootPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null && sender.getVehicle() instanceof BtrEntity btr) {
                btr.fire(sender);
            }
        });
        context.setPacketHandled(true);
    }
}
