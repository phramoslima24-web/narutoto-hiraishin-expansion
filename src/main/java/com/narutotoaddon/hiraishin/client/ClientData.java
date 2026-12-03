package com.narutotoaddon.hiraishin.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** Copia local (somente leitura) do estado enviado pelo servidor. Sem referencias a classes exclusivas do cliente. */
public final class ClientData {
    public record ClientMark(String type, String label, double dist, boolean valid, boolean unloaded) {
    }

    public static int level;
    public static boolean dorai;
    public static boolean barrier;
    public static int teleports;
    public static int selected;
    public static int l2Req = 30;
    public static int doraiReq = 80;
    public static long cooldownEndMs;
    public static long doraiCdEndMs;
    public static long hudUntilMs;
    public static final List<ClientMark> MARKS = new ArrayList<>();

    public static void apply(CompoundTag t) {
        long now = System.currentTimeMillis();
        level = t.getInt("level");
        dorai = t.getBoolean("dorai");
        barrier = t.getBoolean("barrier");
        teleports = t.getInt("teleports");
        selected = t.getInt("selected");
        l2Req = t.getInt("l2Req");
        doraiReq = t.getInt("doraiReq");
        cooldownEndMs = now + t.getInt("cdLeft") * 50L;
        doraiCdEndMs = now + t.getInt("doraiCdLeft") * 50L;
        MARKS.clear();
        ListTag list = t.getList("marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag m = list.getCompound(i);
            MARKS.add(new ClientMark(m.getString("type"), m.getString("label"), m.getDouble("dist"), m.getBoolean("valid"), m.getBoolean("unloaded")));
        }
    }

    public static void touchHud() {
        hudUntilMs = System.currentTimeMillis() + 5000L;
    }

    private ClientData() {
    }
}
