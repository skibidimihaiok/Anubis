package dev.ionmatica.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class IonmaticaScreen extends Screen {
    private static final int PANEL_W = 520;
    private static final int PANEL_H = 330;
    private int left;
    private int top;

    public IonmaticaScreen() {
        super(Text.literal("Ionmatica"));
    }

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

        int contentX = left + 148;
        int contentW = PANEL_W - 170;
        ctx.drawText(textRenderer, "Builder overview", contentX, top + 72, 0xFFF0EEFF, false);
        ctx.drawText(textRenderer, "Your schematic workflow at a glance.", contentX, top + 88, 0xFF969EB1, false);

        int cardY = top + 112;
        ctx.fill(contentX, cardY, contentX + contentW, cardY + 66, 0xFF1D2433);
        ctx.fill(contentX, cardY, contentX + 3, cardY + 66, 0xFF8B6CFF);
        ctx.drawText(textRenderer, "CURRENT STATUS", contentX + 14, cardY + 11, 0xFF9DA7BB, false);
        ctx.drawText(textRenderer, IonmaticaState.getStatus(), contentX + 14, cardY + 29, 0xFFF0EEFF, false);
        ctx.drawText(textRenderer, "Litematica connection pending", contentX + 14, cardY + 47, 0xFFB8A7FF, false);

        int progressY = cardY + 78;
        ctx.fill(contentX, progressY, contentX + contentW, progressY + 74, 0xFF1D2433);
        ctx.drawText(textRenderer, "BUILD PROGRESS", contentX + 14, progressY + 12, 0xFF9DA7BB, false);
        ctx.drawText(textRenderer, IonmaticaState.getCompleted() + " / " + IonmaticaState.getTotal() + " blocks",
                contentX + 14, progressY + 30, 0xFFF0EEFF, false);
        ctx.fill(contentX + 14, progressY + 51, contentX + contentW - 14, progressY + 57, 0xFF343B4C);
        int barW = (contentW - 28) * IonmaticaState.getPercent() / 100;
        if (barW > 0) ctx.fill(contentX + 14, progressY + 51, contentX + 14 + barW, progressY + 57, 0xFF9A7BFF);
        ctx.drawText(textRenderer, IonmaticaState.getPercent() + "%", contentX + contentW - 39,
                progressY + 30, 0xFFC9B9FF, false);

        int actionY = progressY + 80;
        ctx.fill(contentX, actionY, contentX + contentW, actionY + 26, 0xFF382D59);
        ctx.drawCenteredTextWithShadow(textRenderer, "AUTOMATIC BUILDER — IN DEVELOPMENT",
                contentX + contentW / 2, actionY + 9, 0xFFE5DCFF);

        boolean hudHover = inside(mouseX, mouseY, contentX, actionY + 34, contentW, 25);
        ctx.fill(contentX, actionY + 34, contentX + contentW, actionY + 59,
                hudHover ? 0xFF30394B : 0xFF252D3B);
        ctx.drawCenteredTextWithShadow(textRenderer,
                IonmaticaState.isHudVisible() ? "HUD OVERLAY  •  ON" : "HUD OVERLAY  •  OFF",
                contentX + contentW / 2, actionY + 42, 0xFFD8DDF0);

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

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int contentX = left + 148;
            int contentW = PANEL_W - 170;
            int actionY = top + 112 + 78 + 80;
            if (inside(click.x(), click.y(), contentX, actionY + 34, contentW, 25)) {
                IonmaticaState.setHudVisible(!IonmaticaState.isHudVisible());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
