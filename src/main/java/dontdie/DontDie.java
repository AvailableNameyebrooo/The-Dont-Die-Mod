package dontdie;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class DontDie implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("dontdie", "main"));

        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.dontdie.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                enabled = !enabled;
            }
        });

        HudElementRegistry.addLast(Identifier.of("dontdie", "warning"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!enabled || client.player == null || client.options.hudHidden) return;

            float health = client.player.getHealth();
            if (health <= 0 || health > 8) return; // 8 health = 4 hearts

            context.getMatrices().pushMatrix();
            context.getMatrices().translate(
                    context.getScaledWindowWidth() / 2f,
                    context.getScaledWindowHeight() / 2f - 16f);
            context.getMatrices().scale(0.75f, 0.75f);
            context.drawCenteredTextWithShadow(client.textRenderer, "YOURE LOW", 0, 0, 0xFFFF2020);
            context.getMatrices().popMatrix();
        });
    }
}
