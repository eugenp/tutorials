package com.baeldung.springai.agent;

import com.baeldung.springai.agent.Offers.Offer;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.InteractionRequiredException;
import org.springframework.ai.agent.RunIdentification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
class PitchController {

    private final Agent<String, String> sharkTankAgent;

    PitchController(Agent<String, String> sharkTankAgent) {
        this.sharkTankAgent = sharkTankAgent;
    }

    @PostMapping("/pitches")
    ResponseEntity<PitchResponse> pitch(@RequestBody PitchRequest request) {
        String pitchId = UUID.randomUUID().toString();
        try {
            sharkTankAgent.result(request.pitch(), new RunIdentification(pitchId, pitchId));
            throw new IllegalStateException("Expected the workflow to pause for the founder's decision");
        } catch (InteractionRequiredException exception) {
            Offers offers = (Offers) exception.getPayload();
            var response = new PitchResponse(pitchId, offers.offers());
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/pitches/{pitchId}/decision")
    ResponseEntity<DecisionResponse> decide(
        @PathVariable("pitchId") String pitchId,
        @RequestBody FounderDecision decision
    ) {
        String pitchWrapUp = sharkTankAgent
            .resumeResult(new RunIdentification(pitchId, pitchId), decision)
            .output();
        return ResponseEntity.ok(new DecisionResponse(pitchWrapUp));
    }

    record PitchRequest(String pitch) {}

    record PitchResponse(String pitchId, List<Offer> offers) {}

    record DecisionResponse(String pitchWrapUp) {}
}