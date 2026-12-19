package com.despairmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeyMappings
{
    public static final String KEY_CATEGORY_DESPAIRMOD = "key.category.despairmod";
    public static final String KEY_OPEN_ENHANCEMENT_SCREEN = "key.despairmod.open_enhancement_screen";

    public static final KeyMapping OPEN_ENHANCEMENT_SCREEN = new KeyMapping(
            KEY_OPEN_ENHANCEMENT_SCREEN,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            KEY_CATEGORY_DESPAIRMOD
    );

    private ModKeyMappings()
    {
    }
}
