package com.nyctos.nyctcom;

import com.nyctos.nyctcom.entity.AndroidEntity;
import com.nyctos.nyctcom.registry.ModEntities;
import com.nyctos.nyctcom.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@Mod(NyctcomMod.MOD_ID)
public class NyctcomMod {

    public static final String MOD_ID = "nyctcom";

    public NyctcomMod(IEventBus modEventBus) {
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.ANDROID.get(), AndroidEntity.createAttributes().build());
    }
}
