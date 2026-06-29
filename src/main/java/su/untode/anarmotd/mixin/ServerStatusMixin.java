package su.untode.anarmotd.mixin;

import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import su.untode.anarmotd.AnarMOTD;

@Mixin(MinecraftServer.class)
public abstract class ServerStatusMixin {
	@Inject(method = "getStatus", at = @At("RETURN"), cancellable = true)
	private void anarmotd$replaceMotd(CallbackInfoReturnable<ServerStatus> cir) {
		if(AnarMOTD.config == null) {
			return;
		}

		var motd = AnarMOTD.config.randomMotd();

		if(motd == null) {
			return;
		}

		var original = cir.getReturnValue();

		if(original == null) {
			return;
		}

		cir.setReturnValue(new ServerStatus(motd, original.players(), original.version(), original.favicon(), original.enforcesSecureChat()));
	}
}
