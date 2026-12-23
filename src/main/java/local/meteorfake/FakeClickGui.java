package local.meteorfake;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class FakeClickGui extends Screen {
    private static final int PANEL_W = 430;
    private static final int PANEL_H = 292;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Render", "Player", "World", "Misc"};
    private static final String[][] MODULES = {
            {"KillAura", "CrystalAura", "AutoTotem", "Reach", "Velocity", "TriggerBot"},
            {"Fly", "Speed", "Sprint", "Step", "Jesus", "ElytraFly"},
            {"Fullbright", "ESP", "Tracers", "Nametags", "StorageESP", "Freecam"},
            {"AutoEat", "AntiHunger", "FastPlace", "NoFall", "AutoRespawn"},
            {"Scaffold", "Nuker", "Timer", "FastBreak", "Build"},
            {"Notifications", "ClickGUI", "Config", "IRC", "Plugins"}
    };

    private int selectedCategory;
    private final List<Boolean> enabled = new ArrayList<>();
    private int panelX;
    private int panelY;

    public FakeClickGui() {
        super(Text.literal("Meteor Client"));
        int count = 0;
        for (String[] category : MODULES) count += category.length;
        for (int i = 0; i < count; i++) enabled.add(false);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;

        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, 0xEE17191F);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + 30, 0xFF252A33);
        context.fill(panelX, panelY + 30, panelX + 108, panelY + PANEL_H, 0xFF1D2027);
        context.drawTextWithShadow(textRenderer, "METEOR CLIENT", panelX + 11, panelY + 10, 0xFF55FF55);
        context.drawTextWithShadow(textRenderer, "1.21.11  |  RIGHT SHIFT", panelX + PANEL_W - 145, panelY + 10, 0xFFB8BEC9);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelY + 43 + i * 34;
            context.fill(panelX + 7, y - 4, panelX + 101, y + 21,
                    i == selectedCategory ? 0xFF343B46 : 0xFF1D2027);
            context.drawTextWithShadow(textRenderer, CATEGORIES[i], panelX + 15, y + 4,
                    i == selectedCategory ? 0xFF55FF55 : 0xFFE0E4EA);
        }

        String[] modules = MODULES[selectedCategory];
        for (int i = 0; i < modules.length; i++) {
            int col = i / 8;
            int row = i % 8;
            int x = panelX + 120 + col * 145;
            int y = panelY + 43 + row * 28;
            boolean on = enabled.get(moduleIndex(selectedCategory, i));
            context.fill(x, y, x + 133, y + 22, on ? 0xFF285A3A : 0xFF292E37);
            context.drawTextWithShadow(textRenderer, modules[i], x + 7, y + 7,
                    on ? 0xFF70FF91 : 0xFFE0E4EA);
            context.drawTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 103, y + 7,
                    on ? 0xFF70FF91 : 0xFF858C98);
        }

        context.drawTextWithShadow(textRenderer,
                "Cosmetic demo - toggles do not affect gameplay.",
                panelX + 11, panelY + PANEL_H - 17, 0xFF9AA3B2);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelY + 43 + i * 34;
            if (mouseX >= panelX + 7 && mouseX <= panelX + 101 &&
                    mouseY >= y - 4 && mouseY <= y + 21) {
                selectedCategory = i;
                return true;
            }
        }

        String[] modules = MODULES[selectedCategory];
        for (int i = 0; i < modules.length; i++) {
            int col = i / 8;
            int row = i % 8;
            int x = panelX + 120 + col * 145;
            int y = panelY + 43 + row * 28;
            if (mouseX >= x && mouseX <= x + 133 && mouseY >= y && mouseY <= y + 22) {
                int index = moduleIndex(selectedCategory, i);
                enabled.set(index, !enabled.get(index));
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    private static int moduleIndex(int category, int module) {
        int index = module;
        for (int i = 0; i < category; i++) index += MODULES[i].length;
        return index;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
