package game;

public class Time {
	private static long lastNanoTime;
	private static double deltaTime;
	private static double elapsedAccumulator; // Keeps sub-millisecond precision
	
	public static double warp; // Can be used to slow down or speed up game speed
	public static long elapsed; // Elapsed time in milliseconds
	public static double colorOscillator;
	public static double colorOscillatorOffset;

	public static void reset() {
		Time.lastNanoTime = System.nanoTime();
		Time.deltaTime = 0.0;
		Time.elapsedAccumulator = 0.0;

		Time.warp = 1.0;
		Time.elapsed = 0L;
		Time.colorOscillator = 0.0;
		Time.colorOscillatorOffset = 0.0;
	}

	public static void update() {
		if (OS.isPaused) return;

		long now = System.nanoTime();
		Time.deltaTime = Math.min((now - lastNanoTime) / 1000000000.0, 0.1);
		Time.lastNanoTime = now;

		// Convert seconds to milliseconds
		Time.elapsedAccumulator += (Time.deltaTime * Time.warp) * 1000.0;
		Time.elapsed = (long) Time.elapsedAccumulator;

		double seconds = (Time.elapsedAccumulator / 1000.0) - Time.colorOscillatorOffset;
		Time.colorOscillator = (Math.cos(seconds * 1.5 * Math.PI) + 1.0) * 0.5;
	}

	public static void resetColorOscillator() {
		Time.colorOscillatorOffset = Time.elapsedAccumulator / 1000.0;
		Time.colorOscillator = 1.0; // Immediately 1.0 before the next Time.update()
	}
	public static boolean trackHover(boolean wasHovered, boolean isHovered) {
		if (isHovered && !wasHovered) {
			Time.resetColorOscillator();
		}
		return isHovered;
	}

	public static double dt() {
		return Time.deltaTime * Time.warp;
	}
}