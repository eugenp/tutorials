package com.baeldung.springai.agent;

import com.baeldung.springai.agent.Offers.Offer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".*")
class SharkTankLiveTest {

    private static final String SMART_HELMET_PITCH = """
        I'm Sam, and I built SafeRide, a smart helmet that detects crashes
        and alerts the nearest ambulance with the rider's location.
        We've sold 5,000 helmets in six months.
        I'm asking for $200,000 for 10% of my company.
        """;

    @Autowired
    private PitchController pitchController;

    @Test
    void whenFounderPitches_thenEverySharkResponds() {
        var response = pitchController
            .pitch(new PitchController.PitchRequest(SMART_HELMET_PITCH))
            .getBody();

        assertThat(response.pitchId())
            .isNotBlank();
        assertThat(response.offers())
            .hasSize(3)
            .extracting(Offer::sharkName)
            .containsExactlyInAnyOrder("Bruce", "Diana", "Tony");
    }

    @Test
    void whenPitchIsTerrible_thenNoSharkIsInterested() {
        var request = new PitchController.PitchRequest("""
            I'm Max, and I built IsItRaining, an app that tells you if it's raining
            by asking you to look out of the window. We have zero users.
            I'm asking for $1,000,000 for 1% of my company.
            """);

        var response = pitchController
            .pitch(request)
            .getBody();

        assertThat(response.offers())
            .hasSize(3)
            .noneMatch(Offer::interested);
    }

    @Test
    void whenFounderAcceptsAnOffer_thenEpisodeWrapsUpWithTheDeal() {
        var pitchResponse = pitchController
            .pitch(new PitchController.PitchRequest(SMART_HELMET_PITCH))
            .getBody();

        String interestedShark = pitchResponse.offers()
            .stream()
            .filter(Offer::interested)
            .map(Offer::sharkName)
            .findFirst()
            .orElseThrow();

        var decision = new FounderDecision("I accept the offer from " + interestedShark);
        var decisionResponse = pitchController
            .decide(pitchResponse.pitchId(), decision)
            .getBody();

        assertThat(decisionResponse.episodeWrapUp())
            .isNotBlank()
            .contains(interestedShark);
    }

    @Test
    void whenFounderWalksAway_thenEpisodeWrapsUpWithoutADeal() {
        var pitchResponse = pitchController
            .pitch(new PitchController.PitchRequest(SMART_HELMET_PITCH))
            .getBody();

        var decision = new FounderDecision("I refuse all deals.");
        var decisionResponse = pitchController
            .decide(pitchResponse.pitchId(), decision)
            .getBody();

        assertThat(decisionResponse.episodeWrapUp())
            .isNotBlank();
    }
}