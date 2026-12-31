package dev.nolij.toomanyrecipeviewers.plugin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TMRVPluginConfigTest {
	
	private static final String SAMPLE = """
		{
			"allowDefaultAsync": false,
			"defaultDisableDuplicatePlugins": true,
			"typeOverrides": {
				"some_mod:some_plugin": "DISABLED"
			},
			"defaultPhaseOverrides": {
				"registerRecipes": "ASYNC"
			},
			"pluginPhaseOverrides": {
				"other_mod:other_plugin": {
					"registerRecipes": "SYNC_MAIN"
				}
			},
			"blockedEMIPluginModIDs": [ "blocked_mod" ]
		}
		""";
	
	@Test
	void parsesAllOverrides() {
		final var config = TMRVPluginConfig.read(new StringReader(SAMPLE));
		assertNotNull(config);
		assertEquals(Boolean.FALSE, config.allowDefaultAsync);
		assertTrue(config.defaultDisableDuplicatePlugins);
		assertEquals(1, config.typeOverrides.size());
		assertEquals(PluginType.DISABLED, config.typeOverrides.values().iterator().next());
		assertEquals(DispatchStrategy.ASYNC, config.defaultPhaseOverrides.get("registerRecipes"));
		assertEquals(1, config.pluginPhaseOverrides.size());
		assertEquals(DispatchStrategy.SYNC_MAIN, config.pluginPhaseOverrides.values().iterator().next().get("registerRecipes"));
		assertTrue(config.blockedEMIPluginModIDs.contains("blocked_mod"));
	}
	
	@Test
	void roundTripsThroughFile(@TempDir Path dir) {
		final var config = TMRVPluginConfig.read(new StringReader(SAMPLE));
		assertNotNull(config);
		
		final var file = dir.resolve("tmrv_plugins.json5").toFile();
		config.write(file);
		assertFalse(new File(file.getPath() + ".tmp").exists());
		
		final var reloaded = TMRVPluginConfig.readOrCreate(file);
		assertFalse(reloaded.readFailed);
		assertEquals(Boolean.FALSE, reloaded.allowDefaultAsync);
		assertTrue(reloaded.defaultDisableDuplicatePlugins);
		assertEquals(1, reloaded.typeOverrides.size());
		assertEquals(PluginType.DISABLED, reloaded.typeOverrides.values().iterator().next());
		assertEquals(DispatchStrategy.ASYNC, reloaded.defaultPhaseOverrides.get("registerRecipes"));
		assertTrue(reloaded.blockedEMIPluginModIDs.contains("blocked_mod"));
	}
	
	@Test
	void readOrCreateKeepsUnreadableFile(@TempDir Path dir) throws Exception {
		final var file = dir.resolve("tmrv_plugins.json5").toFile();
		assertTrue(file.createNewFile());
		Files.writeString(file.toPath(), "{{{ not valid");
		
		final var config = TMRVPluginConfig.readOrCreate(file);
		assertTrue(config.readFailed);
		assertEquals("{{{ not valid", Files.readString(file.toPath()));
	}
	
	@Test
	void readOrCreateWithoutFileIsFresh(@TempDir Path dir) {
		final var config = TMRVPluginConfig.readOrCreate(dir.resolve("missing.json5").toFile());
		assertFalse(config.readFailed);
		assertNull(config.allowDefaultAsync);
		assertTrue(config.typeOverrides.isEmpty());
		assertTrue(config.defaultPhaseOverrides.isEmpty());
	}
}
