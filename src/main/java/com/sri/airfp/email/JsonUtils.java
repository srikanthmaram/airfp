package com.sri.airfp.email;


import org.apache.commons.lang3.StringUtils;

public class JsonUtils {

    // Very small sanitizer: remove triple backticks, markdown fences, leading assistant commentary
    public static String cleanAndEnsureJsonObjectOrArray(String raw) {
        if (raw == null) return "{}";
        String s = raw.trim();

        // remove code fences
        if (s.startsWith("```") && s.endsWith("```")) {
            s = s.substring(3, s.length() - 3).trim();
        }

        // remove leading text before first { or [
        int idxObj = s.indexOf('{');
        int idxArr = s.indexOf('[');
        int start = -1;
        if (idxObj >= 0 && (idxArr < 0 || idxObj < idxArr)) start = idxObj;
        else start = idxArr;
        if (start > 0) s = s.substring(start).trim();

        // basic cleanup trailing commas (naive)
        s = s.replaceAll(",\\s*}", "}");
        s = s.replaceAll(",\\s*]", "]");

        // if still not start with { or [, wrap in object
        if (!s.startsWith("{") && !s.startsWith("[")) {
            // try to find first JSON-like char
            int st = Math.min(
                    s.indexOf('{') > 0 ? s.indexOf('{') : Integer.MAX_VALUE,
                    s.indexOf('[') > 0 ? s.indexOf('[') : Integer.MAX_VALUE
            );
            if (st != Integer.MAX_VALUE) s = s.substring(st);
            else s = "{}";
        }

        return s;
    }
}

