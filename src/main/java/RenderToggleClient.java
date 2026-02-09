package com.avro170.rendertoggle;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class RenderToggleClient implements ClientModInitializer {

	public static boolean renderingDisabled = false;
	private static KeyBinding toggleRenderKey;
	private static final Path configPath = Path.of("config/rendertoggle.properties");

	// Для 1.21.11 используем KeyBinding.Category
	private static final KeyBinding.Category RENDER_TOGGLE_CATEGORY =
			KeyBinding.Category.create(Identifier.of("rendertoggle", "main"));

	@Override
	public void onInitializeClient() {
		loadConfig();

		toggleRenderKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.rendertoggle.toggle",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_F9,
				RENDER_TOGGLE_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleRenderKey.wasPressed()) {
				renderingDisabled = !renderingDisabled;
				saveConfig();
				if (client.player != null) {
					client.player.sendMessage(
							net.minecraft.text.Text.literal(
									renderingDisabled ? "§cРендер: ВЫКЛ" : "§aРендер: ВКЛ"
							),
							true
					);
				}
			}
		});
	}

	private void loadConfig() {
		try {
			Files.createDirectories(configPath.getParent());
			if (Files.exists(configPath)) {
				Properties props = new Properties();
				try (FileInputStream in = new FileInputStream(configPath.toFile())) {
					props.load(in);
					renderingDisabled = Boolean.parseBoolean(props.getProperty("rendering_disabled", "false"));
					System.out.println("[Render Toggle] Loaded state: " + (renderingDisabled ? "OFF" : "ON"));
				}
			} else {
				saveConfig();
			}
		} catch (IOException e) {
			System.err.println("[Render Toggle] Error loading config: " + e.getMessage());
		}
	}

	private void saveConfig() {
		try {
			Files.createDirectories(configPath.getParent());
			Properties props = new Properties();
			props.setProperty("rendering_disabled", String.valueOf(renderingDisabled));
			try (FileOutputStream out = new FileOutputStream(configPath.toFile())) {
				props.store(out, "Render Toggle Configuration");
			}
		} catch (IOException e) {
			System.err.println("[Render Toggle] Error saving config: " + e.getMessage());
		}
	}

	public static boolean canDisableRendering() {
		MinecraftClient client = MinecraftClient.getInstance();
		return client.world != null &&
				client.player != null &&
				client.currentScreen == null;
	}
}
