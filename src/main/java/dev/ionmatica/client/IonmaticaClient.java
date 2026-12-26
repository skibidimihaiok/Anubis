package dev.ionmatica.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class IonmaticaClient implements ClientModInitializer {
    private KeyBinding openMenu;
    private KeyBinding toggleBuilder;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ionmatica.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC));
        toggleBuilder = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ionmatica.toggle_builder", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
                KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new IonmaticaScreen());
                else if (client.currentScreen instanceof IonmaticaScreen) client.setScreen(null);
            }
            while (toggleBuilder.wasPressed()) IonmaticaBuilder.toggle();
            IonmaticaBuilder.tick(client);
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden || !IonmaticaState.isHudVisible()) return;
            int x = 10, y = 10;
            context.fill(x, y, x + 208, y + 48, 0xD9141822);
            context.fill(x, y, x + 3, y + 48, 0xFF8B6CFF);
            context.drawText(client.textRenderer, Text.literal("IONMATICA"), x + 11, y + 7, 0xFFE9E6FF, false);
            String mode = IonmaticaBuilder.isRunning() ? "RUNNING" : "PAUSED";
            context.drawText(client.textRenderer,
                    Text.literal(mode + "  •  " + IonmaticaState.getPercent() + "%"),
                    x + 11, y + 21, 0xFFB7BDCC, false);
            context.drawText(client.textRenderer,
                    Text.literal(IonmaticaBuilder.getDetail()),
                    x + 11, y + 34, 0xFFB9A8FF, false);
        });
    }
}
