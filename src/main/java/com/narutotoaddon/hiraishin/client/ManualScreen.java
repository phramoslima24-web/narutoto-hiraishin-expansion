package com.narutotoaddon.hiraishin.client;

import com.narutotoaddon.hiraishin.net.ActionPacket;
import com.narutotoaddon.hiraishin.net.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ManualScreen extends Screen {
    public ManualScreen() {
        super(Component.translatable("screen.narutoto_hiraishin.manual.title"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height - 52;
        this.addRenderableWidget(Button.builder(Component.translatable("screen.narutoto_hiraishin.manual.unlock"),
                b -> ModNetwork.sendToServer(new ActionPacket(ActionPacket.MANUAL_UNLOCK))).bounds(cx - 155, y, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.narutoto_hiraishin.manual.kit"),
                b -> ModNetwork.sendToServer(new ActionPacket(ActionPacket.MANUAL_KIT))).bounds(cx + 5, y, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.narutoto_hiraishin.manual.all"),
                b -> ModNetwork.sendToServer(new ActionPacket(ActionPacket.MANUAL_ALL))).bounds(cx - 155, y + 24, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"),
                b -> this.onClose()).bounds(cx + 5, y + 24, 150, 20).build());
    }

    private Component status(boolean ok) {
        return Component.translatable(ok ? "screen.narutoto_hiraishin.manual.unlocked" : "screen.narutoto_hiraishin.manual.locked");
    }

    private Component key(KeyMapping k) {
        return k.getTranslatedKeyMessage();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;
        int y = 14;
        g.drawCenteredString(this.font, this.title, cx, y, 0xFFD84A);
        y += 16;
        int x = cx - 160;
        y = line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.l1").append(" ").append(status(ClientData.level >= 1)));
        y = line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.l2", ClientData.teleports, ClientData.l2Req).append(" ").append(status(ClientData.level >= 2)));
        y = line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.dorai", ClientData.doraiReq).append(" ").append(status(ClientData.dorai)));
        y = line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.marking").append(" ").append(status(ClientData.level >= 1)));
        y += 6;
        y = line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.controls"));
        y = line(g, x + 8, y, Component.translatable("screen.narutoto_hiraishin.manual.key_mark", key(Keys.MARK)));
        y = line(g, x + 8, y, Component.translatable("screen.narutoto_hiraishin.manual.key_tp", key(Keys.TELEPORT)));
        y = line(g, x + 8, y, Component.translatable("screen.narutoto_hiraishin.manual.key_cycle", key(Keys.PREV), key(Keys.NEXT)));
        y = line(g, x + 8, y, Component.translatable("screen.narutoto_hiraishin.manual.key_dorai", key(Keys.DORAI)));
        y = line(g, x + 8, y, Component.translatable("screen.narutoto_hiraishin.manual.key_remove", key(Keys.REMOVE)));
        y += 6;
        line(g, x, y, Component.translatable("screen.narutoto_hiraishin.manual.marks_count", ClientData.MARKS.size()));
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int line(GuiGraphics g, int x, int y, Component c) {
        g.drawString(this.font, c, x, y, 0xFFFFFF, true);
        return y + 11;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
