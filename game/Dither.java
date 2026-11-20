package game;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Dither {
	public static BufferedImage toPalette(BufferedImage src, Color[] palette) {
		int width = src.getWidth();
		int height = src.getHeight();
		int count = palette.length;

		int[] paletteR = new int[count];
		int[] paletteG = new int[count];
		int[] paletteB = new int[count];
		
		int x;
		int y;
		int index;
		int index2;

		float clampedR;
		float clampedG;
		float clampedB;

		int best;
		float bestDistance;
		float distanceR;
		float distanceG;
		float distanceB;
		float distance;

		float errorR;
		float errorG;
		float errorB;

		int[] output = new int[width * height];

		for (index = 0; index < count; index++) {
			paletteR[index] = palette[index].getRed();
			paletteG[index] = palette[index].getGreen();
			paletteB[index] = palette[index].getBlue();
		}

		// Working copy as floats, so error isn't rounded away as it spreads
		int[] pixels = src.getRGB(0, 0, width, height, null, 0, width);
		float[] r = new float[width * height];
		float[] g = new float[width * height];
		float[] b = new float[width * height];
		for (index = 0; index < pixels.length; index++) {
			r[index] = (pixels[index] >> 16) & 0xFF;
			g[index] = (pixels[index] >> 8) & 0xFF;
			b[index] = pixels[index] & 0xFF;
		}

		for (y = 0; y < height; y++) {
			for (x = 0; x < width; x++) {
				index2 = y * width + x;

				// Clamp, because accumulated error can push a channel outside 0-255
				clampedR = Math.max(0f, Math.min(255f, r[index2]));
				clampedG = Math.max(0f, Math.min(255f, g[index2]));
				clampedB = Math.max(0f, Math.min(255f, b[index2]));

				// Nearest palette color (green weighted most)
				best = 0;
				bestDistance = Float.MAX_VALUE;
				
				for (index = 0; index < count; index++) {
					distanceR = clampedR - paletteR[index];
					distanceG = clampedG - paletteG[index];
					distanceB = clampedB - paletteB[index];
					distance = (2 * distanceR * distanceR) + (4 * distanceG * distanceG) + (3 * distanceB * distanceB);
					
					if (distance < bestDistance) {
						bestDistance = distance;
						best = index;
					}
				}
				output[index2] = palette[best].getRGB();

				errorR = clampedR - paletteR[best];
				errorG = clampedG - paletteG[best];
				errorB = clampedB - paletteB[best];

				if (x + 1 < width) {
					r[index2+1] += errorR * 7 / 16f;
					g[index2+1] += errorG * 7 / 16f;
					b[index2+1] += errorB * 7 / 16f;
				}
				if (y + 1 < height) {
					if (x > 0) {
						r[index2+width-1] += errorR * 3 / 16f;
						g[index2+width-1] += errorG * 3 / 16f;
						b[index2+width-1] += errorB * 3 / 16f;
					}
					r[index2+width] += errorR * 5 / 16f;
					g[index2+width] += errorG * 5 / 16f;
					b[index2+width] += errorB * 5 / 16f;
					if (x + 1 < width) {
						r[index2+width+1] += errorR * 1 / 16f;
						g[index2+width+1] += errorG * 1 / 16f;
						b[index2+width+1] += errorB * 1 / 16f;
					}
				}
			}
		}

		BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		result.setRGB(0, 0, width, height, output, 0, width);
		return result;
	}
}