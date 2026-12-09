package be.pxl.qacademy.mobile.support;

import java.util.Map;

/**
 * Netwerk van het toestel aan/uit via de UiAutomator2-driver ("mobile: setConnectivity").
 * Wifi én mobiele data: met enkel wifi uit blijft de emulator online.
 */
public final class Network {

	private Network() {
	}

	public static void offline() {
		set(false, false, false);
	}

	/** Ook vliegtuigmodus uit: de emulator startte bij ons de eerste keer in vliegtuigmodus. */
	public static void online() {
		set(true, true, false);
	}

	private static void set(boolean wifi, boolean data, boolean airplaneMode) {
		DriverFactory.driver().executeScript("mobile: setConnectivity",
				Map.of("wifi", wifi, "data", data, "airplaneMode", airplaneMode));
	}
}
