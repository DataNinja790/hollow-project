package com.example.examplemod.common.service;

import com.example.examplemod.common.data.HollowAttributeData;
import net.minecraft.server.level.ServerLevel;

public interface BiomeService {
    HollowAttributeData generateRandomHollow(ServerLevel overworld, String hollowName, Integer radius);
}
