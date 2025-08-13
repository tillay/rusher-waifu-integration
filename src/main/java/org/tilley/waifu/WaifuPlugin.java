package org.tilley.waifu;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.plugin.Plugin;

public class WaifuPlugin extends Plugin {
	
	@Override
	public void onLoad() {
		
        final WaifuHudElement exampleHudElement = new WaifuHudElement();
		RusherHackAPI.getHudManager().registerFeature(exampleHudElement);

	}
	@Override
    public void onUnload() {

    }
}