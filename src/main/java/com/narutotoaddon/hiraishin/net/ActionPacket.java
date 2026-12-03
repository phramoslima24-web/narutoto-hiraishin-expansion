package com.narutotoaddon.hiraishin.net;

import com.narutotoaddon.hiraishin.logic.HiraishinAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: pede uma acao. O servidor valida TUDO (nivel, chakra, recarga, alcance, permissao). */
public class ActionPacket {
    public static final int MARK = 0;
    public static final int TELEPORT = 1;
    public static final int NEXT = 2;
    public static final int PREV = 3;
    public static final int DORAI = 4;
    public static final int REMOVE = 5;
    public static final int MANUAL_UNLOCK = 10;
    public static final int MANUAL_KIT = 11;
    public static final int MANUAL_ALL = 12;

    private final int action;

    public ActionPacket(int action) {
        this.action = action;
    }

    public static void encode(ActionPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.action);
    }

    public static ActionPacket decode(FriendlyByteBuf buf) {
        return new ActionPacket(buf.readVarInt());
    }

    public static void handle(ActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer sender = c.getSender();
            if (sender != null) {
                HiraishinAbilities.handleAction(sender, msg.action);
            }
        });
        c.setPacketHandled(true);
    }
}
