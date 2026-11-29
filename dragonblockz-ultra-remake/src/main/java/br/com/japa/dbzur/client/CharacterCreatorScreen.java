package br.com.japa.dbzur.client;

import br.com.japa.dbzur.core.appearance.RaceAppearanceCatalog;
import br.com.japa.dbzur.core.progression.ICharacterProgression;
import br.com.japa.dbzur.core.progression.ProgressionCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public final class CharacterCreatorScreen extends Screen {
    private static final List<String> ERAS = RaceAppearanceCatalog.ERAS;
    private static final int COLUMNS = 6;
    private final Screen parent;
    private String selectedRace = "human";
    private String selectedEra = "z";
    private int noseStyle;
    private int mouthStyle;
    private int eyeStyle;
    private int hairStyle = 1;
    private int hairColor;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int gridX;
    private int gridY;
    private int cellWidth;
    private int cellHeight;
    private int optionsY;
    private int eraY;

    public CharacterCreatorScreen(Screen parent) {
        super(Component.translatable("screen.dbzur.character_creator"));
        this.parent = parent;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.getCapability(ProgressionCapability.PLAYER).ifPresent(this::readAppearance);
        }
    }

    private void readAppearance(ICharacterProgression appearance) {
        if (RaceAppearanceCatalog.supportsRace(appearance.getRaceId())) {
            selectedRace = appearance.getRaceId();
        }
        if (RaceAppearanceCatalog.supportsEra(appearance.getAppearanceEra())) {
            selectedEra = appearance.getAppearanceEra();
        }
        noseStyle = appearance.getNoseStyle();
        mouthStyle = appearance.getMouthStyle();
        eyeStyle = appearance.getEyeStyle();
        hairStyle = appearance.getHairStyle();
        hairColor = appearance.getHairColor();
    }

    @Override
    protected void init() {
        calculateLayout();
    }

    private void calculateLayout() {
        panelWidth = Math.min(760, width - 16);
        panelHeight = Math.min(430, height - 16);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        eraY = panelY + 34;
        gridX = panelX + 10;
        gridY = panelY + 60;
        cellWidth = (panelWidth - 20) / COLUMNS;
        cellHeight = Math.max(24, (panelHeight - 98) / 4);
        optionsY = panelY + panelHeight - 29;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        calculateLayout();

        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF0121929);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 2, 0xFF55BCE8);
        graphics.fill(panelX, panelY + panelHeight - 2, panelX + panelWidth, panelY + panelHeight, 0xFF263C59);

        graphics.drawCenteredString(font, Component.translatable("screen.dbzur.character_creator"), width / 2, panelY + 10, 0xFFF4F7FF);
        graphics.drawString(font, Component.translatable("screen.dbzur.choose_race"), panelX + 12, panelY + 45, 0xFFB9CBE0);
        graphics.drawString(font, Component.translatable(RaceAppearanceCatalog.translationKey(selectedRace)), panelX + 112, panelY + 45, 0xFF7DD6F4);

        renderEraTabs(graphics);
        renderRaceGrid(graphics, mouseX, mouseY);
        renderAppearanceOptions(graphics);

        graphics.drawString(font, Component.translatable("screen.dbzur.open_key_hint"), panelX + 10, panelY + panelHeight - 12, 0xFF8596AC);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderEraTabs(GuiGraphics graphics) {
        int totalWidth = panelWidth - 24;
        int tabWidth = totalWidth / ERAS.size();
        for (int index = 0; index < ERAS.size(); index++) {
            String era = ERAS.get(index);
            int x = panelX + 12 + index * tabWidth;
            boolean selected = era.equals(selectedEra);
            graphics.fill(x, eraY, x + tabWidth - 4, eraY + 18, selected ? 0xFF24658C : 0xFF263247);
            graphics.fill(x, eraY, x + tabWidth - 4, eraY + 1, selected ? 0xFF7DE0FF : 0xFF40516B);
            graphics.drawCenteredString(font, Component.translatable("screen.dbzur.era." + era),
                x + (tabWidth - 4) / 2, eraY + 5, selected ? 0xFFFFFFFF : 0xFFB7C4D5);
        }
    }

    private void renderRaceGrid(GuiGraphics graphics, int mouseX, int mouseY) {
        List<String> races = RaceAppearanceCatalog.RACE_IDS;
        int imageSize = Math.max(18, Math.min(42, Math.min(cellWidth - 8, cellHeight - 5)));
        for (int index = 0; index < races.size(); index++) {
            String race = races.get(index);
            int column = index % COLUMNS;
            int row = index / COLUMNS;
            int x = gridX + column * cellWidth;
            int y = gridY + row * cellHeight;
            boolean selected = race.equals(selectedRace);
            boolean hovered = mouseX >= x && mouseX < x + cellWidth - 2
                && mouseY >= y && mouseY < y + cellHeight - 2;

            graphics.fill(x, y, x + cellWidth - 2, y + cellHeight - 2,
                selected ? 0xFF244F6B : hovered ? 0xFF263D56 : 0xFF1A2638);
            if (selected) {
                graphics.fill(x, y, x + cellWidth - 2, y + 2, 0xFF72D8FF);
                graphics.fill(x, y + cellHeight - 4, x + cellWidth - 2, y + cellHeight - 2, 0xFF72D8FF);
            }

            ResourceLocation portrait = RaceAppearanceCatalog.portraitTexture(race, selectedEra);
            int imageX = x + (cellWidth - 2 - imageSize) / 2;
            int imageY = y + (cellHeight >= 48
                ? Math.max(1, (cellHeight - imageSize - 11) / 2)
                : Math.max(1, (cellHeight - imageSize) / 2));
            graphics.blit(portrait, imageX, imageY, 0, 0, imageSize, imageSize, 64, 64);
            if (cellHeight >= 48) {
                String label = compactName(Component.translatable(RaceAppearanceCatalog.translationKey(race)).getString());
                graphics.drawCenteredString(font, label, x + (cellWidth - 2) / 2,
                    y + cellHeight - 11, selected ? 0xFFFFFFFF : 0xFFB8C7D8);
            }

            if (hovered || selected) {
                Component name = Component.translatable(RaceAppearanceCatalog.translationKey(race));
                graphics.renderTooltip(font, name, mouseX, mouseY);
            }
        }
    }

    private static String compactName(String name) {
        if (name.length() <= 13) {
            return name;
        }
        return name.substring(0, 12) + "…";
    }

    private void renderAppearanceOptions(GuiGraphics graphics) {
        String[] labels = {
            "Nose " + (noseStyle + 1),
            "Mouth " + (mouthStyle + 1),
            "Eyes " + (eyeStyle + 1),
            "Hair " + (hairStyle + 1),
            "Color " + (hairColor + 1)
        };
        int gap = 3;
        int startX = panelX + 10;
        int totalWidth = panelWidth - 20;
        int buttonWidth = (totalWidth - gap * 4) / 5;
        for (int index = 0; index < labels.length; index++) {
            int x = startX + index * (buttonWidth + gap);
            graphics.fill(x, optionsY, x + buttonWidth, optionsY + 20, 0xFF2C4561);
            graphics.fill(x, optionsY, x + buttonWidth, optionsY + 1, 0xFF4E779C);
            graphics.drawCenteredString(font, labels[index], x + buttonWidth / 2, optionsY + 6, 0xFFE5F1FC);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        calculateLayout();

        int totalWidth = panelWidth - 24;
        int tabWidth = totalWidth / ERAS.size();
        if (mouseY >= eraY && mouseY < eraY + 18) {
            for (int index = 0; index < ERAS.size(); index++) {
                int x = panelX + 12 + index * tabWidth;
                if (mouseX >= x && mouseX < x + tabWidth - 4) {
                    selectedEra = ERAS.get(index);
                    sendCommand("dbzur appearance era " + selectedEra);
                    return true;
                }
            }
        }

        if (mouseX >= gridX && mouseX < gridX + cellWidth * COLUMNS
            && mouseY >= gridY && mouseY < gridY + cellHeight * 4) {
            int column = (int) ((mouseX - gridX) / cellWidth);
            int row = (int) ((mouseY - gridY) / cellHeight);
            if (column >= 0 && column < COLUMNS && row >= 0 && row < 4) {
                int index = row * COLUMNS + column;
                if (index < RaceAppearanceCatalog.RACE_IDS.size()) {
                    selectedRace = RaceAppearanceCatalog.RACE_IDS.get(index);
                    sendCommand("dbzur race " + selectedRace);
                    return true;
                }
            }
        }

        int optionGap = 3;
        int optionWidth = (panelWidth - 20 - optionGap * 4) / 5;
        int optionStart = panelX + 10;
        if (mouseX >= optionStart && mouseX < optionStart + panelWidth - 20
            && mouseY >= optionsY && mouseY < optionsY + 20) {
            int relativeX = (int) mouseX - optionStart;
            int index = relativeX / (optionWidth + optionGap);
            if (index >= 0 && index < 5 && relativeX % (optionWidth + optionGap) < optionWidth) {
                switch (index) {
                    case 0 -> noseStyle = (noseStyle + 1) % RaceAppearanceCatalog.NOSE_STYLES;
                    case 1 -> mouthStyle = (mouthStyle + 1) % RaceAppearanceCatalog.MOUTH_STYLES;
                    case 2 -> eyeStyle = (eyeStyle + 1) % RaceAppearanceCatalog.EYE_STYLES;
                    case 3 -> hairStyle = (hairStyle + 1) % RaceAppearanceCatalog.HAIR_STYLES;
                    case 4 -> hairColor = (hairColor + 1) % 8;
                    default -> {
                        return false;
                    }
                }
                sendCommand("dbzur appearance face " + (noseStyle + 1) + " " + (mouthStyle + 1) + " " + (eyeStyle + 1));
                sendCommand("dbzur appearance hair " + (hairStyle + 1) + " " + (hairColor + 1));
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void sendCommand(String command) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.connection != null) {
            minecraft.player.connection.sendCommand(command);
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
