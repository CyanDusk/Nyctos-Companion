package com.nyctos.nyctcom.registry;

import com.nyctos.nyctcom.NyctcomMod;
import com.nyctos.nyctcom.item.AndroidCapsuleItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
        DeferredRegister.createItems(NyctcomMod.MOD_ID);

    public static final DeferredItem<Item> ANDROID_CAPSULE =
        ITEMS.register("android_capsule", () -> new AndroidCapsuleItem(
            new Item.Properties().stacksTo(1)
        ));
}
