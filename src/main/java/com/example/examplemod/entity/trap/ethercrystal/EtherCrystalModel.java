package com.example.examplemod.entity.trap.ethercrystal;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.entity.monster.ethereal.dullahan.DullahanConfig;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EtherCrystalModel extends GeoModel<EtherCrystalTrap> {
    private final ResourceLocation geo0Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.GEO0_PATH);
    private final ResourceLocation geo1Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.GEO1_PATH);
    private final ResourceLocation geo2Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.GEO2_PATH);
    private final ResourceLocation geo3Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.GEO3_PATH);

    private final ResourceLocation texture0Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.TEXTURE0_PATH);
    private final ResourceLocation texture1Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.TEXTURE1_PATH);
    private final ResourceLocation texture2Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.TEXTURE2_PATH);
    private final ResourceLocation texture3Rl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.TEXTURE3_PATH);

    private final ResourceLocation animationRl = new ResourceLocation(ExampleMod.MOD_ID, EtherCrystalConfig.ANIMATION_PATH);

    @Override
    public ResourceLocation getModelResource(EtherCrystalTrap etherCrystalTrap) {
        byte orderNumber = etherCrystalTrap.getEntityData().get(EtherCrystalTrap.CLIENT_ORDER_NUMBER);
        System.out.println(orderNumber);
        if (orderNumber == 0) {
            return geo0Rl;
        }
        else if (orderNumber == 1) {
            return geo1Rl;
        }
        else if (orderNumber == 2) {
            return geo2Rl;
        }
        return geo3Rl;
    }

    @Override
    public ResourceLocation getTextureResource(EtherCrystalTrap etherCrystalTrap) {
        byte orderNumber = etherCrystalTrap.getEntityData().get(EtherCrystalTrap.CLIENT_ORDER_NUMBER);
        if (orderNumber == 0) {
            return texture0Rl;
        }
        else if (orderNumber == 1) {
            return texture1Rl;
        }
        else if (orderNumber == 2) {
            return texture2Rl;
        }
        return texture3Rl;
    }

    @Override
    public ResourceLocation getAnimationResource(EtherCrystalTrap etherCrystalTrap) {
        return animationRl;
    }
}
