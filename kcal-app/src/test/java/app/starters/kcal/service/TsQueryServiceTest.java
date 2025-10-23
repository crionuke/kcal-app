package app.starters.kcal.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class TsQueryServiceTest {

    @Inject
    TsQueryService tsQueryService;

    @Test
    void buildTsQueryTest() {
        assertEquals("", tsQueryService.buildTsQuery(null));
        assertEquals("", tsQueryService.buildTsQuery("   "));
        assertEquals("", tsQueryService.buildTsQuery(""));
        assertEquals("apple:*", tsQueryService.buildTsQuery("apple"));
        assertEquals("red:* & apple:* & juice:*", tsQueryService.buildTsQuery("red apple juice"));
        assertEquals("apple:* & banana:*", tsQueryService.buildTsQuery("APPLE Banana"));
        assertEquals("apple:* & banana:* & cherry:*", tsQueryService.buildTsQuery("apple! @banana# $cherry%"));
        assertEquals("apple:* & banana:* & cherry:*", tsQueryService.buildTsQuery("apple    banana     cherry"));
        assertEquals("apple:* & banana:*", tsQueryService.buildTsQuery("a apple b banana"));
        assertEquals("café:*", tsQueryService.buildTsQuery("café"));
        assertEquals("яблоко:* & банан:*", tsQueryService.buildTsQuery("яблоко банан"));
        assertEquals("file:*", tsQueryService.buildTsQuery("ﬁle"));
        assertEquals("apple123:* & banana456:*", tsQueryService.buildTsQuery("apple123 banana456"));
        assertEquals("product:* & 123:* & test:*", tsQueryService.buildTsQuery("product 123 test"));
        assertEquals("apple:* & banana:* & cherry:*", tsQueryService.buildTsQuery("apple\tbanana\ncherry"));
        assertEquals("fresh:* & red:* & apple:* & 2024:* & organic:*",
                tsQueryService.buildTsQuery("Fresh! Red-Apple @2024 #Organic"));
        assertEquals("", tsQueryService.buildTsQuery("!@#$%^&*()"));
        assertEquals("", tsQueryService.buildTsQuery("a b c d e"));
        assertEquals("apple:* & banana:*", tsQueryService.buildTsQuery("  apple banana  "));
    }
}
