package springcloud.compliance.infrastructure.rest.dto;



import springcloud.compliance.domain.CompliceScreening;

import java.util.List;

public record AmlResult(int riskScore, List<String> flags, Pep pep) {

    public record Pep(boolean isPep, List<PepOccurrence> occurrences) {
        public record PepOccurrence(String personName, String position) {
        }
    }

    public CompliceScreening.AmlProfile toDomain() {
        List<CompliceScreening.AmlProfile.PoliticalExposure> exposures = pep().occurrences().stream()
                .map(occ -> new CompliceScreening.AmlProfile.PoliticalExposure(
                        occ.personName(),
                        occ.position()
                ))
                .toList();
        return new CompliceScreening.AmlProfile(riskScore(), flags() != null ? flags() : List.of(), pep().isPep(), exposures);
    }
}
