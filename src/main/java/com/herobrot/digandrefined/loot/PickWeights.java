package com.herobrot.digandrefined.loot;

import java.util.HashMap;
import java.util.Map;

import com.herobrot.digandrefined.item.PickMaterial;

public final class PickWeights {
    private static final int[] BASE = {60, 32, 8};
    private static final GradeWeights ROUGH_COPPER_PICK = new GradeWeights(54, 40, 6);
    private static final GradeWeights REFINED_NETHERITE_PICK = new GradeWeights(20, 50, 30);
    private static final int[] MATERIAL_STEP = {-5, 3, 2};
    private static final int[] GRADE_STEP = {-10, 6, 4};
    private static final int BASE_LEVEL = 1;

    private PickWeights() {}

    public static Map<String, Map<String, GradeWeights>> table(boolean noPureWithImpurePick, PickMaterial... materials) {
        Map<String, Map<String, GradeWeights>> table = new HashMap<>();
        for (PickMaterial material : materials) {
            Map<String, GradeWeights> byGrade = new HashMap<>();
            byGrade.put("normal", of(material, 0, false));
            if (material == PickMaterial.NETHERITE) byGrade.put(material.pureKey(), REFINED_NETHERITE_PICK);
            if (material.graded()) {
                byGrade.put(material.impureKey(), material == PickMaterial.COPPER
                        ? ROUGH_COPPER_PICK
                        : of(material, -1, noPureWithImpurePick));
                if (material.hasPureTier())
                    byGrade.put(material.pureKey(), of(material, 1, false));
            }
            table.put(material.id(), byGrade);
        }
        return table;
    }

    private static GradeWeights of(PickMaterial material, int gradeStep, boolean moveToNormal) {
        int levels = material.level() - BASE_LEVEL;
        int impure = weight(0, levels, gradeStep);
        int normal = weight(1, levels, gradeStep);
        int pure = weight(2, levels, gradeStep);
        if (moveToNormal) {
            normal += pure;
            pure = 0;
        }
        return new GradeWeights(impure, normal, pure);
    }

    private static int weight(int index, int levels, int gradeStep) {
        return Math.max(0, BASE[index] + levels * MATERIAL_STEP[index] + gradeStep * GRADE_STEP[index]);
    }
}