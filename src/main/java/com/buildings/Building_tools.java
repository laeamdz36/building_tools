package com.buildings;

import net.fabricmc.api.ModInitializer;
import com.buildings.command.PlatformCMD;
import com.buildings.Skyscrapper.SkyscraperCommand;
import com.buildings.TunnelCaves.BuildTunnel;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Building_tools implements ModInitializer {
	public static final String MOD_ID = "building_tools";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		PlatformCMD.register();
		SkyscraperCommand.register();
		BuildTunnel.register();
		;

	}
}