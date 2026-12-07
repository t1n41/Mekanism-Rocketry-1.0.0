package pl.sternik.mekrocketry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeHasBounding;
import mekanism.common.block.prefab.BlockTile;
import mekanism.common.block.transmitter.BlockTransmitter;
import mekanism.common.util.WorldUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import pl.sternik.mekrocketry.MekRocketry;

/**
 * Shows where a Mekanism / More Machine block will stand before it is placed:
 * a green box where it fits, red where something is in the way.
 */
@Mod.EventBusSubscriber(modid = MekRocketry.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class PlacementPreview {

    private static final Set<String> NAMESPACES = Set.of("mekanism", "mekanismgenerators", "mekanismadditions", "mekmm",
          "mekanism_extras", "mekanism_rocketry");

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.options.hideGui || !(mc.hitResult instanceof BlockHitResult hit)
            || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        InteractionHand hand = InteractionHand.MAIN_HAND;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof BlockItem)) {
            hand = InteractionHand.OFF_HAND;
            stack = player.getOffhandItem();
            if (!(stack.getItem() instanceof BlockItem)) {
                return;
            }
        }
        Block block = ((BlockItem) stack.getItem()).getBlock();
        if (!shouldPreview(block)) {
            return;
        }
        BlockPlaceContext ctx = new BlockPlaceContext(new UseOnContext(player, hand, hit));
        BlockPos pos = ctx.getClickedPos();
        BlockState state = ctx.canPlace() ? block.getStateForPlacement(ctx) : null;

        List<BlockPos> positions = new ArrayList<>();
        positions.add(pos);
        AttributeHasBounding bounding = Attribute.get(block, AttributeHasBounding.class);
        if (bounding != null && state != null) {
            bounding.getPositions(pos, state).forEach(p -> positions.add(p.immutable()));
        }
        List<Boolean> ok = new ArrayList<>();
        boolean all = true;
        for (BlockPos p : positions) {
            boolean valid;
            if (p.equals(pos)) {
                valid = state != null && state.canSurvive(level, pos) && level.isUnobstructed(state, pos, net.minecraft.world.phys.shapes.CollisionContext.of(player));
            } else {
                valid = WorldUtils.isValidReplaceableBlock(level, p);
            }
            ok.add(valid);
            all &= valid;
        }

        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        AABB total = null;
        for (BlockPos p : positions) {
            total = total == null ? new AABB(p) : total.minmax(new AABB(p));
        }
        float r = all ? 0.25F : 1.0F, gr = all ? 1.0F : 0.25F, b = all ? 0.45F : 0.25F;
        VertexConsumer fill = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();
        quadsBox(fill, m, total.inflate(0.003), r, gr, b, 0.12F);
        for (int i = 0; i < positions.size(); i++) {
            if (!ok.get(i)) {
                quadsBox(fill, m, new AABB(positions.get(i)).inflate(0.006), 1.0F, 0.1F, 0.1F, 0.4F);
            }
        }
        buffers.endBatch(RenderType.debugQuads());
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(pose, lines, total.inflate(0.004), r, gr, b, 1.0F);
        buffers.endBatch(RenderType.lines());
        pose.popPose();
    }

    private static void quadsBox(VertexConsumer c, Matrix4f m, AABB a, float r, float g, float b, float al) {
        float x0 = (float) a.minX, y0 = (float) a.minY, z0 = (float) a.minZ, x1 = (float) a.maxX, y1 = (float) a.maxY, z1 = (float) a.maxZ;
        float[][] f = {
              {x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1},
              {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0},
              {x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0},
              {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1},
              {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0},
              {x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1}};
        for (float[] q : f) {
            for (int i = 0; i < 12; i += 3) {
                c.vertex(m, q[i], q[i + 1], q[i + 2]).color(r, g, b, al).endVertex();
            }
            for (int i = 9; i >= 0; i -= 3) {
                c.vertex(m, q[i], q[i + 1], q[i + 2]).color(r, g, b, al).endVertex();
            }
        }
    }

    private static boolean shouldPreview(Block block) {
        if (Attribute.has(block, AttributeHasBounding.class)) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        return id != null && NAMESPACES.contains(id.getNamespace()) && block instanceof BlockTile && !(block instanceof BlockTransmitter);
    }
}
