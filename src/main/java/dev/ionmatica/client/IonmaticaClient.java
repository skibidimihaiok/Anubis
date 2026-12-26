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

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.ionmatica.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new IonmaticaScreen());
                } else if (client.currentScreen instanceof IonmaticaScreen) {
                    client.setScreen(null);
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden || !IonmaticaState.isHudVisible()) return;

            int x = 10;
            int y = 10;
            context.fill(x, y, x + 164, y + 36, 0xD9141822);
            context.fill(x, y, x + 3, y + 36, 0xFF8B6CFF);
            context.drawText(client.textRenderer, Text.literal("IONMATICA"), x + 11, y + 7, 0xFFE9E6FF, false);
            context.drawText(client.textRenderer,
                    Text.literal(IonmaticaState.getPercent() + "%  •  " + IonmaticaState.getStatus()),
                    x + 11, y + 21, 0xFFB7BDCC, false);
        });
    }
}
