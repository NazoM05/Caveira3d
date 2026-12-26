package caveira.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import caveira.model.ConfiguracaoEmail;

public interface ConfiguracaoEmailRepository extends JpaRepository<ConfiguracaoEmail, Long> {
}
