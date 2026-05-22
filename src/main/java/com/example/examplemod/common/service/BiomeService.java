package com.example.examplemod.common.service;

import com.example.examplemod.common.data.dto.HollowAttributeDTO;
import net.minecraft.server.level.ServerLevel;

public interface BiomeService {
    HollowAttributeDTO generateRandomHollow(ServerLevel overworld, String hollowName, Integer radius);
}
