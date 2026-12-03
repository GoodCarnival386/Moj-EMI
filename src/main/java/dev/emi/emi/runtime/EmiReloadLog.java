package dev.emi.emi.runtime;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import com.google.common.collect.Lists;

import net.minecraft.client.Minecraft;

public class EmiReloadLog {
	private static List<String> pendingWarnings = Lists.newArrayList();
	public static List<String> warnings = List.of();
	private static int pendingWarningCount;
	public static int warningCount;

	public static void bake() {
		warnings = pendingWarnings;
		warningCount = pendingWarningCount;
		pendingWarnings = Lists.newArrayList();
		pendingWarningCount = 0;
		if (!warnings.isEmpty()) {
			writeReport(warnings, warningCount);
		}
	}

	public static void warn(String warning) {
		pendingWarnings.add(warning);
		EmiLog.error(warning);
		pendingWarningCount++;
		writeReport(pendingWarnings, pendingWarningCount);
	}

	public static void warn(String warning, Throwable t) {
		pendingWarnings.add(warning);
		EmiLog.error(warning, t);
		pendingWarningCount++;
		writeReport(pendingWarnings, pendingWarningCount);
	}

	private static void writeReport(List<String> reportWarnings, int reportWarningCount) {
		Path report = Minecraft.getInstance().gameDirectory.toPath().resolve("logs").resolve("emi-dev-mode-report.txt");
		try {
			Files.createDirectories(report.getParent());
			String content = "EMI Dev Mode Report\n" + reportWarningCount + " warnings\n\n"
					+ String.join("\n", reportWarnings) + "\n";
			Files.writeString(report, content, StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
		} catch (IOException e) {
			EmiLog.error("Failed to write EMI Dev Mode report", e);
		}
	}

	public static void info(String info) {
		pendingWarnings.add(info);
		EmiLog.info(info);
	}
}
