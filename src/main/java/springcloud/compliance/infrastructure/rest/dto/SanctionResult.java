package springcloud.compliance.infrastructure.rest.dto;

import springcloud.compliance.domain.CompliceScreening;

import java.util.List;

public record SanctionResult(List<SanctionMatch> matches) {

    public record SanctionMatch(String entity, String list, String reason, Double confidenceScore) {
    }

    public List<CompliceScreening.SanctionIdentity> toDomain() {
        if (matches()==null)return List.of();

        return matches.stream()
                .map(match -> new CompliceScreening.SanctionIdentity(
                        match.entity(),
                        match.list(),
                        match.reason(),
                        match.confidenceScore() != null ? match.confidenceScore() : 0.0
                ))
                .toList();
    }
}
