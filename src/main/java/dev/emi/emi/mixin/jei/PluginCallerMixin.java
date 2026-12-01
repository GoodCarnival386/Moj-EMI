package dev.emi.emi.mixin.jei;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.google.common.collect.Sets;

import dev.emi.emi.EmiPort;
import dev.emi.emi.jemi.JemiUtil;
import mezz.jei.api.IModPlugin;
import mezz.jei.library.load.PluginCaller;
import net.minecraft.resources.ResourceLocation;

@Pseudo
@Mixin(value = PluginCaller.class, remap = false)
public class PluginCallerMixin {
	@Unique
	private static final Set<ResourceLocation> SKIPPED = Sets.newHashSet(
		EmiPort.id("jei", "minecraft")
	);
	@Unique
	private static final Set<String> SKIPPED_MODS = JemiUtil.getHandledMods();
	
	@Redirect(at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"),
		method = "callOnPlugins(Ljava/lang/String;Ljava/util/List;Ljava/util/function/Consumer;)V", remap = false)
	private static void callOnPlugins(Consumer<IModPlugin> target, Object value, String title, List<IModPlugin> plugins, Consumer<IModPlugin> func) {
		IModPlugin plugin = (IModPlugin) value;
		ResourceLocation uid = plugin.getPluginUid();
		if (SKIPPED.contains(uid)) {
			switch (title) {
				case "Registering categories" -> {}
				case "Registering ingredients" -> {}
				case "Registering vanilla category extensions" -> {}
				case "Sending Runtime" -> {}
				case "Sending Runtime Unavailable" -> {}
				default -> { return; }
			}
		} else if (uid != null) {
			String namespace = uid.getNamespace();
			// Other JEI plugins can use these types even when EMI owns the provider's recipes.
			if (SKIPPED_MODS.contains(namespace) && !namespace.equals("jei") && !namespace.equals("emi")
					&& !title.equals("Registering ingredients") && !title.equals("Registering item subtypes")
					&& !title.equals("Registering fluid subtypes")) {
				return;
			}
		}
		target.accept(plugin);
	}
}
