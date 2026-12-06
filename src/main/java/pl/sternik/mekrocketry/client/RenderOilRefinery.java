package pl.sternik.mekrocketry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import pl.sternik.mekrocketry.MekRocketry;
import pl.sternik.mekrocketry.common.oil.TileEntityOilRefinery;

/** Rysuje cala zlozona rafinerie 5x3x3 z czesci modelu (kazda czesc miesci sie w 3x3x3). */
public class RenderOilRefinery implements BlockEntityRenderer<TileEntityOilRefinery> {

    public RenderOilRefinery(BlockEntityRendererProvider.Context context) {
    }

    public static ResourceLocation model(RefineryParts.Part p, boolean active) {
        return MekRocketry.rl("block/" + p.name() + (active && p.hasActive() ? "_active" : ""));
    }

    @Override
    public void render(@NotNull TileEntityOilRefinery tile, float partialTick, @NotNull PoseStack pose, @NotNull MultiBufferSource buffer, int light, int overlay) {
        var mm = Minecraft.getInstance().getModelManager();
        var vc = buffer.getBuffer(RenderType.cutout());
        Direction facing = tile.getDirection();
        float rot = switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-rot));
        pose.translate(-0.5, 0, -0.5);
        boolean active = tile.getActive();
        for (RefineryParts.Part p : RefineryParts.PARTS) {
            pose.pushPose();
            pose.translate(p.x(), p.y(), p.z());
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), vc, null, mm.getModel(model(p, active)), 1, 1, 1, light,
                  OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(@NotNull TileEntityOilRefinery tile) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }
}
