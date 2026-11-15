package net.whipplash.teleportfix.client;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.whipplash.teleportfix.*;
public class ColorSelectionScreen extends Screen {
 public ColorSelectionScreen() { super(Component.translatable("screen.teleportfx.color_select")); }
 protected void init() {
  int buttonWidth = Math.min(100, (width - 20) / 3 - 5);
  int startX = (width - (buttonWidth * 3 + 10)) / 2;
  int startY = height / 2 - 50;
  for (int i = 0; i < ParticleThemes.THEMES.length; i++) {
   final int index = i;
   addRenderableWidget(Button.builder(Component.literal(ParticleThemes.THEMES[i].name()), button -> {
    if (ClientPlayNetworking.canSend(SelectedThemePayload.ID)) ClientPlayNetworking.send(new SelectedThemePayload(index));
    onClose();
   }).bounds(startX + (i % 3) * (buttonWidth + 5), startY + (i / 3) * 25, buttonWidth, 20).build());
  }
 }
 public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
  super.extractRenderState(context, mouseX, mouseY, delta);
  context.centeredText(font, title, width / 2, 30, 0xFFFFFFFF);
 }
}
