package dev.xhyrom.timecontrol.items;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ModItems {
    private static final ResourceKey<Item> ACCELERATOR_KEY = key("accelerator");
    private static final ResourceKey<Item> DECELERATOR_KEY = key("decelerator");
    private static final ResourceKey<Item> STOPPER_KEY = key("stopper");

    private static final TimeManipulationItem ACCELERATOR = new TimeManipulationItem(new Item.Properties().setId(ACCELERATOR_KEY).stacksTo(1), TimeManipulationItem.Type.ACCELERATOR);
    private static final TimeManipulationItem DECELERATOR = new TimeManipulationItem(new Item.Properties().setId(DECELERATOR_KEY).stacksTo(1), TimeManipulationItem.Type.DECELERATOR);
    private static final TimeManipulationItem STOPPER = new TimeManipulationItem(new Item.Properties().setId(STOPPER_KEY).stacksTo(1), TimeManipulationItem.Type.STOPPER);
    private static final ResourceKey<CreativeModeTab> ITEM_GROUP_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("timecontrol", "item_group"));
    private static final CreativeModeTab ITEM_GROUP = FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup.timecontrol.item_group"))
            .icon(() -> new ItemStack(ACCELERATOR))
            .displayItems((parameters, output) -> {
                output.accept(ACCELERATOR);
                output.accept(DECELERATOR);
                output.accept(STOPPER);
            })
            .build();

    public static void init() {
        Registry.register(BuiltInRegistries.ITEM, ACCELERATOR_KEY, ACCELERATOR);
        Registry.register(BuiltInRegistries.ITEM, DECELERATOR_KEY, DECELERATOR);
        Registry.register(BuiltInRegistries.ITEM, STOPPER_KEY, STOPPER);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ITEM_GROUP_KEY, ITEM_GROUP);
    }

    private static ResourceKey<Item> key(final String path) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("timecontrol", path));
    }
}
