package com.votenow.voting;

import com.votenow.config.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/votes")
@Tag(name = "Public / Voting", description = "Public campaign browsing, entries, voting, and leaderboard")
public class VoteController {

    private final VotingService votingService;

    public VoteController(VotingService votingService) {
        this.votingService = votingService;
    }

    @PostMapping
    @Operation(summary = "Cast an immutable vote for a published entry (once per user per entry)")
    public ResponseEntity<VotingDtos.VoteResponse> castVote(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestBody VotingDtos.CastVoteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(votingService.castVote(principal, request));
    }

    @GetMapping("/me")
    @Operation(summary = "List votes cast by the current authenticated voter")
    public ResponseEntity<List<VotingDtos.VoteResponse>> myVotes(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(required = false) UUID campaignId
    ) {
        return ResponseEntity.ok(votingService.listMyVotes(principal, campaignId));
    }
}
