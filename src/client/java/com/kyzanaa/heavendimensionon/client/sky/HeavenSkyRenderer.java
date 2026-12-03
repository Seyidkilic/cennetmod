package com.kyzanaa.heavendimensionon.client.sky;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Cennet boyutunun ozel gokyuzu cizimi:
 *  1) yukseklige bagli mavi -> pembe gradyan kubbe,
 *  2) tepede sabit gunes (zaman 6000'e sabit),
 *  3) uzak ufukta yari saydam bir gokkusagi yayi.
 * Vanilla gokyuzu (kubbe, gunes/ay, yildizlar) bu boyutta tamamen bunun yerine gecer.
 */
public class HeavenSkyRenderer implements DimensionRenderingRegistry.SkyRenderer {
	private static final ResourceLocation SUN = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");

	private static final int SEGMENTS = 32;
	private static final float DOME_RADIUS = 400.0F;
	/** Kubbe halkalarinin yukselis acilari (derece): nadir -> zirve. */
	private static final float[] ELEVATIONS = {-90.0F, -12.0F, 0.0F, 5.0F, 12.0F, 24.0F, 40.0F, 60.0F, 80.0F, 90.0F};

	// Gokkusagi geometrisi (dikey duzlemde yarim halka).
	private static final float RAINBOW_DISTANCE = 220.0F;
	private static final float RAINBOW_CENTER_DROP = 0.12F;    // merkez ufkun altinda (R * bu oran)
	private static final float RAINBOW_OUTER_RADIUS = 0.58F;   // R * bu oran
	private static final float BAND_WIDTH = 3.4F;
	private static final float RAINBOW_ALPHA = 0.20F;
	private static final float RAINBOW_AZIMUTH = (float) Math.toRadians(-55.0D);
	/** Kirmizi (dis) -> mor (ic). */
	/** Bantlarin ust/alt kenarlarindaki sonum: dis ve ic bantlar daha silik, ortadakiler daha belirgin. */
	private static final float[] BAND_STRENGTH = {0.55F, 0.80F, 1.00F, 1.00F, 1.00F, 0.80F, 0.55F};
	/** Her bandin dis/ic kenarinda alfa bu orana kadar solar (yumusak kaynasma). */
	private static final float BAND_EDGE_ALPHA = 0.30F;
	private static final float[][] BANDS = {
			{1.00F, 0.30F, 0.35F},
			{1.00F, 0.62F, 0.30F},
			{1.00F, 0.92F, 0.40F},
			{0.45F, 0.90F, 0.50F},
			{0.38F, 0.80F, 1.00F},
			{0.45F, 0.50F, 1.00F},
			{0.72F, 0.46F, 0.95F}
	};

	public static void register(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
		DimensionRenderingRegistry.registerSkyRenderer(dimension, new HeavenSkyRenderer());
	}

	@Override
	public void render(WorldRenderContext context) {
		Matrix4f matrix = context.positionMatrix();
		double camY = context.camera().getPosition().y;
		float pink = HeavenSkyColors.pinkFactor(camY);

		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		drawDome(matrix, pink);
		// Gunes dokusunun siyah zemini saydam gorunsun: vanilla gibi eklemeli (additive) karisim.
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
				GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		drawSun(matrix);
		RenderSystem.defaultBlendFunc();
		drawRainbow(matrix, pink);

		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
		RenderSystem.enableCull();
	}

	private static void drawDome(Matrix4f matrix, float pink) {
		Vec3 horizon = HeavenSkyColors.horizon(pink);
		Vec3 zenith = HeavenSkyColors.zenith(pink);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		for (int ring = 0; ring < ELEVATIONS.length - 1; ring++) {
			float e0 = ELEVATIONS[ring] * Mth.DEG_TO_RAD;
			float e1 = ELEVATIONS[ring + 1] * Mth.DEG_TO_RAD;
			Vec3 c0 = domeColor(horizon, zenith, ELEVATIONS[ring]);
			Vec3 c1 = domeColor(horizon, zenith, ELEVATIONS[ring + 1]);
			for (int seg = 0; seg < SEGMENTS; seg++) {
				float a0 = (float) (Math.PI * 2.0D * seg / SEGMENTS);
				float a1 = (float) (Math.PI * 2.0D * (seg + 1) / SEGMENTS);
				vertex(buffer, matrix, e0, a0, c0);
				vertex(buffer, matrix, e0, a1, c0);
				vertex(buffer, matrix, e1, a1, c1);
				vertex(buffer, matrix, e1, a0, c1);
			}
		}
		BufferUploader.drawWithShader(buffer.buildOrThrow());
	}

	/** Ufuktan yukari dogru ufuk -> tepe rengi; ufkun altinda ufuk rengi. */
	private static Vec3 domeColor(Vec3 horizon, Vec3 zenith, float elevationDegrees) {
		if (elevationDegrees <= 0.0F) {
			return horizon;
		}
		float t = (float) Math.pow(Math.sin(elevationDegrees * Mth.DEG_TO_RAD), 0.55D);
		return HeavenSkyColors.lerp(horizon, zenith, t);
	}

