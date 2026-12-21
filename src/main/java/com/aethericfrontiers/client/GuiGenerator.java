package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.container.ContainerGenerator;
import com.aethericfrontiers.tile.TileEntityGenerator;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GuiGenerator extends GuiContainer {
    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("textures/gui/container/furnace.png");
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
        String title = generator.getDisplayName();
        fontRenderer.drawString(title, xSize / 2 - fontRenderer.getStringWidth(title) / 2, 6, 0x404040);
        fontRenderer.drawString("Joules", 104, 18, 0x404040);
        fontRenderer.drawString(container.getDisplayedEnergyPercent() + "%", 105, 65, 0x404040);
        if (generator.isFuelGenerator()) {
            fontRenderer.drawString("Combustivel", 8, 40, 0x404040);
        } else {
            fontRenderer.drawString("Geracao", 8, 42, 0x404040);
            fontRenderer.drawString(generator.getProductionRate() + " J/t", 8, 53, 0x404040);
        }
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        mc.getTextureManager().bindTexture(FURNACE_TEXTURE);
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, xSize, ySize);

        // Vanilla-like energy meter: restrained frame, dark trough and green Joule fill.
        int barX = left + 106;
        int barY = top + 31;
        drawRect(barX - 1, barY - 1, barX + 13, barY + 31, 0xFF373737);
        drawRect(barX, barY, barX + 12, barY + 30, 0xFF171717);
        int fill = container.getDisplayedEnergyPercent() * 28 / 100;
        if (fill > 0) drawRect(barX + 2, barY + 28 - fill, barX + 10, barY + 28, 0xFF55AA33);

        if (generator.isFuelGenerator()) {
            int burn = container.getDisplayedBurnPercent() * 13 / 100;
            if (burn > 0) drawRect(left + 57, top + 54 + (13 - burn), left + 71, top + 67, 0xFFFFA033);
        }
    }
}
