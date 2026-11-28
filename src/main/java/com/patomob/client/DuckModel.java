package com.patomob.client;

import com.patomob.entity.DuckEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class DuckModel extends SinglePartEntityModel<DuckEntity> {
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public DuckModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = body.getChild("tail");
        this.rightWing = body.getChild("right_wing");
        this.leftWing = body.getChild("left_wing");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4, -4, -7, 8, 8, 14),
                ModelTransform.pivot(0, 17, 0));
        body.addChild("tail",
                ModelPartBuilder.create().uv(0, 22).cuboid(-3, -1, 0, 6, 2, 4),
                ModelTransform.of(0, -1, 7, -0.4f, 0, 0));
        body.addChild("right_wing",
                ModelPartBuilder.create().uv(0, 44).cuboid(-1, 0, 0, 1, 5, 10),
                ModelTransform.pivot(-4, -3, -5));
        body.addChild("left_wing",
                ModelPartBuilder.create().uv(24, 44).cuboid(0, 0, 0, 1, 5, 10),
                ModelTransform.pivot(4, -3, -5));

        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create().uv(0, 28).cuboid(-3, -8, -3, 6, 8, 6),
                ModelTransform.pivot(0, 14, -6));
        head.addChild("beak",
                ModelPartBuilder.create().uv(24, 28).cuboid(-2, -3, -6, 4, 2, 3),
                ModelTransform.NONE);

        ModelPartData rl = root.addChild("right_leg",
                ModelPartBuilder.create().uv(46, 0).cuboid(-1, 0, -1, 2, 2, 2),
                ModelTransform.pivot(-2, 21, 0));
        rl.addChild("foot",
                ModelPartBuilder.create().uv(46, 12).cuboid(-2, 2, -4, 4, 1, 5),
                ModelTransform.NONE);
        ModelPartData ll = root.addChild("left_leg",
                ModelPartBuilder.create().uv(46, 4).cuboid(-1, 0, -1, 2, 2, 2),
                ModelTransform.pivot(2, 21, 0));
        ll.addChild("foot",
                ModelPartBuilder.create().uv(46, 18).cuboid(-2, 2, -4, 4, 1, 5),
                ModelTransform.NONE);

        return TexturedModelData.of(data, 64, 64);
    }

    /** Curva de cabezazo: eco hacia atrás (carga), golpe rápido hacia abajo, recuperación suave. */
    private static float headCurve(float p) {
        if (p <= 0.0f) return 0.0f;
        if (p < 0.3f) {
            float t = p / 0.3f;
            return -0.9f * smooth(t);
        } else if (p < 0.5f) {
            float t = (p - 0.3f) / 0.2f;
            return MathHelper.lerp(t * t, -0.9f, 1.2f);
        } else {
            float t = (p - 0.5f) / 0.5f;
            return 1.2f * (1.0f - smooth(t));
        }
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    @Override
    public void setAngles(DuckEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        float p = entity.getAttackProgress(animationProgress - entity.age);
        float c = headCurve(p);

        // Cabeza: sigue la mirada + cabezazo
        head.yaw = headYaw * ((float) Math.PI / 180f);
        head.pitch = headPitch * ((float) Math.PI / 180f) + c;
        head.roll = 0.0f;
        if (p > 0.3f && p < 0.7f) {
            // pequeño temblor al impactar
            head.roll = MathHelper.sin(animationProgress * 2.5f) * 0.12f;
        }
        // La cabeza se echa atrás al cargar y se lanza hacia delante al golpear
        head.pivotY = 14.0f + (c < 0 ? -c * 1.5f : c * 1.5f);
        head.pivotZ = -6.0f + (c < 0 ? -c / 0.9f * 2.5f : -c / 1.2f * 4.0f);

        // Cuerpo se inclina con el golpe
        body.pitch = c * 0.25f;
        body.yaw = 0.0f;
        body.roll = 0.0f;

        // Alas: se abren al cargar el golpe + aleteo suave al andar
        float flare = Math.abs(Math.min(c, 0.0f)) * 1.1f + (p > 0 ? 0.25f : 0.0f);
        float flap = MathHelper.sin(animationProgress * 0.6f) * 0.05f
                + MathHelper.sin(limbAngle * 0.6662f) * 0.15f * limbDistance;
        rightWing.roll = flare + flap;
        leftWing.roll = -(flare + flap);
        rightWing.pitch = 0;
        leftWing.pitch = 0;

        // Cola con meneo
        tail.yaw = MathHelper.sin(animationProgress * 0.3f + limbAngle) * 0.12f;

        // Patas
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662f) * 1.4f * limbDistance;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662f + (float) Math.PI) * 1.4f * limbDistance;
    }

    @Override
    public ModelPart getPart() {
        return root;
    }
}
