package dev.zenvy;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class Menu extends Screen {
    public Menu() { super(Text.literal("Zenvy Client")); }

    @Override
    protected void init() {
        int y = height / 2 - 60;
        for (String name : Zenvy.MODULES.keySet()) {
            addDrawableChild(ButtonWidget.builder(label(name), b -> {
                Zenvy.MODULES.put(name, !Zenvy.on(name));
                b.setMessage(label(name));
            }).dimensions(width / 2 - 75, y, 150, 20).build());
            y += 24;
        }
    }

    private Text label(String n) { return Text.literal(n + (Zenvy.on(n) ? ": вкл" : ": выкл")); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 80, Hud.ACCENT);
    }

    @Override
    public boolean shouldPause() { return false; }
}
