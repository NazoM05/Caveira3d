package caveira.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import caveira.model.CarrinhoSalvo;

public interface CarrinhoSalvoRepository extends JpaRepository<CarrinhoSalvo, Long> {
}
