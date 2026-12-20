package aesh.kai.fabric;

import aesh.kai.Unipose;
import net.fabricmc.api.ModInitializer;

public class UniposeFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Unipose.init();
	}
}