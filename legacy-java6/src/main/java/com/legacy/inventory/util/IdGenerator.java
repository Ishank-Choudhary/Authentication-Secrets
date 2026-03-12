package com.legacy.inventory.util;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

public class IdGenerator {
    private static final Map<String, Integer> COUNTERS = new HashMap<String, Integer>();

    private IdGenerator() {
    }

    public static synchronized String nextId(String prefix) {
        if (prefix == null || prefix.trim().length() == 0) {
            prefix = "GEN";
        }

        Integer current = COUNTERS.get(prefix);
        if (current == null) {
            current = Integer.valueOf(0);
        }

        int next = current.intValue() + 1;
        COUNTERS.put(prefix, Integer.valueOf(next));

        DecimalFormat fmt = new DecimalFormat("0000");
        return prefix + "-" + fmt.format(next);
    }

    public static synchronized void reset() {
        COUNTERS.clear();
    }
}
