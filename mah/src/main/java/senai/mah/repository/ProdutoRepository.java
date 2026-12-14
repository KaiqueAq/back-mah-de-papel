package senai.mah.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import senai.mah.entity.Produto;
import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
	Optional<Produto> findByNomeNormalizado(String nomeNormalizado);
	boolean existsByNomeNormalizado(String nomeNormalizado);
	boolean existsByNomeNormalizadoAndIdNot(String nomeNormalizado, Long id);
	List<Produto> findAllByOrderByNomeAsc();
}
