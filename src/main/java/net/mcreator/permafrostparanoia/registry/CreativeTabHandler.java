package net.mcreator.permafrostparanoia.registry;

import net.mcreator.permafrostparanoia.PermafrostParanoia;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@EventBusSubscriber(modid = PermafrostParanoia.MODID)
public final class CreativeTabHandler {

    @SubscribeEvent
    public static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.CRYO_BLADES);
        }
    }
}