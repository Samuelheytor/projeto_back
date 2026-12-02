package br.edu.reciclatec.repository;
import br.edu.reciclatec.model.PontoColeta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PontoColetaRepository extends JpaRepository<PontoColeta,Long>{
 List<PontoColeta> findAllByOrderByCidadeAscNomeAsc();
 List<PontoColeta> findByCidadeOrderByNomeAsc(String cidade);
}
