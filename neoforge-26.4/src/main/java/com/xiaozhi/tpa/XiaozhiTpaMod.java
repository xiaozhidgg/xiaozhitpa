package com.xiaozhi.tpa;

import com.xiaozhi.tpa.commands.CommandRegister;
import com.xiaozhi.tpa.data.TpaManager;
import com.xiaozhi.tpa.util.SaveBackPosition;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(XiaozhiTpaMod.MODID)
public final class XiaozhiTpaMod {
    public static final String MODID = "xiaozhi_tpa";

    public XiaozhiTpaMod() {
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, XiaozhiTpaMod::register);
        NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, XiaozhiTpaMod::onDeath);
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> TpaManager.clear());
    }

    private static void register(RegisterCommandsEvent event) {
        CommandRegister.registerAll(event.getDispatcher());
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SaveBackPosition.save(player);
    }
}
