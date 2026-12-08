package ua.kpi.comsys.collections;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LogAnalyzerTest {

    private final LogAnalyzer analyzer = new LogAnalyzer();

    private String log(String ip) {
        return ip + " ident alice [01/May/2025:07:20:10 +0000] "
                + "\"GET /index.html HTTP/1.1\" 200 9481";
    }

    @Test
    void returnsUniqueIpsAndIgnoresInvalidLines() {
        List<String> logs = List.of(
                log("10.0.0.1"),
                log("10.0.0.1"),
                "10.0.0.3 broken record",
                log("10.0.0.2")
        );

        assertEquals(
                Set.of("10.0.0.1", "10.0.0.2"),
                analyzer.getUniqueIps(logs)
        );
    }

    @Test
    void returnsMostFrequentIpsInOrder() {
        List<String> logs = List.of(
                log("10.0.0.2"),
                log("10.0.0.3"),
                log("10.0.0.10"),
                "10.0.0.4 broken record",
                log("10.0.0.2")
        );

        // При однаковій частоті .10 іде перед .3
        assertEquals(
                List.of("10.0.0.2", "10.0.0.10"),
                analyzer.getTopIps(logs, 2)
        );

        assertEquals(
                List.of("10.0.0.2", "10.0.0.10", "10.0.0.3"),
                analyzer.getTopIps(logs, 10)
        );
    }

    @Test
    void returnsEmptyResultsForEmptyLogs() {
        assertEquals(Set.of(), analyzer.getUniqueIps(List.of()));
        assertEquals(List.of(), analyzer.getTopIps(List.of(), 2));
    }

    @Test
    void rejectsNullLogLines() {
        IllegalArgumentException uniqueException = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.getUniqueIps(null)
        );
        assertEquals("logLines cannot be null", uniqueException.getMessage());

        IllegalArgumentException topException = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.getTopIps(null, 2)
        );
        assertEquals("logLines cannot be null", topException.getMessage());
    }

    @Test
    void rejectsNonPositiveTopN() {
        for (int topN : List.of(0, -1)) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> analyzer.getTopIps(List.of(), topN)
            );
            assertEquals("topN must be greater than 0", exception.getMessage());
        }
    }
}