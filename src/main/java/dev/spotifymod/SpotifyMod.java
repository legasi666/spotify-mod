package dev.spotifymod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SpotifyMod implements ClientModInitializer {
    static KeyBinding menu, prev, play, next;

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spotifymod." + name, InputUtil.Type.KEYSYM, code, "category.spotifymod"));
    }

    @Override
    public void onInitializeClient() {
        menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        prev = key("prev", GLFW.GLFW_KEY_F6);
        play = key("play", GLFW.GLFW_KEY_F7);
        next = key("next", GLFW.GLFW_KEY_F8);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (prev.wasPressed()) Spotify.press(Spotify.PREV);
            while (play.wasPressed()) Spotify.press(Spotify.PLAY_PAUSE);
            while (next.wasPressed()) Spotify.press(Spotify.NEXT);
            while (menu.wasPressed()) client.setScreen(new SpotifyScreen());
        });
    }
}
