package com.example.websupport;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TableQueryTest {

    @Test
    void aSearchIsTakenLiterally() {
        assertThat(TableQuery.contains(" 50%_a ")).isEqualTo("%50\\%\\_a%");
        assertThat(TableQuery.contains(" ")).isNull();
        assertThat(TableQuery.id("#12")).isEqualTo(12);
        assertThat(TableQuery.id("Asha")).isEqualTo(-1);
        assertThat(TableQuery.id("")).isNull();
    }

    @Test
    void aSpreadsheetNeverRunsWhatPeopleTyped() {
        assertThat(Csv.cell("=1+1")).isEqualTo("'=1+1");
        assertThat(Csv.cell(-5L)).isEqualTo("-5");
        assertThat(Csv.cell("a \"b\", c")).isEqualTo("\"a \"\"b\"\", c\"");
        assertThat(Csv.cell(null)).isEmpty();
    }

    @Test
    void masksKeepTheEnd() {
        assertThat(Masks.mask("+919876543210")).isEqualTo("•••••••••3210");
        assertThat(Masks.mask("ab")).isEqualTo("•b");
    }

    private static boolean recent(Instant at) {
        Jwt jwt = Jwt.withTokenValue("x").header("alg", "none").subject("1").claim("roles", List.of()).claim("permissions", List.of())
                .claim(ResourceServerAutoConfiguration.SECOND_FACTOR_AT, at.getEpochSecond()).build();
        return Caller.of(ResourceServerAutoConfiguration.converter().convert(jwt)).has(ResourceServerAutoConfiguration.SECOND_FACTOR);
    }

    @Test
    void aSecondFactorCountsForTenMinutes() {
        assertThat(recent(Instant.now().minusSeconds(590))).isTrue();
        assertThat(recent(Instant.now().minusSeconds(610))).isFalse();
    }
}
