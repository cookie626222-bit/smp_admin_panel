package com.example.smpadmin;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AdminScreen extends Screen {
    private EditBox target;
    private String status = "Type a player name or press Next";
    private int next = 0;
    private boolean confirmBan = false;
    private int left, top;

    public AdminScreen() {
        super(Component.literal("SMP Admin Panel"));
    }

    @Override
    protected void init() {
        left = width / 2 - 130;
        top = height / 2 - 105;
        String old = target == null ? "" : target.getValue();
        target = new EditBox(font, left + 10, top + 24, 180, 20, Component.literal("Player"));
        target.setMaxLength(17);
        target.setValue(old);
        target.setResponder(s -> confirmBan = false);
        addRenderableWidget(target);
        button("Next", 196, 24, 54, this::nextPlayer);

        row(52, "Survival", "gamemode survival %s", "Creative", "gamemode creative %s", "Spectator", "gamemode spectator %s");
        row(76, "TP to", "tp @s %s", "Bring", "tp %s @s", "Heal", "effect give %s minecraft:instant_health 1 10");
        row(100, "Feed", "effect give %s minecraft:saturation 1 10", "Kick", "kick %s", "Unban", "pardon %s");
        button("Whitelist", 10, 124, 76, () -> onPlayer("whitelist add %s"));
        button("Clear FX", 92, 124, 76, () -> onPlayer("effect clear %s"));
        button("Ban", 174, 124, 76, this::ban);

        button("Day", 10, 152, 57, () -> run("time set day"));
        button("Night", 71, 152, 57, () -> run("time set night"));
        button("Sun", 132, 152, 57, () -> run("weather clear"));
        button("Rain", 193, 152, 57, () -> run("weather rain"));
        button("Close", 92, 178, 76, this::onClose);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(left + x, top + y, w, 20).build());
    }

    private void row(int y, String a, String ca, String b, String cb, String c, String cc) {
        button(a, 10, y, 76, () -> onPlayer(ca));
        button(b, 92, y, 76, () -> onPlayer(cb));
        button(c, 174, y, 76, () -> onPlayer(cc));
    }

    private void nextPlayer() {
        List<String> names = minecraft.player.connection.getOnlinePlayers().stream()
                .map(p -> p.getProfile().name()).sorted().toList();
        if (!names.isEmpty()) target.setValue(names.get(next++ % names.size()));
    }

    private boolean validName() {
        boolean ok = target.getValue().matches("[.]?[A-Za-z0-9_]{1,16}");
        if (!ok) status = "Enter a valid player name";
        return ok;
    }

    private void onPlayer(String command) {
        confirmBan = false;
        if (validName()) run(command.formatted(target.getValue()));
    }

    private void ban() {
        if (!validName()) return;
        if (!confirmBan) {
            confirmBan = true;
            status = "Press Ban again to confirm";
            return;
        }
        onPlayer("ban %s");
    }

    private void run(String command) {
        minecraft.player.connection.sendCommand(command);
        status = "Sent /" + command;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(left, top, left + 260, top + 218, 0xE0101018);
        g.fill(left, top, left + 260, top + 18, 0xFF1F6FEB);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, top + 5, 0xFFFFFFFF);
        g.drawCenteredString(font, status, width / 2, top + 204, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
