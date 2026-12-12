package com.xiaozhi.tpa;

import com.xiaozhi.tpa.commands.CommandRegister;
import com.xiaozhi.tpa.data.TpaManager;
import com.xiaozhi.tpa.util.SaveBackPosition;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Mod(XiaozhiTpaMod.MODID)
public final class XiaozhiTpaMod {
    public static final String MODID = "xiaozhi_tpa";

    public XiaozhiTpaMod() {
        RegisterCommandsEvent.BUS.addListener(XiaozhiTpaMod::register);
        LivingDeathEvent.BUS.addListener(XiaozhiTpaMod::onDeath);
        ServerStoppedEvent.BUS.addListener(event -> { TpaManager.clear(); });
    }

    private static void register(RegisterCommandsEvent event) {
        CommandRegister.registerAll(event.getDispatcher());
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SaveBackPosition.save(player);
    }
}
