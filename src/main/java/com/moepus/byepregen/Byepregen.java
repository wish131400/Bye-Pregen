package com.moepus.byepregen;

import com.moepus.byepregen.compat.GcFreeCompat;
import net.minecraftforge.fml.common.Mod;

@Mod(Byepregen.MODID)
public class Byepregen {
    public static final String MODID = "byepregen";

    public Byepregen() {
        GcFreeCompat.register();
    }
}
