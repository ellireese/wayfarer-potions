package dev.ellireese.wayfarer.client;

import dev.ellireese.wayfarer.FriendshipPrompt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.joml.Vector2i;

public final class FriendshipDialogScreen extends Screen {
    private final FriendshipPrompt prompt;
    private final Screen previous;
    private Button blockButton;
    private Component blockTooltip;

    private FriendshipDialogScreen(FriendshipPrompt prompt, Screen previous) {
        super(Component.translatable("wayfarer.friendship.title"));
        this.prompt = prompt;
        this.previous = previous;
    }

    public static void receive(FriendshipPrompt prompt) {
        var client = Minecraft.getInstance();
        if (prompt.count() > 0) {
            client.setScreen(new FriendshipDialogScreen(prompt, client.screen));
        } else if (client.screen instanceof FriendshipDialogScreen screen && screen.prompt.token().equals(prompt.token())) {
            client.setScreen(screen.previous);
        }
    }

    @Override
    protected void init() {
        int buttonWidth = Math.max(1, Math.min(115, (width - 34) / 3));
        int start = (width - buttonWidth * 3 - 10) / 2;
        int y = Math.min(height - 25, height / 2 + 37);
        for (String action : new String[]{"accept", "decline", "block"}) {
            var button = addRenderableWidget(Button.builder(Component.translatable("wayfarer.friendship." + action),
                    ignored -> respond(action)).bounds(start, y, buttonWidth, 20).build());
            if (action.equals("block")) {
                blockButton = button;
                blockTooltip = prompt.caster().isEmpty() ? Component.translatable("wayfarer.friendship.block_tooltip")
                        : Component.translatable("wayfarer.friendship.splash_block_tooltip", prompt.caster());
            }
            start += buttonWidth + 5;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        float titleScale = Math.min(2.4f, Math.max(1, width - 24) / (float) Math.max(1, font.width(title)));
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(width / 2f, height / 3f - font.lineHeight * titleScale / 2, 0);
        pose.scale(titleScale, titleScale, 1);
        graphics.drawCenteredString(font, title, 0, 0, 0xffffffff);
        pose.popPose();
        String key = prompt.count() == 1 ? "wayfarer.friendship.prompt" : "wayfarer.friendship.group_prompt";
        int y = height / 3 + 18;
        for (var line : font.split(Component.translatable(key, prompt.names(), 30), Math.max(1, Math.min(width - 20, 300)))) {
            graphics.drawCenteredString(font, line, width / 2, y, 0xffffffff);
            y += 9;
        }
        if (blockButton.isHovered() || blockButton.isFocused()) {
            graphics.renderTooltip(font, font.split(blockTooltip, Math.max(1, width - 24)),
                    (screenWidth, screenHeight, x, anchorY, tooltipWidth, tooltipHeight) ->
                            new Vector2i(Math.max(5, Math.min(blockButton.getX(), screenWidth - tooltipWidth - 6)),
                                    Math.max(5, blockButton.getY() - tooltipHeight - 6)), mouseX, mouseY);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { respond("decline"); }

    private void respond(String action) {
        var connection = minecraft.getConnection();
        if (connection != null) connection.sendCommand("wayfarerfriend " + action + " " + prompt.token());
        minecraft.setScreen(previous);
    }
}
