package com.example.demontotem;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Скины брони по имени. Алмазную или незеритовую броню, названную «Демон» или «Палач» на наковальне,
 * показываем моделью из сета Демона или сета Палача (шлем, нагрудник, поножи, ботинки).
 */
public final class ArmorSkins {
    private ArmorSkins() {}

    private static final String MOD_ID = "demontotem";
    private static final String[] SETS = {"demon", "executioner"};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
    private static final Set<Identifier> SKIN_IDS = new HashSet<>();
    private static int counter = 0;

    public static void init() {
        for (String set : SETS) {
            for (String piece : PIECES) {
                SKIN_IDS.add(Identifier.of(MOD_ID, set + "_" + piece));
            }
        }

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++counter % 10 != 0) return; // проверяем 2 раза в секунду
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                PlayerInventory inventory = player.getInventory();
                for (int i = 0; i < inventory.size(); i++) {
                    update(inventory.getStack(i));
                }
            }
        });
    }

    private static String pieceOf(ItemStack stack) {
        if (stack.isOf(Items.DIAMOND_HELMET) || stack.isOf(Items.NETHERITE_HELMET)) return "helmet";
        if (stack.isOf(Items.DIAMOND_CHESTPLATE) || stack.isOf(Items.NETHERITE_CHESTPLATE)) return "chestplate";
        if (stack.isOf(Items.DIAMOND_LEGGINGS) || stack.isOf(Items.NETHERITE_LEGGINGS)) return "leggings";
        if (stack.isOf(Items.DIAMOND_BOOTS) || stack.isOf(Items.NETHERITE_BOOTS)) return "boots";
        return null;
    }

    private static String setOf(String name) {
        String n = name.trim().toLowerCase(Locale.ROOT);
        if (n.equals("демон") || n.equals("demon")) return "demon";
        if (n.equals("палач") || n.equals("executioner")) return "executioner";
        return null;
    }

    private static void update(ItemStack stack) {
        if (stack.isEmpty()) return;
        Identifier current = stack.get(DataComponentTypes.ITEM_MODEL);

        String wanted = null;
        String piece = pieceOf(stack);
        if (piece != null) {
            Text name = stack.get(DataComponentTypes.CUSTOM_NAME);
            if (name != null) {
                String set = setOf(name.getString());
                if (set != null) wanted = set + "_" + piece;
            }
        }

        if (wanted != null) {
            Identifier id = Identifier.of(MOD_ID, wanted);
            if (!id.equals(current)) {
                stack.set(DataComponentTypes.ITEM_MODEL, id);
            }
        } else if (current != null && SKIN_IDS.contains(current)) {
            // имя сменили обратно: возвращаем обычную модель предмета
            stack.set(DataComponentTypes.ITEM_MODEL, Registries.ITEM.getId(stack.getItem()));
        }
    }
}
