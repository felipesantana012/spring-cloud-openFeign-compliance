package springcloud.compliance.infrastructure.persistence.event;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.stereotype.Component;
import springcloud.compliance.application.AnalyzeCompanyRiskUseCase;
import springcloud.compliance.infrastructure.persistence.entity.CompanyEntity;

@Slf4j
@Component
@RepositoryEventHandler
public class CompanyEventHandler {

    private final AnalyzeCompanyRiskUseCase analyzeCompanyRiskUseCase;

    public CompanyEventHandler(AnalyzeCompanyRiskUseCase analyzeCompanyRiskUseCase) {
        this.analyzeCompanyRiskUseCase = analyzeCompanyRiskUseCase;
    }

    @HandleAfterCreate
    public void handleAfterCreateEvent(CompanyEntity entity) {
        log.info("Handle after create event for company entity: {}", entity);
        this.analyzeCompanyRiskUseCase.execute(entity.toDomain());
    }
}
