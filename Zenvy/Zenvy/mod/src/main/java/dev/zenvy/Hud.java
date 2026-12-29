package dev.zenvy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class Hud {
    static final int BG = 0x90101018, ACCENT = 0xFF8B5CF6, WHITE = 0xFFFFFFFF;

    static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();

        if (Zenvy.on("Логотип")) {
            c.fill(4, 4, 20, 20, ACCENT);
            c.drawTextWithShadow(mc.textRenderer, "Z", 9, 8, WHITE);
            box(c, mc, "Zenvy Client", 22, 6);
        }
        if (Zenvy.on("Инфо")) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            box(c, mc, "FPS " + mc.getCurrentFps() + " | Пинг " + (e == null ? 0 : e.getLatency()), 4, 24);
            box(c, mc, "XYZ " + mc.player.getBlockPos().toShortString() + " " + mc.player.getHorizontalFacing().asString(), 4, 38);
        }
        if (Zenvy.on("Клавиши")) {
            key(c, mc, "W", mc.options.forwardKey, 26, h - 70, 20);
            key(c, mc, "A", mc.options.leftKey, 4, h - 48, 20);
            key(c, mc, "S", mc.options.backKey, 26, h - 48, 20);
            key(c, mc, "D", mc.options.rightKey, 48, h - 48, 20);
            key(c, mc, "ЛКМ", mc.options.attackKey, 4, h - 26, 31);
            key(c, mc, "ПКМ", mc.options.useKey, 37, h - 26, 31);
        }
        if (Zenvy.on("Броня")) {
            int y = h / 2 + 20;
            for (ItemStack s : mc.player.getInventory().armor) {
                if (!s.isEmpty()) {
                    c.drawItem(s, w - 24, y);
                    if (s.isDamageable())
                        c.drawTextWithShadow(mc.textRenderer, "" + (s.getMaxDamage() - s.getDamage()), w - 48, y + 4, WHITE);
                }
                y -= 18;
            }
        }
        if (Zenvy.on("Цель") && mc.targetedEntity instanceof LivingEntity t) {
            int x = w / 2 + 14, y = h / 2 + 14;
            c.fill(x, y, x + 110, y + 28, BG);
            c.drawTextWithShadow(mc.textRenderer, t.getName(), x + 5, y + 5, WHITE);
            c.fill(x + 5, y + 19, x + 105, y + 23, 0xFF333344);
            int hp = (int) (100 * Math.min(1f, t.getHealth() / t.getMaxHealth()));
            c.fill(x + 5, y + 19, x + 5 + hp, y + 23, ACCENT);
        }
    }

    private static void box(DrawContext c, MinecraftClient mc, String s, int x, int y) {
        c.fill(x, y, x + mc.textRenderer.getWidth(s) + 8, y + 12, BG);
        c.drawTextWithShadow(mc.textRenderer, s, x + 4, y + 2, WHITE);
    }

    private static void key(DrawContext c, MinecraftClient mc, String s, KeyBinding k, int x, int y, int width) {
        c.fill(x, y, x + width, y + 20, k.isPressed() ? ACCENT : BG);
        c.drawCenteredTextWithShadow(mc.textRenderer, s, x + width / 2, y + 6, WHITE);
    }
}
