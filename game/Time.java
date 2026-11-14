package game;

public class Time {
    private static long lastNanoTime = System.nanoTime();
    private static double deltaTime = 0.0;
    private static double elapsedAccumulator = 0.0; // Keeps sub-millisecond precision
    
    public static double warp = 1.0; // Can be used to slow down or speed up game speed
    public static long elapsed = 0L; // Elapsed time in milliseconds

    public static void reset() {
        Time.lastNanoTime = System.nanoTime();
        Time.deltaTime = 0.0;
        Time.elapsedAccumulator = 0.0;
        Time.elapsed = 0L;
    }
    public static void update() {
        long now = System.nanoTime();
        Time.deltaTime = Math.min((now - lastNanoTime) / 1000000000.0, 0.1);
        Time.lastNanoTime = now;
        
        // Convert seconds to milliseconds
        Time.elapsedAccumulator += (Time.deltaTime * Time.warp) * 1000.0;
        Time.elapsed = (long) Time.elapsedAccumulator;
    }

    public static double dt() {
        return Time.deltaTime * Time.warp;
    }
}
