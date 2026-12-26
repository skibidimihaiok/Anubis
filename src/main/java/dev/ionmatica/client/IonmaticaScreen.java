package dev.ionmatica.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class IonmaticaScreen extends Screen {
    private static final int PANEL_W = 520, PANEL_H = 330;
    private int left, top;

    public IonmaticaScreen() { super(Text.literal("Ionmatica")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
        ctx.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF0111420);
        ctx.fill(left, top, left + PANEL_W, top + 3, 0xFF8B6CFF);
        ctx.fill(left, top + 3, left + PANEL_W, top + 55, 0xFF191E2C);
        ctx.fill(left + 18, top + 16, left + 49, top + 47, 0xFF30294B);
        ctx.drawText(textRenderer, "I", left + 29, top + 25, 0xFFC9B9FF, true);
        ctx.drawText(textRenderer, "IONMATICA", left + 60, top + 17, 0xFFF2F0FF, false);
        ctx.drawText(textRenderer, "SCHEMATIC AUTOMATION", left + 60, top + 33, 0xFF969EB1, false);
        ctx.drawText(textRenderer, "FABRIC 1.21.11", left + PANEL_W - 112, top + 24, 0xFFB9A8FF, false);

        ctx.fill(left, top + 55, left + 126, top + PANEL_H, 0xFF151A26);
        drawNav(ctx, "OVERVIEW", top + 78, true);
        drawNav(ctx, "BUILDER", top + 111, false);
        drawNav(ctx, "SETTINGS", top + 144, false);
        ctx.drawText(textRenderer, "CLIENT", left + 17, top + PANEL_H - 37, 0xFF737D91, false);
        ctx.drawText(textRenderer, "No Meteor required", left + 17, top + PANEL_H - 23, 0xFF9AA4B8, false);

        int cx = left + 148, cw = PANEL_W - 170;
        ctx.drawText(textRenderer, "Builder overview", cx, top + 72, 0xFFF0EEFF, false);
        ctx.drawText(textRenderer, "Automatic placement from the active schematic.", cx, top + 88, 0xFF969EB1, false);

        int cy = top + 112;
        ctx.fill(cx, cy, cx + cw, cy + 66, 0xFF1D2433);
        ctx.fill(cx, cy, cx + 3, cy + 66, 0xFF8B6CFF);
        ctx.drawText(textRenderer, "BUILDER STATUS", cx + 14, cy + 11, 0xFF9DA7BB, false);
        ctx.drawText(textRenderer, IonmaticaBuilder.getDetail(), cx + 14, cy + 29, 0xFFF0EEFF, false);
        ctx.drawText(textRenderer, IonmaticaBuilder.isRunning() ? "Automation active" : "Automation paused",
                cx + 14, cy + 47, 0xFFB8A7FF, false);

        int py = cy + 78;
        ctx.fill(cx, py, cx + cw, py + 74, 0xFF1D2433);
        ctx.drawText(textRenderer, "BUILD PROGRESS", cx + 14, py + 12, 0xFF9DA7BB, false);
        ctx.drawText(textRenderer, IonmaticaState.getCompleted() + " / " + IonmaticaState.getTotal() + " blocks",
                cx + 14, py + 30, 0xFFF0EEFF, false);
        ctx.fill(cx + 14, py + 51, cx + cw - 14, py + 57, 0xFF343B4C);
        int bw = (cw - 28) * IonmaticaState.getPercent() / 100;
        if (bw > 0) ctx.fill(cx + 14, py + 51, cx + 14 + bw, py + 57, 0xFF9A7BFF);
        ctx.drawText(textRenderer, IonmaticaState.getPercent() + "%", cx + cw - 39,
                py + 30, 0xFFC9B9FF, false);

        int ay = py + 80;
        boolean runHover = inside(mouseX, mouseY, cx, ay, cw, 26);
        ctx.fill(cx, ay, cx + cw, ay + 26, runHover ? 0xFF514078 : 0xFF382D59);
        ctx.drawCenteredTextWithShadow(textRenderer,
                IonmaticaBuilder.isRunning() ? "PAUSE AUTOMATIC BUILDER" : "START AUTOMATIC BUILDER",
                cx + cw / 2, ay + 9, 0xFFE5DCFF);
        boolean hudHover = inside(mouseX, mouseY, cx, ay + 34, cw, 25);
        ctx.fill(cx, ay + 34, cx + cw, ay + 59, hudHover ? 0xFF30394B : 0xFF252D3B);
        ctx.drawCenteredTextWithShadow(textRenderer,
                IonmaticaState.isHudVisible() ? "HUD OVERLAY  •  ON" : "HUD OVERLAY  •  OFF",
                cx + cw / 2, ay + 42, 0xFFD8DDF0);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawNav(DrawContext ctx, String label, int y, boolean selected) {
        if (selected) {
            ctx.fill(left + 9, y - 5, left + 117, y + 19, 0xFF30294B);
            ctx.fill(left + 9, y - 5, left + 12, y + 19, 0xFF9A7BFF);
        }
        ctx.drawText(textRenderer, label, left + 21, y + 3,
                selected ? 0xFFE7DEFF : 0xFF9AA4B8, false);
    }

    private static boolean inside(double x, double y, int rx, int ry, int w, int h) {
        return x >= rx && x <= rx + w && y >= ry && y <= ry + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int cx = left + 148, cw = PANEL_W - 170, ay = top + 112 + 78 + 80;
            if (inside(click.x(), click.y(), cx, ay, cw, 26)) {
                IonmaticaBuilder.toggle();
                return true;
            }
            if (inside(click.x(), click.y(), cx, ay + 34, cw, 25)) {
                IonmaticaState.setHudVisible(!IonmaticaState.isHudVisible());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() { return false; }
}
