package com.herobrot.digandrefined.datagen;

import java.util.Locale;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.item.*;
import com.herobrot.digandrefined.registry.ModBlocks;
import com.herobrot.digandrefined.registry.ModItems;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    private final String lang;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, locale);
        this.lang = locale;
    }

    @Override
    protected void addTranslations() {
        add("itemGroup." + DigandRefined.MODID, "Dig and Refined");

        boolean spanish = lang.equals("es_es");

        if (spanish) {
            addItem(ModItems.IMPURE_COAL, "Carbón impuro");
            addItem(ModItems.PURE_COAL, "Carbón puro");
            addItem(ModItems.IMPURE_RAW_IRON, "Hierro en bruto impuro");
            addItem(ModItems.PURE_RAW_IRON, "Hierro en bruto puro");
            addItem(ModItems.IMPURE_IRON_INGOT, "Lingote de hierro impuro");
            addItem(ModItems.PURE_IRON_INGOT, "Lingote de hierro puro");
            addItem(ModItems.ROUGH_COPPER, "Cobre en bruto robusto");
            addItem(ModItems.PURE_RAW_COPPER, "Cobre en bruto puro");
            addItem(ModItems.ROUGH_COPPER_INGOT, "Lingote de cobre robusto");
            addItem(ModItems.PURE_COPPER_INGOT, "Lingote de cobre puro");
            addItem(ModItems.IMPURE_RAW_GOLD, "Oro en bruto impuro");
            addItem(ModItems.PURE_RAW_GOLD, "Oro en bruto puro");
            addItem(ModItems.IMPURE_GOLD_INGOT, "Lingote de oro impuro");
            addItem(ModItems.PURE_GOLD_INGOT, "Lingote de oro puro");
            addItem(ModItems.IMPURE_DIAMOND, "Diamante impuro");
            addItem(ModItems.PURE_DIAMOND, "Diamante puro");
            addItem(ModItems.PURE_NETHERITE_SCRAP, "Fragmento de netherita puro");
            addItem(ModItems.REFINED_NETHERITE_INGOT, "Lingote de netherita refinada");
            addBlock(ModBlocks.FORGE, "Fragua");
            add("container.digandrefined.forge", "Fragua");
        } else {
            addItem(ModItems.IMPURE_COAL, "Impure Coal");
            addItem(ModItems.PURE_COAL, "Pure Coal");
            addItem(ModItems.IMPURE_RAW_IRON, "Impure Raw Iron");
            addItem(ModItems.PURE_RAW_IRON, "Pure Raw Iron");
            addItem(ModItems.IMPURE_IRON_INGOT, "Impure Iron Ingot");
            addItem(ModItems.PURE_IRON_INGOT, "Pure Iron Ingot");
            addItem(ModItems.ROUGH_COPPER, "Rough Copper");
            addItem(ModItems.PURE_RAW_COPPER, "Pure Raw Copper");
            addItem(ModItems.ROUGH_COPPER_INGOT, "Rough Copper Ingot");
            addItem(ModItems.PURE_COPPER_INGOT, "Pure Copper Ingot");
            addItem(ModItems.IMPURE_RAW_GOLD, "Impure Raw Gold");
            addItem(ModItems.PURE_RAW_GOLD, "Pure Raw Gold");
            addItem(ModItems.IMPURE_GOLD_INGOT, "Impure Gold Ingot");
            addItem(ModItems.PURE_GOLD_INGOT, "Pure Gold Ingot");
            addItem(ModItems.IMPURE_DIAMOND, "Impure Diamond");
            addItem(ModItems.PURE_DIAMOND, "Pure Diamond");
            addItem(ModItems.PURE_NETHERITE_SCRAP, "Pure Netherite Scrap");
            addItem(ModItems.REFINED_NETHERITE_INGOT, "Refined Netherite Ingot");
            addBlock(ModBlocks.FORGE, "Forge");
            add("container.digandrefined.forge", "Forge");
        }

        for (GradedMetal metal : GradedMetal.values())
            for (Grade grade : metal.grades()) {
                ToolSet set = ModItems.tools(metal, grade);
                for (GearType type : GearType.values())
                    addItem(type.item(set), spanish ? spanishName(type, metal, grade) : englishName(type, metal, grade));
                ArmorSet armor = ModItems.armor(metal, grade);
                for (ArmorPiece piece : ArmorPiece.values())
                    addItem(piece.item(armor), spanish ? spanishName(piece, metal, grade) : englishName(piece, metal, grade));
            }
    }

    private static String englishName(GearType type, GradedMetal metal, Grade grade) {
        return capitalize(metal.gradeId(grade)) + " " + capitalize(metal.gearName()) + " " + type.englishName();
    }

    private static String englishName(ArmorPiece piece, GradedMetal metal, Grade grade) {
        return capitalize(metal.gradeId(grade)) + " " + capitalize(metal.gearName()) + " " + piece.englishName();
    }

    private static String spanishName(GearType type, GradedMetal metal, Grade grade) {
        return type.spanishName() + " de " + metal.spanishName() + " " + metal.spanishStem(grade)
                + metal.spanishEnding(type.spanishEnding());
    }

    private static String spanishName(ArmorPiece piece, GradedMetal metal, Grade grade) {
        return piece.spanishName() + " de " + metal.spanishName() + " " + metal.spanishStem(grade)
                + metal.spanishEnding(piece.spanishEnding());
    }

    private static String capitalize(String text) {
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }
}