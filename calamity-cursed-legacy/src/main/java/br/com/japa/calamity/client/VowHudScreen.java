package br.com.japa.calamity.client;

import br.com.japa.calamity.network.VowNetwork;
import br.com.japa.calamity.vow.VowCatalog;
import br.com.japa.calamity.vow.VowOption;
import br.com.japa.calamity.vow.VowService;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class VowHudScreen extends Screen {
    private static final int PANEL_WIDTH = 440;
    private static final int PANEL_HEIGHT = 390;
    private static final int CYAN = 0xFF55DDEE;
    private static final int MUTED = 0xFF9BAFBD;
    private static final int PANEL = 0xF0121B28;
    private static final int PANEL_INNER = 0xFF1A2938;

    private final List<String> sacrificeIds = new ArrayList<>(VowCatalog.sacrifices().keySet());
    private final List<String> rewardIds = new ArrayList<>(VowCatalog.rewards().keySet());
    private final List<String> activations = VowCatalog.ACTIVATIONS;
    private final List<String> durations = VowCatalog.DURATIONS;
    private final List<String> scopes = VowCatalog.TARGETS;
    private final List<String> conditions = new ArrayList<>();

    private int sacrificeIndex;
    private int rewardIndex;
    private int activationIndex;
    private int durationIndex;
    private int scopeIndex;
    private int conditionIndex;
    private EditBox nameInput;
    private EditBox moveInput;
    private String selectedTab = "forge";

    public VowHudScreen() {
        super(Component.literal("Cursed Legacy — Binding Vows"));
        conditions.add("none");
        conditions.addAll(VowCatalog.CONDITIONS);
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        nameInput = new EditBox(font, left + 18, top + 72, 190, 20, Component.literal("Vow name"));
        nameInput.setMaxLength(40);
        nameInput.setValue("New Binding Vow");
        addRenderableWidget(nameInput);

        moveInput = new EditBox(font, left + 218, top + 72, 204, 20, Component.literal("Move ID"));
        moveInput.setMaxLength(64);
        moveInput.setValue("none");
        addRenderableWidget(moveInput);

        addRenderableWidget(Button.builder(Component.literal("SACRIFICE  ‹"), button -> cycleSacrifice(-1))
                .bounds(left + 18, top + 112, 198, 22).build());
        addRenderableWidget(Button.builder(Component.literal("SACRIFICE  ›"), button -> cycleSacrifice(1))
                .bounds(left + 222, top + 112, 200, 22).build());
        addRenderableWidget(Button.builder(Component.literal("REWARD  ‹"), button -> cycleReward(-1))
                .bounds(left + 18, top + 160, 198, 22).build());
        addRenderableWidget(Button.builder(Component.literal("REWARD  ›"), button -> cycleReward(1))
                .bounds(left + 222, top + 160, 200, 22).build());

        addRenderableWidget(Button.builder(Component.literal("ACTIVATION  ‹"), button -> cycleActivation(-1))
                .bounds(left + 18, top + 208, 128, 22).build());
        addRenderableWidget(Button.builder(Component.literal("ACTIVATION  ›"), button -> cycleActivation(1))
                .bounds(left + 150, top + 208, 128, 22).build());
        addRenderableWidget(Button.builder(Component.literal("DURATION  ‹"), button -> cycleDuration(-1))
                .bounds(left + 284, top + 208, 66, 22).build());
        addRenderableWidget(Button.builder(Component.literal("DURATION  ›"), button -> cycleDuration(1))
                .bounds(left + 354, top + 208, 68, 22).build());

        addRenderableWidget(Button.builder(Component.literal("TARGET  ‹"), button -> cycleScope(-1))
                .bounds(left + 18, top + 240, 128, 22).build());
        addRenderableWidget(Button.builder(Component.literal("TARGET  ›"), button -> cycleScope(1))
                .bounds(left + 150, top + 240, 128, 22).build());
        addRenderableWidget(Button.builder(Component.literal("CONDITION  ‹"), button -> cycleCondition(-1))
                .bounds(left + 284, top + 240, 66, 22).build());
        addRenderableWidget(Button.builder(Component.literal("CONDITION  ›"), button -> cycleCondition(1))
                .bounds(left + 354, top + 240, 68, 22).build());

        addRenderableWidget(Button.builder(Component.literal("FORGE VOW"), button -> submitVow())
                .bounds(left + 18, top + 320, 198, 28).build());
        addRenderableWidget(Button.builder(Component.literal("REFRESH PROFILE"), button -> VowNetwork.requestProfile())
                .bounds(left + 222, top + 320, 200, 28).build());
    }

    private void cycleSacrifice(int direction) {
        sacrificeIndex = wrap(sacrificeIndex + direction, sacrificeIds.size());
    }

    private void cycleReward(int direction) {
        rewardIndex = wrap(rewardIndex + direction, rewardIds.size());
    }

    private void cycleActivation(int direction) {
        activationIndex = wrap(activationIndex + direction, activations.size());
    }

    private void cycleDuration(int direction) {
        durationIndex = wrap(durationIndex + direction, durations.size());
    }

    private void cycleScope(int direction) {
        scopeIndex = wrap(scopeIndex + direction, scopes.size());
    }

    private void cycleCondition(int direction) {
        conditionIndex = wrap(conditionIndex + direction, conditions.size());
    }

    private static int wrap(int value, int size) {
        return (value % size + size) % size;
    }

    private void submitVow() {
        String scope = scopes.get(scopeIndex);
        String move = scope.equals("body") ? "none" : moveInput.getValue().trim();
        String activation = activations.get(activationIndex);
        String condition = activation.equals("conditional") ? conditions.get(conditionIndex) : "none";
        try {
            VowService.resultingLinks(ClientHudState.profile().getLong("links"),
                    List.of(sacrificeIds.get(sacrificeIndex)), List.of(rewardIds.get(rewardIndex)));
            if (nameInput.getValue().isBlank()) {
                ClientHudState.setStatus("ERRO: informe um nome para o voto.");
                return;
            }
            if (scope.equals("move") && !move.matches("[a-z0-9_.:-]{1,64}")) {
                ClientHudState.setStatus("ERRO: informe um ID de golpe valido.");
                return;
            }
            VowNetwork.createVow(nameInput.getValue().trim(), sacrificeIds.get(sacrificeIndex),
                    rewardIds.get(rewardIndex), activation, durations.get(durationIndex),
                    scope, condition, move);
            ClientHudState.setStatus("Enviando voto ao servidor...");
        } catch (IllegalArgumentException exception) {
            ClientHudState.setStatus("ERRO: " + exception.getMessage());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        graphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF263B4B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, PANEL);
        graphics.fill(left + 8, top + 8, left + PANEL_WIDTH - 8, top + 42, 0xFF0C121B);
        graphics.fill(left + 12, top + 48, left + PANEL_WIDTH - 12, top + 101, PANEL_INNER);
        graphics.fill(left + 12, top + 106, left + PANEL_WIDTH - 12, top + 145, PANEL_INNER);
        graphics.fill(left + 12, top + 154, left + PANEL_WIDTH - 12, top + 193, PANEL_INNER);
        graphics.fill(left + 12, top + 200, left + PANEL_WIDTH - 12, top + 270, PANEL_INNER);
        graphics.fill(left + 12, top + 274, left + PANEL_WIDTH - 12, top + 310, 0xFF101B27);
        graphics.fill(left + 12, top + 314, left + PANEL_WIDTH - 12, top + 352, 0xFF101B27);

        graphics.drawCenteredString(font, "CURSED LEGACY  /  BINDING VOWS", width / 2, top + 17, CYAN);
        graphics.drawString(font, "NAME", left + 18, top + 57, MUTED);
        graphics.drawString(font, "BOUND MOVE ID", left + 218, top + 57, MUTED);

        VowOption sacrifice = VowCatalog.sacrifice(sacrificeIds.get(sacrificeIndex)).orElseThrow();
        VowOption reward = VowCatalog.reward(rewardIds.get(rewardIndex)).orElseThrow();
        graphics.drawString(font, sacrifice.title(), left + 20, top + 136, 0xFFFFFFFF);
        graphics.drawString(font, "+" + sacrifice.links() + " LINKS", left + 330, top + 136, CYAN);
        graphics.drawString(font, reward.title(), left + 20, top + 184, 0xFFFFFFFF);
        graphics.drawString(font, "-" + reward.links() + " LINKS", left + 330, top + 184, 0xFFFFB86B);

        graphics.drawString(font, "ACTIVATION: " + activations.get(activationIndex), left + 18, top + 198, MUTED);
        graphics.drawString(font, "DURATION: " + durations.get(durationIndex), left + 284, top + 198, MUTED);
        graphics.drawString(font, "TARGET: " + scopes.get(scopeIndex), left + 18, top + 230, MUTED);
        graphics.drawString(font, "CONDITION: " + conditions.get(conditionIndex), left + 284, top + 230, MUTED);

        CompoundTag profile = ClientHudState.profile();
        long links = profile.getLong("links");
        int earned = sacrifice.links();
        int spent = reward.links();
        long projected = links + earned - spent;
        graphics.drawString(font, "LINKS: " + links + "  |  +" + earned + " / -" + spent
                        + "  |  AFTER: " + projected,
                left + 18, top + 260, projected >= 0 && projected <= 12 ? CYAN : 0xFFFF6B6B);
        graphics.drawString(font, "VOWS SAVED: " + profile.getList("custom_vows", 10).size() + "/32",
                left + 300, top + 260, MUTED);

        renderSavedVows(graphics, left, top, profile);
        graphics.drawString(font, ClientHudState.status(), left + 18, top + 356, 0xFFFFFFFF);
        graphics.drawString(font, "G opens the central HUD  •  ESC closes this panel", left + 18, top + 374, MUTED);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderSavedVows(GuiGraphics graphics, int left, int top, CompoundTag profile) {
        ListTag vows = profile.getList("custom_vows", 10);
        if (vows.isEmpty()) {
            graphics.drawString(font, "No custom vows saved yet.", left + 18, top + 292, MUTED);
            return;
        }
        int count = Math.min(2, vows.size());
        for (int i = 0; i < count; i++) {
            CompoundTag vow = vows.getCompound(vows.size() - 1 - i);
            graphics.drawString(font, vow.getString("name") + "  [" + vow.getString("sacrifice")
                    + " → " + vow.getString("reward") + "]",
                    left + 18, top + 286 + i * 12, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
