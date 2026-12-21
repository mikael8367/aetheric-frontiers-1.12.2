package com.aethericfrontiers.client;

import com.aethericfrontiers.AethericFrontiers;
import com.aethericfrontiers.common.magic.IManaData;
import com.aethericfrontiers.common.magic.MagicProgression;
import com.aethericfrontiers.common.magic.ManaDataProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = AethericFrontiers.MODID, value = Side.CLIENT)
public final class MagicManaOverlay {
    private MagicManaOverlay() {}

    @SubscribeEvent
    public static void render(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.capabilities.isCreativeMode || mc.gameSettings.hideGUI) return;
        IManaData data = ManaDataProvider.get(mc.player);
        if (data == null) return;
        ScaledResolution resolution = event.getResolution();
        int left = 10, top = resolution.getScaledHeight() - 40, width = 92;
        int capacity = ManaDataProvider.capacity(mc.player);
        int fill = capacity <= 0 ? 0 : Math.max(0, Math.min(width, (int) (width * (data.getMana() / (float) capacity))));
        Gui.drawRect(left, top, left + width, top + 7, 0xCC12121B);
        if (fill > 0) Gui.drawRect(left + 1, top + 1, left + fill - 1, top + 6, 0xFF55D8D2);
        Gui.drawRect(left, top, left + width, top + 1, 0xFFBCEEFF);
        mc.fontRenderer.drawStringWithShadow(I18n.format("hud.aethericfrontiers.mana", data.getMana(), capacity), left, top - 10, 0xBCEEFF);
        mc.fontRenderer.drawStringWithShadow(I18n.format("hud.aethericfrontiers.progression",
                MagicProgression.getTier(data.getMagicExperience()), Long.bitCount(data.getUnlockedMask())), left, top + 8, 0xD1C4FF);
    }
}
