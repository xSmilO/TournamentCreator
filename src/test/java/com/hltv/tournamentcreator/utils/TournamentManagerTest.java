package com.hltv.tournamentcreator.utils;

import com.hltv.tournamentcreator.models.MapResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TournamentManagerTest {
    @Test
    void rejectsTournamentWithMoreThan256Teams() {
        assertThrows(IllegalArgumentException.class,
                () -> CreatorValidation.teamLimit("257"));
    }

    @Test
    void teamWithByeAdvancesToFinal() {
        UUID firstTeam = UUID.randomUUID();
        var bracket = SingleElimination.generate(
                List.of(firstTeam, UUID.randomUUID(), UUID.randomUUID()));

        var bye = bracket.stream()
                .filter(match -> firstTeam.equals(match.winnerId()))
                .findFirst().orElseThrow();
        var finalMatch = bracket.stream()
                .filter(match -> match.matchId().equals(bye.nextMatchId()))
                .findFirst().orElseThrow();

        assertEquals("Final", finalMatch.round());
        assertEquals(firstTeam, finalMatch.team1Id());
        assertEquals(1, bye.nextSlot());
    }

    @Test
    void twoMapWinsCompleteBestOfThree() {
        UUID firstTeam = UUID.randomUUID();
        UUID secondTeam = UUID.randomUUID();
        var maps = List.of(
                new MapResult(UUID.randomUUID(), "Mirage", 1, 13, 8, "Completed"),
                new MapResult(UUID.randomUUID(), "Nuke", 2, 13, 11, "Completed"));

        var result = MatchResults.evaluate("Bo3", firstTeam, secondTeam, maps);

        assertEquals("Completed", result.status());
        assertEquals(firstTeam, result.winnerId());
        assertEquals(2, result.team1Maps());
        assertEquals(0, result.team2Maps());
    }
}
