package be.pxl.qacademy.mobile.factories;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/** Korte unieke id per test (en per run), zodat titels en slugs van teamleden en pipelines nooit botsen. */
public final class RunId {

	private static final AtomicInteger COUNTER = new AtomicInteger();
	private static final String RUN = Long.toString(System.currentTimeMillis() % 1_000_000_000L, 36);

	private RunId() {
	}

	/** Bv. "k3j9a2-0-x7" : run, volgnummer in deze JVM en twee willekeurige tekens. */
	public static String next() {
		return RUN + "-" + COUNTER.getAndIncrement() + "-" + Integer.toString(ThreadLocalRandom.current().nextInt(36 * 36), 36);
	}
}
