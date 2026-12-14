package com.originalverse.client.screen;

import com.originalverse.domain.CharacterCatalog;
import com.originalverse.domain.EnergyDiscipline;
import com.originalverse.domain.SpeciesCatalog;
import com.originalverse.domain.SpeciesDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class CharacterCreationScreen extends Screen {
    private static final int PANEL_WIDTH = 370;
    private static final int PANEL_HEIGHT = 252;

    private final List<SpeciesDefinition> species = SpeciesCatalog.all();
    private final List<String> classes = CharacterCatalog.classIds();
    private final List<String> professions = CharacterCatalog.professionIds();
    private final List<String> disciplines = CharacterCatalog.energyDisciplineIds();
    private final List<String> phenotypes = CharacterCatalog.phenotypeIds();

    private int primaryIndex;
    private int secondaryIndex;
    private int primaryLineage = 1;
    private int secondaryLineage = 1;
    private int phenotypeIndex;
    private int classIndex;
    private int professionIndex;
    private int disciplineIndex;
    private boolean hybrid;

    private Button primaryButton;
    private Button primaryLineageButton;
    private Button formButton;
    private Button secondaryButton;
    private Button secondaryLineageButton;
    private Button phenotypeButton;
    private Button classButton;
    private Button professionButton;
    private Button disciplineButton;

    public CharacterCreationScreen() {
        super(Component.translatable("screen.originalverse.character.title"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(3, (this.height - PANEL_HEIGHT) / 2);
        int buttonX = left + 126;
        int buttonWidth = PANEL_WIDTH - 138;

        primaryButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            primaryIndex = (primaryIndex + 1) % species.size();
            secondaryIndex = 0;
            primaryLineage = 1;
            disciplineIndex = disciplines.indexOf(EnergyDiscipline.defaultForSpecies(primary().id()).id());
            if (disciplineIndex < 0) disciplineIndex = 0;
            if (CharacterCatalog.compatibleSecondarySpecies(primary().id()).isEmpty()) hybrid = false;
            refreshButtons();
        }).bounds(buttonX, top + 36, buttonWidth, 18).build());

        primaryLineageButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            primaryLineage = primaryLineage % primary().lineages().size() + 1;
            refreshButtons();
        }).bounds(buttonX, top + 56, buttonWidth, 18).build());

        formButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            if (!hybrid && CharacterCatalog.compatibleSecondarySpecies(primary().id()).isEmpty()) return;
            hybrid = !hybrid;
            secondaryIndex = 0;
            refreshButtons();
        }).bounds(buttonX, top + 76, buttonWidth, 18).build());

        secondaryButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            List<String> options = secondaryIds();
            if (!options.isEmpty()) secondaryIndex = (secondaryIndex + 1) % options.size();
            secondaryLineage = 1;
            refreshButtons();
        }).bounds(buttonX, top + 96, buttonWidth, 18).build());

        secondaryLineageButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            secondaryLineage = secondaryLineage % secondary().lineages().size() + 1;
            refreshButtons();
        }).bounds(buttonX, top + 116, buttonWidth, 18).build());

        phenotypeButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            phenotypeIndex = (phenotypeIndex + 1) % phenotypes.size();
            refreshButtons();
        }).bounds(buttonX, top + 136, buttonWidth, 18).build());

        classButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            classIndex = (classIndex + 1) % classes.size();
            refreshButtons();
        }).bounds(buttonX, top + 156, buttonWidth, 18).build());

        professionButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            professionIndex = (professionIndex + 1) % professions.size();
            refreshButtons();
        }).bounds(buttonX, top + 176, buttonWidth, 18).build());

        disciplineButton = addRenderableWidget(Button.builder(Component.empty(), button -> {
            disciplineIndex = (disciplineIndex + 1) % disciplines.size();
            refreshButtons();
        }).bounds(buttonX, top + 196, buttonWidth, 18).build());

        int footerY = top + 224;
        int footerWidth = (PANEL_WIDTH - 34) / 2;
        addRenderableWidget(Button.builder(Component.translatable("screen.originalverse.cancel"), button -> onClose())
                .bounds(left + 12, footerY, footerWidth, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.originalverse.save"), button -> saveProfile())
                .bounds(left + 22 + footerWidth, footerY, footerWidth, 20).build());

        refreshButtons();
    }

    private SpeciesDefinition primary() {
        return species.get(Math.floorMod(primaryIndex, species.size()));
    }

    private SpeciesDefinition secondary() {
        SpeciesDefinition match = SpeciesCatalog.find(selectedSecondaryId());
        return match == null ? primary() : match;
    }

    private List<String> secondaryIds() {
        return CharacterCatalog.compatibleSecondarySpecies(primary().id());
    }

    private String selectedSecondaryId() {
        List<String> options = secondaryIds();
        if (options.isEmpty()) return primary().id();
        return options.get(Math.floorMod(secondaryIndex, options.size()));
    }

    private String currentPhenotype() {
        return phenotypes.get(Math.floorMod(phenotypeIndex, phenotypes.size()));
    }

    private void refreshButtons() {
        if (primaryButton == null) return;
        primaryButton.setMessage(Component.literal(primary().displayName()));
        primaryLineageButton.setMessage(Component.literal(primary().lineages().get(primaryLineage - 1)));
        formButton.setMessage(Component.translatable(hybrid
                ? "screen.originalverse.form.hybrid" : "screen.originalverse.form.pure"));
        formButton.active = hybrid || !CharacterCatalog.compatibleSecondarySpecies(primary().id()).isEmpty();
        secondaryButton.setMessage(Component.literal(secondary().displayName()));
        secondaryLineageButton.setMessage(Component.literal(secondary().lineages().get(secondaryLineage - 1)));
        phenotypeButton.setMessage(Component.literal(humanize(currentPhenotype())));
        classButton.setMessage(Component.literal(humanize(classes.get(classIndex))));
        professionButton.setMessage(Component.literal(humanize(professions.get(professionIndex))));
        String discipline = currentDiscipline();
        boolean affinity = EnergyDiscipline.affinityForSpecies(primary().id()).id().equals(discipline)
                || (hybrid && EnergyDiscipline.affinityForSpecies(secondary().id()).id().equals(discipline));
        disciplineButton.setMessage(Component.literal(humanize(discipline) + (affinity ? " ★" : "")));
        secondaryButton.active = hybrid;
        secondaryLineageButton.active = hybrid;
        phenotypeButton.active = hybrid;
    }

    private String currentDiscipline() {
        return disciplines.get(Math.floorMod(disciplineIndex, disciplines.size()));
    }

    private void saveProfile() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.connection == null) return;

        if (hybrid) {
            minecraft.player.connection.sendCommand("originalverse hybrid " + primary().id() + " "
                    + primaryLineage + " " + selectedSecondaryId() + " " + secondaryLineage + " "
                    + currentPhenotype());
        } else {
            minecraft.player.connection.sendCommand("originalverse choose " + primary().id() + " " + primaryLineage);
        }
        minecraft.player.connection.sendCommand("originalverse class " + classes.get(classIndex));
        minecraft.player.connection.sendCommand("originalverse profession " + professions.get(professionIndex));
        minecraft.player.connection.sendCommand("originalverse discipline " + currentDiscipline());
        minecraft.setScreen(null);
    }

    private static String humanize(String value) {
        String[] words = value.replace('_', ' ').split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) continue;
            if (!result.isEmpty()) result.append(' ');
            result.append(word.substring(0, 1).toUpperCase(Locale.ROOT));
            if (word.length() > 1) result.append(word.substring(1));
        }
        return result.toString();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(3, (this.height - PANEL_HEIGHT) / 2);
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE9121B2B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFF55D6C2);
        graphics.fill(left, top, left + 2, top + PANEL_HEIGHT, 0xFF55D6C2);
        graphics.fill(left + PANEL_WIDTH - 2, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF34465C);
        graphics.fill(left, top + PANEL_HEIGHT - 2, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF34465C);

        graphics.drawString(font, Component.translatable("screen.originalverse.character.title"),
                left + 12, top + 10, 0xFFEAF5FF, false);
        graphics.drawString(font, Component.translatable("screen.originalverse.character.subtitle"),
                left + 12, top + 23, 0xFF8FA8C3, false);

        drawLabel(graphics, "screen.originalverse.primary_species", left + 12, top + 41);
        drawLabel(graphics, "screen.originalverse.primary_lineage", left + 12, top + 61);
        drawLabel(graphics, "screen.originalverse.form", left + 12, top + 81);
        drawLabel(graphics, "screen.originalverse.secondary_species", left + 12, top + 101);
        drawLabel(graphics, "screen.originalverse.secondary_lineage", left + 12, top + 121);
        drawLabel(graphics, "screen.originalverse.phenotype", left + 12, top + 141);
        drawLabel(graphics, "screen.originalverse.class", left + 12, top + 161);
        drawLabel(graphics, "screen.originalverse.profession", left + 12, top + 181);
        drawLabel(graphics, "screen.originalverse.energy_discipline", left + 12, top + 201);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawLabel(GuiGraphics graphics, String key, int x, int y) {
        graphics.drawString(font, Component.translatable(key), x, y, 0xFFAFC1D6, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
