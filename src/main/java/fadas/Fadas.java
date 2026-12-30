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

    public static final String[] PODERES = {
            "Lança Solar", "Lâmina Crescente", "Escudo de Halo",
            "Chuva de Estrelas", "Luz Curativa", "Eclipse Total"};

    public Fadas(IEventBus bus) {
        ITEMS.register(bus);
        bus.addListener(Rede::registrar);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }
}
