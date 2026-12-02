package de.overcooked_industries.util;

public final class StringUtils {
	private StringUtils(){}

	@SuppressWarnings("unused")
    public static String toHexString(int num) {
		return "0x" + Integer.toHexString(num);
	}
}
