package com.nyctos.nyctcom.client;

import com.nyctos.nyctcom.NyctcomMod;
import com.nyctos.nyctcom.client.renderer.AndroidRenderer;
import com.nyctos.nyctcom.registry.ModEntities;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = NyctcomMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class NyctcomClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ANDROID.get(), AndroidRenderer::new);
        event.registerEntityRenderer(ModEntities.PLASMA_BOLT.get(), NoopRenderer::new);
    }
}
