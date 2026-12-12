package com.xiaozhi.tpa;

import com.xiaozhi.tpa.commands.CommandRegister;
import com.xiaozhi.tpa.data.PlayerData;
import com.xiaozhi.tpa.util.SaveBackPosition;
import com.xiaozhi.tpa.data.TpaManager;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class XiaozhiTpaMod implements ModInitializer {
    public static final String MODID = "xiaozhi_tpa";

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(PlayerData::load);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            TpaManager.clear();
            PlayerData.get().saveLater();
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) SaveBackPosition.save(player);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                CommandRegister.registerAll(dispatcher));
    }
}
