package pl.sternik.mekrocketry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.MekRocketry;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRig;

/** Gorna czesc wiezy wiertniczej (powyzej 2 blokow) + ruchomy hak z lina. */
public class RenderOilRig implements BlockEntityRenderer<TileEntityOilRig> {

    public static final ResourceLocation UPPER1 = MekRocketry.rl("block/oil_rig_upper1");
    public static final ResourceLocation UPPER2 = MekRocketry.rl("block/oil_rig_upper2");
    public static final ResourceLocation HOOK = MekRocketry.rl("block/oil_rig_hook");
    public static final ResourceLocation CABLE = MekRocketry.rl("block/oil_rig_cable");

    public RenderOilRig(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull TileEntityOilRig tile, float partialTick, @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        var mm = Minecraft.getInstance().getModelManager();
        var vc = buffer.getBuffer(RenderType.cutout());
        pose.pushPose();
        Direction facing = tile.getDirection();
        float rot = switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-rot));
        pose.translate(-0.5, 0, -0.5);

        pose.pushPose();
        pose.translate(0, 2, 0);
        draw(mm.getModel(UPPER1), pose, vc, light);
        pose.translate(0, 2, 0);
        draw(mm.getModel(UPPER2), pose, vc, light);
        pose.popPose();

        // hak: miedzy 2.6 a 5.0 bloku, jezdzi gora-dol gdy platforma pracuje
        float anim = Mth.lerp(partialTick, tile.prevAnimation, tile.animation);
        float hookY = 3.8F + 1.2F * Mth.sin(anim);
        float crownY = 5.85F;
        pose.pushPose();
        pose.translate(0, hookY, 0);
        draw(mm.getModel(HOOK), pose, vc, light);
        pose.popPose();
        float len = crownY - (hookY + 7 / 16F);
        if (len > 0) {
            for (float dx : new float[]{-2 / 16F, 2 / 16F}) {
                pose.pushPose();
                pose.translate(dx, hookY + 7 / 16F, 0);
                pose.scale(1, len, 1);
                draw(mm.getModel(CABLE), pose, vc, light);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void draw(BakedModel model, PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer vc, int light) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), vc, null, model, 1, 1, 1, light,
              OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityOilRig tile) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
