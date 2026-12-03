package com.narutotoaddon.hiraishin.client;

import com.narutotoaddon.hiraishin.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class HiraishinHud {
    private static boolean holding(Minecraft mc) {
        Item a = mc.player.getMainHandItem().getItem();
        Item b = mc.player.getOffhandItem().getItem();
        Item kunai = ModItems.HIRAISHIN_KUNAI.get();
        Item manual = ModItems.TEST_MANUAL.get();
        return a == kunai || b == kunai || a == manual || b == manual;
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || ClientData.level <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!holding(mc) && now > ClientData.hudUntilMs) {
            return;
        }
        int x = 8;
        int y = h / 2 - 30;
        g.drawString(mc.font, Component.translatable("hud.narutoto_hiraishin.title", ClientData.level), x, y, 0xFFD84A, true);
        y += 11;
        if (ClientData.MARKS.isEmpty()) {
            g.drawString(mc.font, Component.translatable("hud.narutoto_hiraishin.no_marks"), x, y, 0xBBBBBB, true);
        } else {
            int sel = Math.max(0, Math.min(ClientData.selected, ClientData.MARKS.size() - 1));
            ClientData.ClientMark m = ClientData.MARKS.get(sel);
            Component label = m.label().startsWith("label.") ? Component.translatable(m.label()) : Component.literal(m.label());
            String dist = m.dist() >= 0 ? String.format(" - %.0fm", m.dist()) : "";
            int color = m.valid() ? 0xFFFFFF : (m.unloaded() ? 0xFFAA33 : 0xFF5555);
            g.drawString(mc.font, Component.translatable("hud.narutoto_hiraishin.mark", sel + 1, ClientData.MARKS.size()).append(": ").append(label).append(dist), x, y, color, true);
        }
        y += 11;
        long cd = ClientData.cooldownEndMs - now;
        Component tp = cd > 0
                ? Component.translatable("hud.narutoto_hiraishin.cooldown", String.format("%.1f", cd / 1000.0D))
                : Component.translatable("hud.narutoto_hiraishin.ready");
        g.drawString(mc.font, tp, x, y, cd > 0 ? 0xFF8888 : 0x88FF88, true);
        if (ClientData.dorai) {
            y += 11;
            long dcd = ClientData.doraiCdEndMs - now;
            Component d = dcd > 0
                    ? Component.translatable("hud.narutoto_hiraishin.dorai_cooldown", String.format("%.0f", dcd / 1000.0D))
                    : Component.translatable("hud.narutoto_hiraishin.dorai_ready");
            g.drawString(mc.font, d, x, y, dcd > 0 ? 0xFF8888 : 0xFFD84A, true);
        }
    }

    private HiraishinHud() {
    }
}
