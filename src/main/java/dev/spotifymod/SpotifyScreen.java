package dev.spotifymod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SpotifyScreen extends Screen {
    private String track = "";
    private int ticks;

    public SpotifyScreen() {
        super(Text.literal("Spotify"));
    }

    @Override
    protected void init() {
        track = Spotify.nowPlaying();
        button("<< Назад", width / 2 - 125, Spotify.PREV);
        button("Пауза / Играть", width / 2 - 40, Spotify.PLAY_PAUSE);
        button("Вперёд >>", width / 2 + 45, Spotify.NEXT);
    }

    private void button(String label, int x, int key) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> Spotify.press(key))
                .dimensions(x, height / 2, 80, 20).build());
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) track = Spotify.nowPlaying();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 40, 0x1DB954);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(track, width - 20)), width / 2, height / 2 - 22, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (SpotifyMod.prev.matchesKey(keyCode, scanCode)) Spotify.press(Spotify.PREV);
        else if (SpotifyMod.play.matchesKey(keyCode, scanCode)) Spotify.press(Spotify.PLAY_PAUSE);
        else if (SpotifyMod.next.matchesKey(keyCode, scanCode)) Spotify.press(Spotify.NEXT);
        else if (SpotifyMod.menu.matchesKey(keyCode, scanCode)) close();
        else return super.keyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
