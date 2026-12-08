package ua.kpi.comsys.collections;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogAnalyzer {
    private static final String OCTET = "(?:25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)";

    private static final Pattern LOG_PATTERN = Pattern.compile(
            "(" + OCTET + "(?:\\." + OCTET + "){3})"
                    + " \\S+ \\S+"
                    + " \\[\\d{2}/[A-Za-z]{3}/\\d{4}:"
                    + "\\d{2}:\\d{2}:\\d{2} [+-]\\d{4}\\]"
                    + " \"[^\"\\r\\n]+\""
                    + " \\d{3} \\d+"
    );


    private String extractIp(String line) {
        if (line == null) {
            return null;
        }

        Matcher matcher = LOG_PATTERN.matcher(line);

        if (matcher.matches()) {
            return matcher.group(1);
        }

        return null;
    }


    public Set<String> getUniqueIps(List<String> logLines) {
        if (logLines == null) {
            throw new IllegalArgumentException(
                    "logLines cannot be null");
        }

        Set<String> uniqueIps = new HashSet<>();

        for (String line : logLines) {
            String ip = extractIp(line);

            if (ip != null) {
                uniqueIps.add(ip);
            }
        }

        return uniqueIps;
    }


    public List<String> getTopIps(List<String> logLines, int topN) {
        if (logLines == null) {
            throw new IllegalArgumentException("logLines cannot be null");
        }

        if (topN <= 0) {
            throw new IllegalArgumentException("topN must be greater than 0");
        }

        Map<String, Integer> counts = new HashMap<>();

        for (String line : logLines) {
            String ip = extractIp(line);

            if (ip != null) {
                int oldCount = counts.getOrDefault(ip, 0);
                counts.put(ip, oldCount + 1);
            }
        }

        List<String> ips = new ArrayList<>(counts.keySet());

        ips.sort((a, b) -> {
            int byCount = Integer.compare(counts.get(b), counts.get(a));

            if (byCount != 0) {
                return byCount;
            }

            // Однаково -Ю порівнюємо IP як рядки
            return a.compareTo(b);
        });

        int resultSize = Math.min(topN, ips.size());
        return new ArrayList<>(ips.subList(0, resultSize));
    }
}

