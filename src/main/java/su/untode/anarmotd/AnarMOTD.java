package su.untode.anarmotd;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnarMOTD implements DedicatedServerModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("AnarMOTD");
	public static volatile MotdConfig config;

	private void reloadConfig() {
		config = MotdConfig.load();

		LOGGER.info("Loaded {} MOTD entries", config.motdCount());
	}

	@Override
	public void onInitializeServer() {
		config = MotdConfig.load();

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			reloadConfig();
		});

		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
			if(success) {
				reloadConfig();
			}
		});
	}
}
