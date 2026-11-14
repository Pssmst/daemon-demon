package game;

import java.util.Random;

public class Rand {
	private static final Random random = new Random();

	public static int randInt(int min, int max) { // [min,max]
		return random.nextInt(max - min + 1) + min;
	}
	public static int randInt(int min, int exclude, int max) { // [min,exclude) U (exclude,max]
		int randInt = random.nextInt(max - min) + min;
		return (randInt >= exclude) ? (randInt + 1) : (randInt);
	}
	public static double randDouble(double min, double max) { // [min,max]
		return min + random.nextDouble() * (max - min);
	}
	public static double randDouble(double min, double exclude, double radius, double max) { // [min, low) U (high, max]
		double low = Math.max(min, exclude - radius);
		double high = Math.min(max, exclude + radius);
		double leftLength = low - min;
		double allowed = leftLength + (max - high);
		double offset = random.nextDouble() * allowed;
		return (offset < leftLength) ? (min + offset) : (high + offset - leftLength);
	}
}