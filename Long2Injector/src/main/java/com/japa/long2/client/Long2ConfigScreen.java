package com.japa.long2.client;

import com.japa.long2.config.Long2Config;
import com.japa.long2.core.Long128;
import com.japa.long2.scan.ScanReport;
import com.japa.long2.scan.StartupCompatibilityScanner;
import com.japa.long2.runtime.Long2Runtime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.math.BigInteger;

public final class Long2ConfigScreen extends Screen {
    private EditBox highBox;
    private EditBox lowBox;
    private Button enabledButton;
    private Button runtimeButton;
    private Button modeButton;
    private String status = "Pronto";

    public Long2ConfigScreen() {
        super(Component.literal("Long² Injector"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int fieldWidth = Math.min(280, width - 32);
        int left = center - fieldWidth / 2;

        highBox = new EditBox(font, left, 66, fieldWidth, 20, Component.literal("HIGH"));
        lowBox = new EditBox(font, left, 112, fieldWidth, 20, Component.literal("LOW"));
        highBox.setValue(Long2Config.INITIAL_HIGH.get());
        lowBox.setValue(Long2Config.INITIAL_LOW.get());
        addRenderableWidget(highBox);
        addRenderableWidget(lowBox);

        int gap = 4;
        int third = (fieldWidth - 2 * gap) / 3;
        enabledButton = addRenderableWidget(Button.builder(enabledText(), button -> {
            Long2Config.ENABLED.set(!Long2Config.ENABLED.get());
            Long2Config.SPEC.save();
            enabledButton.setMessage(enabledText());
            status = "Ativação atualizada";
        }).bounds(left, 148, third, 20).build());

        runtimeButton = addRenderableWidget(Button.builder(runtimeText(), button -> {
            Long2Config.RUNTIME_ADAPTERS.set(!Long2Config.RUNTIME_ADAPTERS.get());
            Long2Config.SPEC.save();
            runtimeButton.setMessage(runtimeText());
            status = "Adaptadores runtime atualizados";
        }).bounds(left + third + gap, 148, third, 20).build());

        modeButton = addRenderableWidget(Button.builder(modeText(), button -> {
            Long2Config.MODE.set(Long2Config.MODE.get() == Long2Config.NumericMode.SIGNED
                    ? Long2Config.NumericMode.UNSIGNED : Long2Config.NumericMode.SIGNED);
            Long2Config.SPEC.save();
            modeButton.setMessage(modeText());
            status = "Modo numérico atualizado";
        }).bounds(left + 2 * (third + gap), 148, third, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Aplicar HIGH / LOW"), button -> apply())
                .bounds(left, 180, fieldWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Examinar mods instalados"), button -> rescan())
                .bounds(left, 206, fieldWidth, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fechar"), button -> onClose())
                .bounds(center - 45, 238, 90, 20).build());
    }

    private Component enabledText() {
        return Component.literal("Long² " + (Long2Config.ENABLED.get() ? "ON" : "OFF"));
    }

    private Component runtimeText() {
        return Component.literal("Runtime " + (Long2Config.RUNTIME_ADAPTERS.get() ? "ON" : "OFF"));
    }

    private Component modeText() {
        return Component.literal(Long2Config.MODE.get().name());
    }

    private void apply() {
        try {
            long high = Long.parseLong(highBox.getValue().trim());
            long low = Long.parseLong(lowBox.getValue().trim());
            Long128 value = new Long128(high, low);
            Long2Config.INITIAL_HIGH.set(Long.toString(high));
            Long2Config.INITIAL_LOW.set(Long.toString(low));
            Long2Config.SPEC.save();
            Long2Runtime.setDefaultValue(value);
            status = "Valor aplicado e salvo";
        } catch (NumberFormatException exception) {
            status = "HIGH e LOW devem ser inteiros signed de 64 bits";
        }
    }

    private void rescan() {
        try {
            ScanReport report = StartupCompatibilityScanner.scanInstalledMods();
            status = "Scan: " + report.initMethods() + " init; " +
                    report.numericCandidates() + " candidatos; " + report.errors().size() + " erros";
        } catch (RuntimeException exception) {
            status = "Falha no scan: " + exception.getClass().getSimpleName();
        }
    }

    private String preview() {
        try {
            long high = Long.parseLong(highBox.getValue().trim());
            long low = Long.parseLong(lowBox.getValue().trim());
            BigInteger unsignedHigh = BigInteger.valueOf(high);
            BigInteger unsignedLow = BigInteger.valueOf(low);
            BigInteger wordMask = BigInteger.ONE.shiftLeft(64);
            if (high < 0) unsignedHigh = unsignedHigh.add(wordMask);
            if (low < 0) unsignedLow = unsignedLow.add(wordMask);
            BigInteger bits = unsignedHigh.shiftLeft(64).add(unsignedLow);
            return Long2Config.MODE.get() == Long2Config.NumericMode.UNSIGNED
                    ? bits.toString()
                    : (high < 0 ? bits.subtract(BigInteger.ONE.shiftLeft(128)) : bits).toString();
        } catch (RuntimeException exception) {
            return "entrada inválida";
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 27, 0xFFFFFF);
        graphics.drawString(font, "HIGH — 64 bits superiores", width / 2 - Math.min(140, width / 2 - 8), 53, 0xA0C8FF);
        graphics.drawString(font, "LOW — 64 bits inferiores", width / 2 - Math.min(140, width / 2 - 8), 99, 0xA0C8FF);
        graphics.drawCenteredString(font, "Valor: " + preview(), width / 2, 267, 0xB8D5FF);

        ScanReport report = StartupCompatibilityScanner.lastReport();
        String scanLine = "Mods " + report.scannedMods() + " | classes " + report.scannedClasses() +
                " | init " + report.initMethods() + " | numéricos " + report.numericCandidates();
        graphics.drawCenteredString(font, scanLine, width / 2, 283, 0xAAAAAA);
        graphics.drawCenteredString(font, status, width / 2, 305, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(null);
    }
}
