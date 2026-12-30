package fadas;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class IlusaoRenderer extends LivingEntityRenderer<Ilusao, PlayerModel<Ilusao>> {
    public IlusaoRenderer(EntityRendererProvider.Context c) {
        super(c, new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        addLayer(new ItemInHandLayer<>(this, c.getItemInHandRenderer()));
        addLayer(new CamadaTraje<>(this, c.getModelSet()));
        addLayer(new CamadaAsas<>(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Ilusao e) {
        PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(e.getDono());
        return info != null ? info.getSkin().texture() : DefaultPlayerSkin.get(e.getDono()).texture();
    }

    @Override
    protected boolean shouldShowName(Ilusao e) { return false; }
}
