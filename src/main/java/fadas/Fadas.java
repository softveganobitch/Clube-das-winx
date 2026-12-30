package fadas;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Fadas.ID)
public class Fadas {
    public static final String ID = "escola_das_fadas";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredItem<CetroItem> CETRO =
            ITEMS.registerItem("cetro_eclipse", CetroItem::new, new Item.Properties().stacksTo(1));

    public static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTIDADES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, ID);
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<Ilusao>> ILUSAO =
            ENTIDADES.register("ilusao", () -> net.minecraft.world.entity.EntityType.Builder
                    .of(Ilusao::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.6f, 1.8f).build("ilusao"));

    public static final String[] PODERES = {
            "Feixe Solar", "Prisão de Luar", "Miragem",
            "Véu Lunar", "Supernova", "Eclipse Total"};

    public Fadas(IEventBus bus) {
        ITEMS.register(bus);
        ENTIDADES.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) ->
                e.put(ILUSAO.get(), Ilusao.atributos().build()));
        bus.addListener(Rede::registrar);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
