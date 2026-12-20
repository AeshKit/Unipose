package aesh.kai;

import net.fabricmc.api.ModInitializer;

public class UniposeFabric implements ModInitializer {

	@Override
	public void onInitialize() {
		Unipose.init();
	}
}