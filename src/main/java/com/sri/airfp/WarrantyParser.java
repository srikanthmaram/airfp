package com.sri.airfp;
public class WarrantyParser {

    public static int parse(String text) {
        if (text == null) return 0;

        text = text.toLowerCase();

        if (text.contains("year")) {
            int years = Character.getNumericValue(text.charAt(0));
            return years * 12;
        }

        if (text.contains("month")) {
            String num = text.replaceAll("\\D+", "");
            return Integer.parseInt(num);
        }

        return 0;
    }
}
