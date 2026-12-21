package me.superckl.dpu.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

public final class DPUKeyMappings {

    public static final KeyMapping DISABLE_EXCLUDE = new KeyMapping("key.dpu.disable_excludifier",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.dpu");

    private DPUKeyMappings() {}
}
