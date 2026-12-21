package com.aethericfrontiers.client;

import com.aethericfrontiers.container.ContainerGenerator;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GuiGenerator extends GuiContainer {
    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("textures/gui/container/furnace.png");
    private static final String[] NAME_KEYS = {
            "tile.aethericfrontiers.generator.wind_turbine.name",
            "tile.aethericfrontiers.generator.solar_panel.name",
            "tile.aethericfrontiers.generator.coal_generator.name",
            "tile.aethericfrontiers.generator.combustion_generator.name",
            "tile.aethericfrontiers.generator.hydro_generator.name",
            "tile.aethericfrontiers.generator.nuclear_reactor.name"
    };
    private final TileEntityGenerator generator;
    private final ContainerGenerator container;

    public GuiGenerator(InventoryPlayer playerInventory, TileEntityGenerator generator) {
        super(new ContainerGenerator(playerInventory, generator));
        this.generator = generator;
        this.container = (ContainerGenerator) inventorySlots;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        int type = Math.max(0, Math.min(NAME_KEYS.length - 1, generator.getGeneratorType()));
        String title = I18n.format(NAME_KEYS[type]);
        fontRenderer.drawString(title, xSize / 2 - fontRenderer.getStringWidth(title) / 2, 6, 0x404040);
        fontRenderer.drawString("Joules", 104, 18, 0x404040);
        fontRenderer.drawString(container.getDisplayedEnergyPercent() + "%", 105, 65, 0x404040);
        if (generator.isNuclearReactor() && !container.isDisplayedNuclearStructureFormed()) {
            fontRenderer.drawString("Estrutura 3x5x3 incompleta", 8, 94, 0xAA2020);
        }
        if (generator.isFuelGenerator()) {
            fontRenderer.drawString("Combustivel", 8, 40, 0x404040);
            if (generator.isNuclearReactor()) {
                fontRenderer.drawString("Calor: " + container.getDisplayedNuclearHeatPercent() + "%", 8, 72, 0xA04020);
                if (container.isDisplayedNuclearTripped()) fontRenderer.drawString("Protecao termica ativa", 8, 82, 0xAA2020);
            }
        } else {
            fontRenderer.drawString("Geracao", 8, 42, 0x404040);
            fontRenderer.drawString("Max. " + generator.getProductionRate() + " J/t", 8, 53, 0x404040);
        }
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        mc.getTextureManager().bindTexture(FURNACE_TEXTURE);
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, xSize, ySize);

        int barX = left + 106;
        int barY = top + 31;
        drawRect(barX - 1, barY - 1, barX + 13, barY + 31, 0xFF373737);
        drawRect(barX, barY, barX + 12, barY + 30, 0xFF171717);
        int fill = container.getDisplayedEnergyPercent() * 28 / 100;
        if (fill > 0) drawRect(barX + 2, barY + 28 - fill, barX + 10, barY + 28, 0xFF55AA33);

        if (generator.isFuelGenerator()) {
            int burn = container.getDisplayedBurnPercent() * 13 / 100;
            if (burn > 0) drawRect(left + 57, top + 37 + (13 - burn), left + 71, top + 50, 0xFFFFA033);
        }
    }
}
