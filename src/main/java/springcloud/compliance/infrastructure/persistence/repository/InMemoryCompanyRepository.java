package springcloud.compliance.infrastructure.persistence.repository;

import org.springframework.stereotype.Repository;
import springcloud.compliance.domain.Company;
import springcloud.compliance.domain.CompanyRepository;
import springcloud.compliance.infrastructure.persistence.entity.CompanyEntity;

@Repository
public class InMemoryCompanyRepository implements CompanyRepository {

    private final CompanyEntityRepository repository;

    public InMemoryCompanyRepository(CompanyEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Company company) {
        var entity = CompanyEntity.from(company);
        repository.save(entity);
    }
}
