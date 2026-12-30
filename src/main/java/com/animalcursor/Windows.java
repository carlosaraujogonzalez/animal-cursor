package com.animalcursor;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.win32.StdCallLibrary;

final class Windows {
    interface User32 extends StdCallLibrary {
        Pointer FindWindowW(WString type, WString title);
        int GetWindowLongW(Pointer hwnd, int index);
        int SetWindowLongW(Pointer hwnd, int index, int value);
        short GetAsyncKeyState(int key);
    }

    private static final int EXSTYLE = -20;
    private static final int LAYERED = 0x80000, TRANSPARENT = 0x20, NO_ACTIVATE = 0x08000000;
    private final User32 api = Native.load("user32", User32.class);
    private int previous = buttons();

    void passThrough(String title) {
        Pointer hwnd = api.FindWindowW(null, new WString(title));
        if (hwnd == null) throw new IllegalStateException("No se encontró la ventana del gato");
        int flags = LAYERED | TRANSPARENT | NO_ACTIVATE;
        int original = api.GetWindowLongW(hwnd, EXSTYLE);
        api.SetWindowLongW(hwnd, EXSTYLE, original | flags);
        if ((api.GetWindowLongW(hwnd, EXSTYLE) & flags) != flags)
            throw new IllegalStateException("Windows no permite el paso de clics");
    }

    private int buttons() {
        return (api.GetAsyncKeyState(1) < 0 ? 1 : 0) | (api.GetAsyncKeyState(2) < 0 ? 2 : 0);
    }

    boolean pressed() {
        int current = buttons();
        boolean edge = (current & ~previous) != 0;
        previous = current;
        return edge;
    }
}
