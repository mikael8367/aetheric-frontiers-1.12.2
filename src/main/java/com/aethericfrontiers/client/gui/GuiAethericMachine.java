package com.aethericfrontiers.client.gui;

import com.aethericfrontiers.common.block.IndustrialMachineType;
import com.aethericfrontiers.common.gui.ModGuiHandler;
import com.aethericfrontiers.common.inventory.ContainerAethericMachine;
import com.aethericfrontiers.common.magic.block.MagicBlocks;
import com.aethericfrontiers.common.magic.tile.TileEntityInfusionPedestal;
import com.aethericfrontiers.common.magic.tile.TileEntityMagicMachine;
import com.aethericfrontiers.common.tile.TileEntityArcaneAltar;
import com.aethericfrontiers.common.tile.TileEntityConfluxCore;
import com.aethericfrontiers.common.tile.TileEntityIndustrialCrusher;
import com.aethericfrontiers.common.tile.TileEntityIndustrialMachine;
import com.aethericfrontiers.common.tile.TileEntityInventoryBase;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;

public final class GuiAethericMachine extends GuiContainer {
    private final TileEntityInventoryBase machine;
    private final int guiId;

    public GuiAethericMachine(ContainerAethericMachine container, TileEntityInventoryBase machine, int guiId) {
        super(container);
        this.machine = machine;
        this.guiId = guiId;
        xSize = 176;
        ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(getTitle(), 8, 6, 0xE7E7E7);
        fontRenderer.drawString(I18n.format("container.inventory"), 8, ySize - 94, 0xC8C8C8);
        if (machine instanceof TileEntityConfluxCore) {
            TileEntityConfluxCore core = (TileEntityConfluxCore) machine;
            fontRenderer.drawString("J " + core.getField(0) + " / " + core.getFieldMaxEnergy(), 8, 62, 0x73DDE5);
            fontRenderer.drawString("Aether " + core.getField(1) + " / " + core.getFieldMaxArcane(), 8, 72, 0xB899FF);
        } else if (machine instanceof TileEntityIndustrialCrusher) {
            TileEntityIndustrialCrusher crusher = (TileEntityIndustrialCrusher) machine;
            fontRenderer.drawString("J " + crusher.getField(0) + " / " + crusher.getEnergyCapacity(),
                    8, 62, 0x73DDE5);
        } else if (machine instanceof TileEntityArcaneAltar) {
            TileEntityArcaneAltar altar = (TileEntityArcaneAltar) machine;
            fontRenderer.drawString("Arcane " + altar.getField(0) + " / " + altar.getArcaneCapacity(),
                    8, 62, 0xB899FF);
            fontRenderer.drawString(I18n.format("gui.aethericfrontiers.pedestal_ritual"), 8, 72, 0xC5A7FF);
        } else if (machine instanceof TileEntityMagicMachine) {
            TileEntityMagicMachine magic = (TileEntityMagicMachine) machine;
            fontRenderer.drawString("Arcane " + magic.getArcaneStored() + " / " + magic.getArcaneCapacity(),
                    8, 62, 0xB899FF);
            if (magic.getMachineKind() == MagicBlocks.MachineKind.MANA_CONDENSER) {
                fontRenderer.drawString("Mana " + magic.getManaBuffer() + " / 500  (Shift: take)",
                        8, 72, 0x55D8D2);
            }
        } else if (machine instanceof TileEntityInfusionPedestal) {
            fontRenderer.drawString(I18n.format("gui.aethericfrontiers.pedestal_essence"), 8, 62, 0xC5A7FF);
        } else if (machine instanceof TileEntityIndustrialMachine) {
            TileEntityIndustrialMachine industrial = (TileEntityIndustrialMachine) machine;
            fontRenderer.drawString("J " + industrial.getEnergyStored() + " / "
                    + industrial.getEnergyCapacity(), 8, 62, 0x73DDE5);
            if (industrial.getMachineType() == IndustrialMachineType.FLUID_EXTRACTOR
                    || industrial.getMachineType() == IndustrialMachineType.ELECTRIC_PUMP
                    || industrial.getMachineType() == IndustrialMachineType.ORE_WASHER) {
                fontRenderer.drawString("Fluido " + industrial.getFluidAmount() + " / "
                        + industrial.getFluidCapacity() + " mB", 8, 72, 0x63BFEA);
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + ySize, 0xEE171B24);
        drawRect(guiLeft, guiTop, guiLeft + xSize, guiTop + 22, 0xFF252D3A);
        drawRect(guiLeft + 7, guiTop + 27, guiLeft + xSize - 7, guiTop + 63, 0xFF202733);
        drawRect(guiLeft + 7, guiTop + 82, guiLeft + xSize - 7, guiTop + 163, 0xFF202733);
        drawRect(guiLeft + 7, guiTop + 80, guiLeft + xSize - 7, guiTop + 81, 0xFF59616D);

        int progress = 0;
        int maximum = 1;
        int fillColor = 0xFFFFA64D;
        if (machine instanceof TileEntityIndustrialCrusher) {
            TileEntityIndustrialCrusher crusher = (TileEntityIndustrialCrusher) machine;
            progress = crusher.getProgress();
            maximum = crusher.getMaxProgress();
        } else if (machine instanceof TileEntityArcaneAltar) {
            TileEntityArcaneAltar altar = (TileEntityArcaneAltar) machine;
            progress = altar.getProgress();
            maximum = altar.getMaxProgress();
            fillColor = 0xFF9D6BFF;
        } else if (machine instanceof TileEntityMagicMachine) {
            TileEntityMagicMachine magic = (TileEntityMagicMachine) machine;
            progress = magic.getProgress();
            maximum = magic.getMaxProgress();
            fillColor = 0xFF9D6BFF;
        } else if (machine instanceof TileEntityIndustrialMachine) {
            TileEntityIndustrialMachine industrial = (TileEntityIndustrialMachine) machine;
            if (industrial.getMachineType() == IndustrialMachineType.FLUID_EXTRACTOR
                    || industrial.getMachineType() == IndustrialMachineType.ELECTRIC_PUMP) {
                progress = industrial.getFluidAmount();
                maximum = industrial.getFluidCapacity();
                fillColor = 0xFF4BAFE5;
            } else if (industrial.getMachineType() == IndustrialMachineType.ENERGY_BANK) {
                progress = industrial.getEnergyStored();
                maximum = industrial.getEnergyCapacity();
                fillColor = 0xFF5CCB89;
            } else {
                progress = industrial.getProgress();
                maximum = industrial.getMaxProgress();
            }
        }

        int width = maximum <= 0 ? 0 : MathHelper.clamp((int) (progress * 44.0F / maximum), 0, 44);
        drawRect(guiLeft + 66, guiTop + 42, guiLeft + 110, guiTop + 48, 0xFF10141B);
        if (width > 0) {
            drawRect(guiLeft + 66, guiTop + 42, guiLeft + 66 + width, guiTop + 48, fillColor);
        }
        drawRect(guiLeft + 7, guiTop + 27, guiLeft + xSize - 7, guiTop + 28, 0xFF59616D);
    }

    private String getTitle() {
        if (guiId == ModGuiHandler.GUI_CONFLUX_CORE) {
            return I18n.format("container.aethericfrontiers.conflux_core");
        }
        if (guiId == ModGuiHandler.GUI_INDUSTRIAL_CRUSHER) {
            return I18n.format("container.aethericfrontiers.industrial_crusher");
        }
        if (guiId == ModGuiHandler.GUI_ARCANE_ALTAR) {
            return I18n.format("container.aethericfrontiers.arcane_altar");
        }
        if (machine instanceof TileEntityIndustrialMachine) {
            return I18n.format("container.aethericfrontiers."
                    + ((TileEntityIndustrialMachine) machine).getMachineType().getName());
        }
        if (machine instanceof TileEntityMagicMachine) {
            return I18n.format("container.aethericfrontiers."
                    + ((TileEntityMagicMachine) machine).getMachineKind().getName());
        }
        if (machine instanceof TileEntityInfusionPedestal) {
            return I18n.format("container.aethericfrontiers.infusion_pedestal");
        }
        return I18n.format("container.aethericfrontiers.machine");
    }
}
