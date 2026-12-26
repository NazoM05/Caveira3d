package caveira.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import caveira.model.Orcamento;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

	List<Orcamento> findAllByOrderByCriadoEmDesc();

	long countByRespondidoFalse();
}
