package io.evently.common;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static io.evently.common.Data.*;

class RulesTest {
    @Test void calculatesFeesInPaise() { assertEquals(0,Rules.fee(0));assertEquals(7495,Rules.fee(149900));assertEquals(50,Rules.fee(999));assertEquals(22485,Rules.fee(149900*3L)); }
    @Test void rejectsPastOrReversedDates() {
        String future=iso(Instant.now().plusSeconds(86400));
        assertThrows(ApiException.class,()->Rules.dates("2000-01-01T00:00:00Z",future,"Asia/Kolkata"));
        assertThrows(ApiException.class,()->Rules.dates(future,future,"Asia/Kolkata"));
        assertDoesNotThrow(()->Rules.dates(future,iso(Instant.now().plusSeconds(90000)),"Asia/Kolkata"));
    }
    @Test void rejectsUnknownTimezone() { assertThrows(Exception.class,()->Rules.dates(iso(Instant.now().plusSeconds(86400)),iso(Instant.now().plusSeconds(90000)),"Not/AZone")); }
    @Test void exportsEscapedFormulaSafeCsv() {
        String csv=Rules.csv(List.of(map("name","=HYPERLINK(\"x\")","note","line\n\"two\"")),List.of("name","note"));
        assertTrue(csv.startsWith("\uFEFF\"name\",\"note\""));assertTrue(csv.contains("\"'=HYPERLINK(\"\"x\"\")\""));assertTrue(csv.contains("\"line\n\"\"two\"\"\""));
    }
    @Test void formatsUtcWithConsistentMillisecondPrecision() { assertEquals("2027-01-01T00:00:00.000Z",iso(Instant.parse("2027-01-01T00:00:00Z"))); }
}
