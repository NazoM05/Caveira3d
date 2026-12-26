package caveira.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import caveira.model.Filamento;
import caveira.model.Material;

public interface FilamentoRepository extends JpaRepository<Filamento, Long> {

	List<Filamento> findAllByOrderByMaterialAscCorAsc();

	List<Filamento> findAllByMaterialOrderByRestanteGramasDesc(Material material);
}
