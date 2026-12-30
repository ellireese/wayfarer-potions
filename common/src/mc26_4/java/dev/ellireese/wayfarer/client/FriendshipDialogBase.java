package dev.ellireese.wayfarer.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.server.dialog.MultiActionDialog;

abstract class FriendshipDialogBase extends DialogScreen<MultiActionDialog> {
    FriendshipDialogBase(Screen previous, MultiActionDialog request, DialogConnectionAccess connection) {
        super(previous, request, connection);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractFriendship(graphics, graphics.mouseX(), graphics.mouseY());
    }

    protected abstract void extractFriendship(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
}
