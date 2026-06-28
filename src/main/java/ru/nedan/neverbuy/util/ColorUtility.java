package ru.nedan.neverbuy.util;

import java.awt.*;

public class ColorUtility {

	public static Color injectAlpha(Color color, int alpha) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}

	public static Color injectAlpha(Color color, float alpha) {
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(alpha * 255.0f));
	}

	public static Color injectAlpha(Color color, float alpha1, float alpha2) {
		float combinedAlpha = alpha1 * alpha2;
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)(combinedAlpha * 255.0f));
	}
	
	public static Color getColor(int color) {
		int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
		return new Color(r, g, b, a);
	}

	public static int rgba(int r, int g, int b, int a) {
		r = Math.clamp(r, 0, 255);
		g = Math.clamp(g, 0, 255);
		b = Math.clamp(b, 0, 255);
		a = Math.clamp(a, 0, 255);

		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static Color rgba(int color) {
		int alpha = (color >> 24) & 0xFF;
		int red = (color >> 16) & 0xFF;
		int green = (color >> 8) & 0xFF;
		int blue = color & 0xFF;

		return new Color(red, green, blue, alpha);
	}

	public static float[] rgbaF(final int color) {
		return new float[] {
				(color >> 16 & 0xFF) / 255f,
				(color >> 8 & 0xFF) / 255f,
				(color & 0xFF) / 255f,
				(color >> 24 & 0xFF) / 255f
		};
	}
	
	public static float[] getColorComps(Color color) {
		return new float[] {color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f};
	}

	public static float[] getColorComps(int c) {
		Color color = getColor(c);

		return new float[] {color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f};
	}

	public static float[] comps(int color) {
		float alpha = ((color >> 24) & 0xFF) / 255.0f;
		float red = ((color >> 16) & 0xFF) / 255.0f;
		float green = ((color >> 8) & 0xFF) / 255.0f;
		float blue = (color & 0xFF) / 255.0f;

		return new float[]{red, green, blue, alpha};
	}

	public static int gradient(int speed, int index, Color... colors) {
		int angle = (int) ((System.currentTimeMillis() / speed + index) % 360);
		angle = (angle > 180 ? 360 - angle : angle) + 180;
		int colorIndex = (int) (angle / 360f * colors.length);
		if (colorIndex == colors.length) {
			colorIndex--;
		}
		int color1 = colors[colorIndex].getRGB();
		int color2 = colors[colorIndex == colors.length - 1 ? 0 : colorIndex + 1].getRGB();
		return interpolateColor(color1, color2, angle / 360f * colors.length - colorIndex);
	}

	public Color lerpColor(Color start, Color end, float t) {
		int r = (int)(start.getRed() + t * (end.getRed() - start.getRed()));
		int g = (int)(start.getGreen() + t * (end.getGreen() - start.getGreen()));
		int b = (int)(start.getBlue() + t * (end.getBlue() - start.getBlue()));
		int a = (int)(start.getAlpha() + t * (end.getAlpha() - start.getAlpha()));

		return new Color(r, g, b, a);
	}

	public static int interpolateColor(int color1, int color2, float amount) {
		amount = Math.clamp(amount, 0, 1);

		int red1 = getRed(color1);
		int green1 = getGreen(color1);
		int blue1 = getBlue(color1);
		int alpha1 = getAlpha(color1);

		int red2 = getRed(color2);
		int green2 = getGreen(color2);
		int blue2 = getBlue(color2);
		int alpha2 = getAlpha(color2);

		int interpolatedRed = interpolateInt(red1, red2, amount);
		int interpolatedGreen = interpolateInt(green1, green2, amount);
		int interpolatedBlue = interpolateInt(blue1, blue2, amount);
		int interpolatedAlpha = interpolateInt(alpha1, alpha2, amount);

		return (interpolatedAlpha << 24) | (interpolatedRed << 16) | (interpolatedGreen << 8) | interpolatedBlue;
	}

	private static int getRed(final int hex) {
		return hex >> 16 & 255;
	}

	private static int getGreen(final int hex) {
		return hex >> 8 & 255;
	}

	private static int getBlue(final int hex) {
		return hex & 255;
	}

	private static int getAlpha(final int hex) {
		return hex >> 24 & 255;
	}

	private static Double interpolate(double oldValue, double newValue, double interpolationValue) {
		return (oldValue + (newValue - oldValue) * interpolationValue);
	}

	private static int interpolateInt(int oldValue, int newValue, double interpolationValue) {
		return interpolate(oldValue, newValue, (float) interpolationValue).intValue();
	}
}