package com.snowyrails.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.snowyrails.block.AuroraCargoBlock;
import com.snowyrails.block.GaugeBlock;
import com.snowyrails.train.ClientTrainState;
import com.snowyrails.train.TrainContraptionEntity;
import com.snowyrails.train.TrainLayout;
import com.snowyrails.world.WorldGenMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.lighting.LightLayer;

import java.util.List;

/**
 * Renders the assembled train from the synced block snapshot:
 * every block via BlockRenderDispatcher (with LIT/OPEN substituted from engine state),
 * interactive BlockEntities through their static renderModel methods.
 */
public class TrainContraptionRenderer extends EntityRenderer<TrainContraptionEntity> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("snowyrails", "textures/block/metal_floor.png");

    private static int cachedVersion = -1;
    private static List<TrainLayout.Placed> cachedBlocks = List.of();

    public TrainContraptionRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public boolean shouldRender(TrainContraptionEntity train, net.minecraft.client.renderer.culling.Frustum frustum,
                                double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public void render(TrainContraptionEntity train, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight) {
        Level level = train.level();
        if (!(level instanceof net.minecraft.client.multiplayer.ClientLevel clientLevel)) {
            return;
        }
        if (cachedVersion != ClientTrainState.blocksVersion) {
            cachedVersion = ClientTrainState.blocksVersion;
            cachedBlocks = ClientTrainState.syncedBlocks.isEmpty()
                    ? TrainLayout.blocks()
                    : ClientTrainState.syncedBlocks;
        }

        Minecraft mc = Minecraft.getInstance();
        BlockRenderDispatcher dispatcher = mc.getBlockRenderer();

        double entityRenderX = Mth.lerp(partialTick, train.xo, train.getX());
        double renderX = train.renderX(partialTick);

        pose.pushPose();
        pose.translate(renderX - entityRenderX, 0.0D, 0.0D);

        boolean lit = ClientTrainState.engineRunning;
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();

        for (TrainLayout.Placed p : cachedBlocks) {
            BlockState state = p.state();
            if (state.hasProperty(BlockStateProperties.LIT)) {
                state = state.setValue(BlockStateProperties.LIT, lit);
            }
            if (state.hasProperty(BlockStateProperties.OPEN)) {
                state = state.setValue(BlockStateProperties.OPEN, true);
            }
            pose.pushPose();
            pose.translate(p.dx(), p.dy(), p.dz());

            int wx = (int) Math.floor(renderX) + p.dx();
            mpos.set(wx, WorldGenMath.FLOOR_Y + p.dy(), p.dz());
            int blockLight = clientLevel.getBrightness(LightLayer.BLOCK, mpos);
            int skyLight = clientLevel.getBrightness(LightLayer.SKY, mpos);
            int light = LightTexture.pack(blockLight, skyLight);

            if (!state.isAir()) {
                dispatcher.renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            }
            if (state.getBlock() instanceof GaugeBlock gauge) {
                GaugeRenderer.renderStatic(gauge.getKind(), partialTick, pose, buffers);
            } else if (state.getBlock() instanceof AuroraCargoBlock) {
                AuroraRenderer.renderStatic(partialTick, pose, buffers);
            }
            pose.popPose();
        }

        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(TrainContraptionEntity entity) {
        return TEXTURE;
    }
}
