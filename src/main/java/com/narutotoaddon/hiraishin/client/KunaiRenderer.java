package com.narutotoaddon.hiraishin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.narutotoaddon.hiraishin.entity.HiraishinKunaiEntity;
import com.narutotoaddon.hiraishin.registry.ModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Desenha a kunai como o sprite do item, orientado na direcao do voo (duas lâminas cruzadas para dar volume). */
public class KunaiRenderer extends EntityRenderer<HiraishinKunaiEntity> {
    private final ItemRenderer itemRenderer;

    public KunaiRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itemRenderer = ctx.getItemRenderer();
    }

    @Override
    public void render(HiraishinKunaiEntity e, float yaw, float partialTick, PoseStack ps, MultiBufferSource buffer, int light) {
        ItemStack stack = new ItemStack(ModItems.HIRAISHIN_KUNAI.get());
        for (int i = 0; i < 2; i++) {
            ps.pushPose();
            ps.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, e.yRotO, e.getYRot()) - 90.0F));
            ps.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, e.xRotO, e.getXRot()) - 45.0F));
            if (i == 1) {
                ps.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            ps.scale(1.5F, 1.5F, 1.5F);
            this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buffer, e.level(), e.getId());
            ps.popPose();
        }
        super.render(e, yaw, partialTick, ps, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(HiraishinKunaiEntity e) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
