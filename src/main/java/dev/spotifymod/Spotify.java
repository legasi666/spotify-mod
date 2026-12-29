package dev.spotifymod;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

/** Управление через мультимедийные клавиши Windows, название трека из заголовка окна Spotify. */
public final class Spotify {
    public static final int NEXT = 0xB0, PREV = 0xB1, PLAY_PAUSE = 0xB3;

    public interface User32 extends Library {
        interface EnumProc extends StdCallLibrary.StdCallCallback {
            boolean callback(Pointer hwnd, Pointer data);
        }
        void keybd_event(byte vk, byte scan, int flags, Pointer extra);
        boolean EnumWindows(EnumProc proc, Pointer data);
        int GetWindowThreadProcessId(Pointer hwnd, IntByReference pid);
        int GetWindowTextW(Pointer hwnd, char[] text, int max);
        int GetClassNameW(Pointer hwnd, char[] name, int max);
    }

    private static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");
    private static final User32 USER32 = WINDOWS ? Native.load("user32", User32.class) : null;

    public static void press(int key) {
        if (!WINDOWS) return;
        USER32.keybd_event((byte) key, (byte) 0, 1, null); // нажать
        USER32.keybd_event((byte) key, (byte) 0, 3, null); // отпустить
    }

    public static String nowPlaying() {
        if (!WINDOWS) return "Мод работает только на Windows";
        String[] result = {null};
        USER32.EnumWindows((hwnd, data) -> {
            char[] buf = new char[512];
            USER32.GetClassNameW(hwnd, buf, buf.length);
            if (!Native.toString(buf).startsWith("Chrome_WidgetWin")) return true;

            IntByReference pid = new IntByReference();
            USER32.GetWindowThreadProcessId(hwnd, pid);
            boolean isSpotify = ProcessHandle.of(pid.getValue())
                    .flatMap(p -> p.info().command())
                    .map(c -> c.toLowerCase(java.util.Locale.ROOT).endsWith("spotify.exe"))
                    .orElse(false);
            if (!isSpotify) return true;

            buf = new char[512];
            USER32.GetWindowTextW(hwnd, buf, buf.length);
            String title = Native.toString(buf);
            if (title.isEmpty()) return true;
            result[0] = title;
            return false;
        }, null);

        if (result[0] == null) return "Spotify не найден";
        if (result[0].startsWith("Spotify")) return "Пауза";
        return result[0];
    }
}