	private static void vertex(BufferBuilder buffer, Matrix4f matrix, float elevation, float azimuth, Vec3 color) {
		float cos = Mth.cos(elevation);
		float x = DOME_RADIUS * cos * Mth.cos(azimuth);
		float y = DOME_RADIUS * Mth.sin(elevation);
		float z = DOME_RADIUS * cos * Mth.sin(azimuth);
		buffer.addVertex(matrix, x, y, z).setColor((float) color.x, (float) color.y, (float) color.z, 1.0F);
	}

	private static void drawSun(Matrix4f matrix) {
		float size = 26.0F;
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, SUN);
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		buffer.addVertex(matrix, -size, 100.0F, -size).setUv(0.0F, 0.0F);
		buffer.addVertex(matrix, size, 100.0F, -size).setUv(1.0F, 0.0F);
		buffer.addVertex(matrix, size, 100.0F, size).setUv(1.0F, 1.0F);
		buffer.addVertex(matrix, -size, 100.0F, size).setUv(0.0F, 1.0F);
		BufferUploader.drawWithShader(buffer.buildOrThrow());
	}

	/** Uzak ufukta, dikey bir duzlemde, kenarlari yumusakca solan 7 renkli yari saydam yay. */
	private static void drawRainbow(Matrix4f matrix, float pink) {
		float r = RAINBOW_DISTANCE;
		float hx = Mth.cos(RAINBOW_AZIMUTH);
		float hz = Mth.sin(RAINBOW_AZIMUTH);
		// Yaya dik yatay yon.
		float sx = -hz;
		float sz = hx;
		float cx = hx * r;
		float cz = hz * r;
		float cy = -r * RAINBOW_CENTER_DROP;
		float outer = r * RAINBOW_OUTER_RADIUS;
		// Ufkun biraz ustunden baslayip biten aci araligi.
		float phi0 = (float) Math.asin(Mth.clamp((-cy + 2.0F) / outer, 0.0F, 0.95F));
		float phi1 = (float) Math.PI - phi0;
		int steps = 48;
		// Pembe ortamda gokkusagi biraz daha silik.
		float alpha = RAINBOW_ALPHA * (1.0F - 0.25F * pink);

		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		for (int band = 0; band < BANDS.length; band++) {
			float rOut = outer - band * BAND_WIDTH;
			float rMid = rOut - BAND_WIDTH * 0.5F;
			float rIn = rOut - BAND_WIDTH;
			float[] c = BANDS[band];
			float strength = BAND_STRENGTH[band];
			for (int i = 0; i < steps; i++) {
				float p0 = phi0 + (phi1 - phi0) * i / steps;
				float p1 = phi0 + (phi1 - phi0) * (i + 1) / steps;
				float f0 = alpha * strength * edgeFade(i, steps);
				float f1 = alpha * strength * edgeFade(i + 1, steps);
				// Dis yari: kenardan ortaya dogru belirginlesir.
				strip(buffer, matrix, cx, cy, cz, sx, sz, rOut, rMid, p0, p1, c, f0 * BAND_EDGE_ALPHA, f1 * BAND_EDGE_ALPHA, f0, f1);
				// Ic yari: ortadan kenara dogru solar.
				strip(buffer, matrix, cx, cy, cz, sx, sz, rMid, rIn, p0, p1, c, f0, f1, f0 * BAND_EDGE_ALPHA, f1 * BAND_EDGE_ALPHA);
			}
		}
		BufferUploader.drawWithShader(buffer.buildOrThrow());
	}

	/** Yayin iki ucunda saydamlasma (0 -> 1 -> 0). */
	private static float edgeFade(int i, int steps) {
		float t = (float) i / steps;
		float edge = Math.min(t, 1.0F - t) / 0.26F;
		edge = Mth.clamp(edge, 0.0F, 1.0F);
		return edge * edge * (3.0F - 2.0F * edge);
	}

	private static void strip(BufferBuilder buffer, Matrix4f matrix, float cx, float cy, float cz, float sx, float sz,
			float rA, float rB, float p0, float p1, float[] c, float aA0, float aA1, float aB0, float aB1) {
		rainbowVertex(buffer, matrix, cx, cy, cz, sx, sz, rA, p0, c, aA0);
		rainbowVertex(buffer, matrix, cx, cy, cz, sx, sz, rA, p1, c, aA1);
		rainbowVertex(buffer, matrix, cx, cy, cz, sx, sz, rB, p1, c, aB1);
		rainbowVertex(buffer, matrix, cx, cy, cz, sx, sz, rB, p0, c, aB0);
	}

	private static void rainbowVertex(BufferBuilder buffer, Matrix4f matrix, float cx, float cy, float cz,
			float sx, float sz, float radius, float phi, float[] color, float alpha) {
		float along = Mth.cos(phi) * radius;
		float up = Mth.sin(phi) * radius;
		buffer.addVertex(matrix, cx + sx * along, cy + up, cz + sz * along)
				.setColor(color[0], color[1], color[2], alpha);
	}
}
