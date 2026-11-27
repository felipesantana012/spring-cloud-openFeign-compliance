package springcloud.compliance.application;

import org.springframework.stereotype.Service;
import springcloud.compliance.domain.Company;
import springcloud.compliance.domain.CompanyRepository;
import springcloud.compliance.domain.CompliancePolicy;
import springcloud.compliance.domain.CompliceScreening;
import springcloud.compliance.infrastructure.rest.client.AntiMoneyLaunderingClient;
import springcloud.compliance.infrastructure.rest.client.SanctionClient;

@Service
public class AnalyzeCompanyRiskUseCase {

    private final SanctionClient sanctionClient;
    private final AntiMoneyLaunderingClient antiMoneyLaunderingClient;
    private final CompanyRepository companyRepository;

    public AnalyzeCompanyRiskUseCase(SanctionClient sanctionClient, AntiMoneyLaunderingClient antiMoneyLaunderingClient, CompanyRepository companyRepository) {
        this.sanctionClient = sanctionClient;
        this.antiMoneyLaunderingClient = antiMoneyLaunderingClient;
        this.companyRepository = companyRepository;
    }

    public void execute(Company company){
        var sanctions = sanctionClient.getCompanyRisk(company.getRegistrationNumber()).toDomain();
        var amlProfile = antiMoneyLaunderingClient.screening(company.getRegistrationNumber()).toDomain();

        var screening = new CompliceScreening(sanctions, amlProfile);
        var riskAssessment = CompliancePolicy.evaluate(screening);

        company.applyRiskAssessment(riskAssessment);
        companyRepository.save(company);
    }
}
