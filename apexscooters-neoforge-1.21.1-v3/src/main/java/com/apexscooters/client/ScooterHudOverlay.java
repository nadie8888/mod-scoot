package com.apexscooters.client;

import com.apexscooters.entity.BaseScooterEntity;
import com.apexscooters.entity.RideMode;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class ScooterHudOverlay {

    public static void render(GuiGraphics gui, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!(mc.player.getVehicle() instanceof BaseScooterEntity scooter)) return;

        Font font = mc.font;
        float pt = deltaTracker.getGameTimeDeltaPartialTick(true);

        int screenW = gui.guiWidth();
        int screenH = gui.guiHeight();

        int panelW = 166;
        int panelH = 74;
        int x = screenW - panelW - 12;
        int y = screenH - panelH - 12;

        RideMode mode = scooter.getRideMode();
        int modeColor = mode.getColor();
        float kmh = scooter.getSpeedKmh();
        float maxKmh = Math.max(1.0F, scooter.getMaxSpeedKmh());
        float speedRatio = Mth.clamp(kmh / maxKmh, 0.0F, 1.0F);

        float angle = scooter.getInterpolatedWheeliePitch(pt);
        float bp = scooter.getBalancePointAngle();
        float loopOut = scooter.getLoopOutAngle();
        float angleRatio = Mth.clamp(angle / loopOut, 0.0F, 1.0F);

        // Panel estilo cristal oscuro nitido sin blur con borde fino y acento del modo
        gui.fill(x, y, x + panelW, y + panelH, 0xCC0D0F14);
        // Borde exterior nitido
        gui.fill(x, y, x + panelW, y + 1, 0x99FFFFFF);
        gui.fill(x, y + panelH - 1, x + panelW, y + panelH, 0x66FFFFFF);
        gui.fill(x, y, x + 1, y + panelH, 0x66FFFFFF);
        gui.fill(x + panelW - 1, y, x + panelW, y + panelH, 0x66FFFFFF);
        // Franja superior de color del modo activo
        gui.fill(x + 1, y + 1, x + panelW - 1, y + 3, modeColor);

        // --- FILA 1: Modo ECO / DRIVE / RACE + Tecla ---
        String keyLabel = ClientSetup.CYCLE_MODE_KEY.getTranslatedKeyMessage().getString().toUpperCase();
        String modeBadge = " " + mode.getLabel() + " ";
        int badgeW = font.width(modeBadge) + 2;
        int badgeX = x + 7;
        int badgeY = y + 8;

        gui.fill(badgeX, badgeY - 1, badgeX + badgeW, badgeY + 10, (modeColor & 0x00FFFFFF) | 0x44000000);
        gui.fill(badgeX, badgeY - 1, badgeX + badgeW, badgeY, modeColor);
        gui.drawString(font, modeBadge, badgeX + 1, badgeY + 1, modeColor, true);

        String keyHint = "[" + keyLabel + "] Modo";
        int hintW = font.width(keyHint);
        gui.drawString(font, keyHint, x + panelW - hintW - 7, badgeY + 1, 0xFF9AA4B2, true);

        // --- FILA 2: Velocimetro km/h + Barra de velocidad ---
        int speedY = y + 24;
        String speedText = String.format("%02d km/h", Math.round(kmh));
        String maxText = String.format("/ %d", Math.round(maxKmh));
        gui.drawString(font, speedText, x + 7, speedY, 0xFFFFFFFF, true);
        gui.drawString(font, maxText, x + 7 + font.width(speedText) + 4, speedY, 0xFF8892A0, true);

        int barX = x + 7;
        int barW = panelW - 14;
        int speedBarY = y + 36;
        gui.fill(barX, speedBarY, barX + barW, speedBarY + 5, 0xFF1F2430);
        int speedFillW = Math.round(barW * speedRatio);
        if (speedFillW > 0) {
            gui.fill(barX, speedBarY, barX + speedFillW, speedBarY + 5, modeColor);
        }

        // --- FILA 3: Angulo de caballito + Estado Punto Dulce ---
        int wheelieTextY = y + 47;
        String angleText = String.format("Angulo: %d°", Math.round(angle));
        gui.drawString(font, angleText, x + 7, wheelieTextY, 0xFFE6ECF5, true);

        String statusText;
        int statusColor;
        boolean inSweetSpot = angle >= (bp - 6.0F) && angle <= (bp + 6.0F);
        boolean scrapingBar = scooter.hasWheelieBar() && angle >= (loopOut - 9.0F);
        boolean inDanger = angle > (bp + 6.0F);

        if (scrapingBar) {
            statusText = "BARRA STUNT!";
            statusColor = 0xFF00E5FF;
        } else if (inDanger) {
            boolean flash = (mc.player.tickCount / 3) % 2 == 0;
            statusText = "FRENA (S)!";
            statusColor = flash ? 0xFFFF2E43 : 0xFFFFA500;
        } else if (inSweetSpot) {
            statusText = "PUNTO DULCE";
            statusColor = 0xFF2ECC71;
        } else if (angle >= 8.0F) {
            statusText = "SUBIENDO";
            statusColor = 0xFFFFD166;
        } else {
            statusText = "Shift+W";
            statusColor = 0xFF7D8796;
        }

        int statusW = font.width(statusText);
        gui.drawString(font, statusText, x + panelW - statusW - 7, wheelieTextY, statusColor, true);

        // Barra de angulo con zona verde (Punto Dulce) y zona roja (Vuelco)
        int angleBarY = y + 59;
        int angleBarH = 7;
        gui.fill(barX, angleBarY, barX + barW, angleBarY + angleBarH, 0xFF1A1E28);

        // Zona Punto Dulce (bp - 6 a bp + 6)
        int sweetStart = barX + Math.round(barW * Mth.clamp((bp - 6.0F) / loopOut, 0.0F, 1.0F));
        int sweetEnd = barX + Math.round(barW * Mth.clamp((bp + 6.0F) / loopOut, 0.0F, 1.0F));
        gui.fill(sweetStart, angleBarY, sweetEnd, angleBarY + angleBarH, 0x662ECC71);

        // Zona Peligro (bp + 8 a loopOut)
        int dangerStart = barX + Math.round(barW * Mth.clamp((bp + 8.0F) / loopOut, 0.0F, 1.0F));
        gui.fill(dangerStart, angleBarY, barX + barW, angleBarY + angleBarH, 0x66FF2E43);

        // Relleno de angulo actual
        int angleFillW = Math.round(barW * angleRatio);
        int activeBarColor = inDanger ? 0xFFFF2E43 : (inSweetSpot ? 0xFF2ECC71 : 0xFFFFC107);
        if (angleFillW > 0) {
            gui.fill(barX, angleBarY + 1, barX + angleFillW, angleBarY + angleBarH - 1, activeBarColor);
        }

        // Marca blanca exacta del punto de equilibrio (balance point)
        int bpX = barX + Math.round(barW * Mth.clamp(bp / loopOut, 0.0F, 1.0F));
        gui.fill(bpX, angleBarY - 1, bpX + 1, angleBarY + angleBarH + 1, 0xFFFFFFFF);
    }
}
