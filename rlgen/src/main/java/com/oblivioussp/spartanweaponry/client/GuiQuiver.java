package com.oblivioussp.spartanweaponry.client;

import com.oblivioussp.spartanweaponry.inventory.ContainerQuiver;
import com.oblivioussp.spartanweaponry.item.ItemQuiverBase;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** 1.12 GuiQuiverArrow / GuiQuiverBolt: quiver_light / medium / heavy background, the off hand slot drawn left of the hotbar. */
public class GuiQuiver extends AbstractContainerScreen<ContainerQuiver> {
   protected final ResourceLocation texture;

   public GuiQuiver(ContainerQuiver container, Inventory invPlayer, Component title) {
      super(container, invPlayer, title);
      int arrowSlots = container.getQuiver().getItem() instanceof ItemQuiverBase q ? q.getInventorySlots() : 4;
      this.texture = ResourceLocation.fromNamespaceAndPath("spartanweaponry",
         arrowSlots == 4 ? "textures/gui/quiver_light.png" : arrowSlots == 6 ? "textures/gui/quiver_medium.png" : "textures/gui/quiver_heavy.png");
      this.imageWidth = 176;
      this.imageHeight = 166;
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
      super.render(g, mouseX, mouseY, partialTicks);
      this.renderTooltip(g, mouseX, mouseY);
   }

   @Override
   protected void renderBg(GuiGraphics g, float partialTicks, int mouseX, int mouseY) {
      g.blit(this.texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      int offhandY = 104;
      g.blit(this.texture, this.leftPos - 27, this.topPos + offhandY, 178, offhandY, 27, 29);
   }

   @Override
   protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
      String name = this.menu.getQuiver().getHoverName().getString();
      g.drawString(this.font, name, this.imageWidth / 2 - this.font.width(name) / 2, 5, 4210752, false);
      g.drawString(this.font, this.playerInventoryTitle, 8, 42, 4210752, false);
   }
}
