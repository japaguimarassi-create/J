package br.com.japa.calamity.client;

import br.com.japa.calamity.network.VowNetwork;
import br.com.japa.calamity.vow.VowCatalog;
import br.com.japa.calamity.vow.VowOption;
import br.com.japa.calamity.vow.VowService;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class BindingVowScreen extends Screen {
    private static final ResourceLocation PANEL = new ResourceLocation(
            "calamity", "textures/gui/panels/vow_builder.png");
    private final Screen parent;
    private int panelLeft;
    private int panelTop;
    private EditBox nameInput;
    private EditBox moveInput;
    private Button sacrificeButton;
    private Button rewardButton;
    private Button activationButton;
    private Button durationButton;
    private Button scopeButton;
    private Button conditionButton;

    private final List<String> sacrifices = new ArrayList<>(VowCatalog.sacrifices().keySet());
    private final List<String> rewards = new ArrayList<>(VowCatalog.rewards().keySet());
    private int sacrificeIndex;
    private int rewardIndex;
    private int activationIndex;
    private int durationIndex = 2;
    private int scopeIndex;
    private int conditionIndex;

    public BindingVowScreen(Screen parent) {
        super(Component.literal("Binding Vows"));
        this.parent = parent;
        sacrifices.sort(Comparator.naturalOrder());
        rewards.sort(Comparator.naturalOrder());
    }

    @Override
    protected void init() {
        panelLeft = (this.width - 600) / 2;
        panelTop = Math.max(8, (this.height - 342) / 2);
        VowNetwork.requestProfile();

        nameInput = new EditBox(font, panelLeft + 22, panelTop + 61, 244, 20,
                Component.literal("Nome do voto"));
        nameInput.setMaxLength(40);
        nameInput.setValue("Novo voto");
        addRenderableWidget(nameInput);

        sacrificeButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 94, 244,
                "Sacrifício: " + sacrifices.get(sacrificeIndex),
                () -> {
                    sacrificeIndex = (sacrificeIndex + 1) % sacrifices.size();
                    sacrificeButton.setMessage(Component.literal("Sacrifício: " + sacrifices.get(sacrificeIndex)));
                }));

        rewardButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 120, 244,
                "Recompensa: " + rewards.get(rewardIndex),
                () -> {
                    rewardIndex = (rewardIndex + 1) % rewards.size();
                    rewardButton.setMessage(Component.literal("Recompensa: " + rewards.get(rewardIndex)));
                }));

        activationButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 146, 244,
                "Ativação: " + VowCatalog.ACTIVATIONS.get(activationIndex),
                () -> {
                    activationIndex = (activationIndex + 1) % VowCatalog.ACTIVATIONS.size();
                    activationButton.setMessage(Component.literal("Ativação: " + VowCatalog.ACTIVATIONS.get(activationIndex)));
                }));

        durationButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 172, 244,
                "Duração: " + VowCatalog.DURATIONS.get(durationIndex),
                () -> {
                    durationIndex = (durationIndex + 1) % VowCatalog.DURATIONS.size();
                    durationButton.setMessage(Component.literal("Duração: " + VowCatalog.DURATIONS.get(durationIndex)));
                }));

        scopeButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 198, 244,
                "Alvo: " + VowCatalog.TARGETS.get(scopeIndex),
                () -> {
                    scopeIndex = (scopeIndex + 1) % VowCatalog.TARGETS.size();
                    scopeButton.setMessage(Component.literal("Alvo: " + VowCatalog.TARGETS.get(scopeIndex)));
                }));

        conditionButton = addRenderableWidget(makeCycleButton(
                panelLeft + 22, panelTop + 224, 244,
                "Condição: " + VowCatalog.CONDITIONS.get(conditionIndex),
                () -> {
                    conditionIndex = (conditionIndex + 1) % VowCatalog.CONDITIONS.size();
                    conditionButton.setMessage(Component.literal("Condição: " + VowCatalog.CONDITIONS.get(conditionIndex)));
                }));

        moveInput = new EditBox(font, panelLeft + 22, panelTop + 277, 244, 20,
                Component.literal("ID do golpe"));
        moveInput.setMaxLength(64);
        moveInput.setValue("black_flash");
        addRenderableWidget(moveInput);

        addRenderableWidget(Button.builder(Component.literal("CRIAR VOTO"), button -> submit())
                .bounds(panelLeft + 22, panelTop + 310, 116, 20).build());
        addRenderableWidget(Button.builder(Component.literal("VOLTAR"), button ->
                Minecraft.getInstance().setScreen(parent))
                .bounds(panelLeft + 150, panelTop + 310, 116, 20).build());
        addRenderableWidget(Button.builder(Component.literal("ATUALIZAR"), button ->
                VowNetwork.requestProfile())
                .bounds(panelLeft + 324, panelTop + 310, 244, 20).build());
    }

    private Button makeCycleButton(int x, int y, int width, String label, Runnable action) {
        return Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, width, 20).build();
    }

    private void submit() {
        String sacrifice = sacrifices.get(sacrificeIndex);
        String reward = rewards.get(rewardIndex);
        String activation = VowCatalog.ACTIVATIONS.get(activationIndex);
        String duration = VowCatalog.DURATIONS.get(durationIndex);
        String scope = VowCatalog.TARGETS.get(scopeIndex);
        String condition = activation.equals("conditional")
                ? VowCatalog.CONDITIONS.get(conditionIndex) : "none";
        String move = scope.equals("move") ? moveInput.getValue().trim() : "none";

        if (nameInput.getValue().isBlank()) {
            ClientHudState.setStatus("ERRO: informe um nome para o voto.");
            return;
        }
        if (scope.equals("move") && !move.matches("[a-z0-9_.:-]{1,64}")) {
            ClientHudState.setStatus("ERRO: informe um ID de golpe valido.");
            return;
        }
        try {
            VowService.resultingLinks(ClientHudState.getLong("links"),
                    List.of(sacrifice), List.of(reward));
            VowNetwork.createVow(nameInput.getValue().trim(), sacrifice, reward,
                    activation, duration, scope, condition, move);
            ClientHudState.setStatus("Enviando voto ao servidor para validação...");
        } catch (IllegalArgumentException exception) {
            ClientHudState.setStatus("ERRO: " + exception.getMessage());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.blit(PANEL, panelLeft, panelTop, 0, 0, 600, 342, 600, 342);
        graphics.drawString(font, "BINDING VOWS", panelLeft + 22, panelTop + 15, 0xFFEAF7FF, false);
        graphics.drawString(font, "FORJA DE VOTOS · SACRIFÍCIO → LINKS → RECOMPENSA",
                panelLeft + 22, panelTop + 31, 0xFF88A5C1, false);

        graphics.drawString(font, "NOME DO VOTO", panelLeft + 22, panelTop + 49, 0xFF8199B2, false);
        graphics.drawString(font, "CONFIGURAÇÃO", panelLeft + 22, panelTop + 84, 0xFF8199B2, false);
        graphics.drawString(font, "GOLPE VINCULADO (APENAS ALVO MOVE)", panelLeft + 22,
                panelTop + 263, 0xFF8199B2, false);

        int right = panelLeft + 294;
        graphics.fill(right, panelTop + 48, panelLeft + 578, panelTop + 294, 0xB5111D31);
        graphics.drawString(font, "PRÉVIA DO SACRIFÍCIO", right + 12, panelTop + 60, 0xFFFFD27A, false);
        VowOption sacrifice = VowCatalog.sacrifice(sacrifices.get(sacrificeIndex)).orElse(null);
        VowOption reward = VowCatalog.reward(rewards.get(rewardIndex)).orElse(null);
        if (sacrifice != null) {
            graphics.drawString(font, sacrifice.title(), right + 12, panelTop + 80, 0xFFEAF3FC, false);
            graphics.drawString(font, "+" + sacrifice.links() + " Links", right + 12,
                    panelTop + 94, 0xFF70DAB5, false);
        }
        graphics.drawString(font, "RECOMPENSA", right + 12, panelTop + 119, 0xFF8199B2, false);
        if (reward != null) {
            graphics.drawString(font, reward.title(), right + 12, panelTop + 137, 0xFFEAF3FC, false);
            graphics.drawString(font, "-" + reward.links() + " Links", right + 12,
                    panelTop + 151, 0xFFFFA47C, false);
        }

        long balance = ClientHudState.getLong("links");
        int after = (int) Math.max(Integer.MIN_VALUE,
                Math.min(Integer.MAX_VALUE, balance + (sacrifice == null ? 0 : sacrifice.links())
                        - (reward == null ? 0 : reward.links())));
        graphics.blit(new ResourceLocation("calamity", "textures/gui/status/vow_links.png"),
                right + 12, panelTop + 174, 0, 0, 16, 16, 32, 32);
        graphics.drawString(font, "SALDO ESTIMADO: " + after + " / 12", right + 34,
                panelTop + 178, after < 0 || after > 12 ? 0xFFFF6B72 : 0xFF70DAB5, false);
        graphics.drawString(font, "VOTOS SALVOS", right + 12, panelTop + 202, 0xFF8199B2, false);

        int lineY = panelTop + 220;
        var vows = ClientHudState.getCustomVows();
        if (vows.isEmpty()) {
            graphics.drawString(font, "Nenhum voto personalizado.", right + 12, lineY, 0xFFB7C7D8, false);
        } else {
            for (int i = 0; i < Math.min(4, vows.size()); i++) {
                String vowName = vows.get(i).getString("name");
                graphics.drawString(font, "• " + vowName, right + 12, lineY + i * 14,
                        0xFFEAF3FC, false);
            }
        }

        graphics.drawString(font, ClientHudState.getStatus(), panelLeft + 22,
                panelTop + 296, 0xFF8EA5BE, false);
        graphics.drawString(font, "O registro do voto é salvo no servidor; efeitos de combate serão conectados ao sistema de combate.",
                panelLeft + 22, panelTop + 334, 0xFF7890AA, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
