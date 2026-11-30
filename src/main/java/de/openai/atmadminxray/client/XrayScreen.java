package de.openai.atmadminxray.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class XrayScreen extends Screen {
    private Button toggleButton;
    private Button radiusDownButton;
    private Button radiusUpButton;

    public XrayScreen() {
        super(Component.literal("ATM11 Admin X-ray"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int baseY = this.height / 2 - 18;

        toggleButton = addRenderableWidget(Button.builder(Component.empty(), button ->
                XrayClient.setSettings(!XrayClient.enabled(), XrayClient.radius())
        ).bounds(centerX - 100, baseY, 200, 20).build());

        radiusDownButton = addRenderableWidget(Button.builder(Component.literal("Radius -"), button ->
                XrayClient.setSettings(XrayClient.enabled(), XrayClient.radius() - 4)
        ).bounds(centerX - 100, baseY + 28, 96, 20).build());

        radiusUpButton = addRenderableWidget(Button.builder(Component.literal("Radius +"), button ->
                XrayClient.setSettings(XrayClient.enabled(), XrayClient.radius() + 4)
        ).bounds(centerX + 4, baseY + 28, 96, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Schließen"), button ->
                Minecraft.getInstance().setScreen(null)
        ).bounds(centerX - 50, baseY + 60, 100, 20).build());

        refreshLabels();
        XrayClient.requestSync();
    }

    public void refreshLabels() {
        if (toggleButton != null) {
            String state = XrayClient.allowed()
                    ? (XrayClient.enabled() ? "X-ray: AN" : "X-ray: AUS")
                    : "Keine OP-Berechtigung";
            toggleButton.setMessage(Component.literal(state));
            toggleButton.active = XrayClient.allowed();
        }
        if (radiusDownButton != null) {
            radiusDownButton.active = XrayClient.allowed() && XrayClient.radius() > 8;
        }
        if (radiusUpButton != null) {
            radiusUpButton.active = XrayClient.allowed() && XrayClient.radius() < 24;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int left = this.width / 2 - 125;
        int top = this.height / 2 - 82;
        graphics.fill(left, top, left + 250, top + 164, 0xD9141B24);
        graphics.outline(left, top, 250, 164, 0xFF66D9FF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int top = this.height / 2 - 82;
        graphics.centeredText(Minecraft.getInstance().font, "ATM11 ADMIN X-RAY", this.width / 2, top + 12, 0xFFFFFFFF);
        graphics.centeredText(Minecraft.getInstance().font,
                "Server scannt geladene Chunks und sendet Erz-Koordinaten.",
                this.width / 2, top + 29, 0xFFB8C6D9);
        graphics.centeredText(Minecraft.getInstance().font,
                "Radius: " + XrayClient.radius() + " Blöcke  |  Treffer: " + XrayClient.sortedEntries().size(),
                this.width / 2, top + 105, 0xFFFFFFFF);
        graphics.centeredText(Minecraft.getInstance().font,
                "X = X-ray umschalten   |   O = Menü öffnen",
                this.width / 2, top + 124, 0xFFB8C6D9);
        if (!XrayClient.allowed()) {
            graphics.centeredText(Minecraft.getInstance().font,
                    "Du benötigst OP-Level 2 oder höher.",
                    this.width / 2, top + 145, 0xFFFF7777);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
