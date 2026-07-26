package net.gosmp.sync;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class SyncOverlay {

    public static void render(GuiGraphicsExtractor g, int screenW, int screenH) {
        if (!ModpackSyncer.syncing) return;

        Minecraft mc = Minecraft.getInstance();
        net.minecraft.client.gui.Font font = mc.font;

        int done  = ModpackSyncer.done;
        int total = ModpackSyncer.total;

        int panelW = 260;
        int panelH = 50;
        int x = (screenW - panelW) / 2;
        int y = screenH - panelH - 18;

        // Background
        g.fill(x - 8, y - 8, x + panelW + 8, y + panelH + 8, 0xDD07070f);
        g.outline(x - 8, y - 8, x + panelW + 8, y + panelH + 8, 0xFF1d1d2e);

        // Title
        g.text(font, "Installing GoSMP mods...", x, y, 0xFF4ade80);

        // Counter  X / Y
        String counter = total > 0 ? (done + " / " + total) : "...";
        int counterW = font.width(counter);
        g.text(font, counter, x + panelW - counterW, y, 0xFF888899);

        // Progress bar track
        int barY = y + 14;
        g.fill(x, barY, x + panelW, barY + 8, 0xFF111120);

        // Progress bar fill
        if (total > 0) {
            int fillW = Math.max(4, (int)(panelW * (float) done / total));
            g.fill(x, barY, x + fillW, barY + 8, 0xFF4ade80);
        } else {
            // Pulse animation when total not yet known
            long t = System.currentTimeMillis() % 1600;
            int pulse = (int)(panelW * 0.25f);
            int offset = (int)((panelW + pulse) * t / 1600f) - pulse;
            int s = Math.max(x, x + offset);
            int e = Math.min(x + panelW, x + offset + pulse);
            if (s < e) g.fill(s, barY, e, barY + 8, 0xFF4ade80);
        }

        // Current file (truncated to fit)
        String file = ModpackSyncer.currentFile;
        if (!file.isEmpty()) {
            while (font.width(file) > panelW && file.length() > 4) {
                file = file.substring(0, file.length() - 1);
            }
            if (file.length() < ModpackSyncer.currentFile.length()) file += "…";
            g.text(font, file, x, barY + 12, 0xFF444455);
        }
    }
}
