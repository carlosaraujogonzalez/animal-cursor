package com.animalcursor;

import java.awt.*;
import javax.imageio.ImageIO;
import javafx.application.Platform;

final class Tray {
    private TrayIcon icon;

    private static MenuItem item(String text, Runnable action) {
        MenuItem entry = new MenuItem(text);
        entry.addActionListener(e -> Platform.runLater(action));
        return entry;
    }

    boolean install(Runnable open, Runnable toggle, Runnable mute) {
        try {
            if (!SystemTray.isSupported()) return false;
            var image = ImageIO.read(Tray.class.getResource("/cat/sprites.png")).getSubimage(0,0,128,128);
            EventQueue.invokeAndWait(() -> {
                var menu = new PopupMenu();
                menu.add(item("Abrir panel", open));
                menu.add(item("Mostrar u ocultar gato", toggle));
                menu.add(item("Activar o silenciar sonido", mute));
                menu.addSeparator();
                menu.add(item("Salir", Platform::exit));
                var candidate = new TrayIcon(image,"Animal Mouse Cursor",menu);
                candidate.setImageAutoSize(true);
                candidate.addActionListener(e -> Platform.runLater(open));
                try {
                    SystemTray.getSystemTray().add(candidate);
                    icon = candidate;
                } catch (AWTException ex) { System.err.println(ex); }
            });
        } catch (Exception | LinkageError ex) { System.err.println(ex); }
        return icon != null;
    }

    void remove() {
        if (icon != null) EventQueue.invokeLater(() -> SystemTray.getSystemTray().remove(icon));
    }
}
