package net.mcreator.permafrostparanoia.registry;

import net.mcreator.permafrostparanoia.PermafrostParanoia;
import net.mcreator.permafrostparanoia.item.CryoBladesItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(PermafrostParanoia.MODID);

    public static final DeferredItem<CryoBladesItem> CRYO_BLADES =
            ITEMS.register("cryo_blades", () -> new CryoBladesItem(
                    ArmorMaterials.LEATHER,
                    new Item.Properties()
                            .stacksTo(1)
                            .durability(0)
                            .rarity(Rarity.RARE)));

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}