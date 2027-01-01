package dev.ellireese.wayfarer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

public final class LegacyBrewing {
    private LegacyBrewing() {}

    public static boolean isReagent(ItemStack stack) {
        for (var potion : WayfarerConfig.Potion.values()) {
            if (WayfarerConfig.enabled(potion) && stack.is(reagent(potion))) return true;
        }
        return false;
    }

    public static ItemStack brew(ItemStack input, ItemStack reagent) {
        if (input.isEmpty() || reagent.isEmpty()) return ItemStack.EMPTY;
        var known = WayfarerConfig.identify(input);
        if (known != null) {
            if (!WayfarerConfig.enabled(known) || !reagent.is(Items.GUNPOWDER)) return ItemStack.EMPTY;
            if (known == WayfarerConfig.Potion.FRIENDSHIP) {
                if (!(input.getItem() instanceof FriendshipPotion) || !WayfarerConfig.get(known).specialSplash()) return ItemStack.EMPTY;
                var output = bottle("splash_friendship");
                output.set(DataComponents.CUSTOM_DATA, input.get(DataComponents.CUSTOM_DATA));
                if (dev.ellireese.wayfarer.FriendshipPotion.isLinked(input)) {
                    output.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                }
                return output;
            }
            if (input.getItem() instanceof WayfarerPotionItem || input.is(Items.POTION)) {
                return splash(known);
            }
            return ItemStack.EMPTY;
        }
        if (!input.is(Items.POTION) && !input.is(Items.SPLASH_POTION)) return ItemStack.EMPTY;
        var base = input.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (var potion : WayfarerConfig.Potion.values()) {
            if (!WayfarerConfig.enabled(potion) || !reagent.is(reagent(potion))) continue;
            var configured = BuiltInRegistries.POTION.getHolder(WayfarerConfig.get(potion).basePotion());
            if (!base.is(configured.isPresent() ? configured.get() : Potions.AWKWARD)) continue;
            if (input.is(Items.POTION)) return bottle(potion.id);
            if (potion != WayfarerConfig.Potion.FRIENDSHIP) return splash(potion);
        }
        return ItemStack.EMPTY;
    }

    private static net.minecraft.world.item.Item reagent(WayfarerConfig.Potion potion) {
        var item = BuiltInRegistries.ITEM.get(WayfarerConfig.get(potion).reagent());
        return item == Items.AIR ? BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(potion.defaultReagent)) : item;
    }

    static ItemStack bottle(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(Wayfarer.id(name)));
    }

    private static ItemStack splash(WayfarerConfig.Potion potion) {
        var holder = BuiltInRegistries.POTION.getHolder(Wayfarer.id(potion.id)).orElseThrow();
        var stack = PotionContents.createItemStack(Items.SPLASH_POTION, holder);
        stack.set(DataComponents.MAX_STACK_SIZE, 16);
        return stack;
    }
}
