package br.edu.reciclatec.service;
import br.edu.reciclatec.model.PontoColeta;
import br.edu.reciclatec.repository.PontoColetaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
@Service
public class PontoColetaService {
 private final PontoColetaRepository repo;
 public PontoColetaService(PontoColetaRepository repo){this.repo=repo;}
 @Transactional(readOnly=true) public List<PontoColeta> listar(String cidade){return cidade==null||cidade.isBlank()?repo.findAllByOrderByCidadeAscNomeAsc():repo.findByCidadeOrderByNomeAsc(cidade);}
 @Transactional(readOnly=true) public PontoColeta buscar(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Ponto não encontrado"));}
 @Transactional public PontoColeta criar(PontoColeta dados){return repo.save(dados);}
 @Transactional public PontoColeta atualizar(Long id,PontoColeta dados){PontoColeta p=buscar(id);p.setNome(dados.getNome());p.setCidade(dados.getCidade());p.setEndereco(dados.getEndereco());p.setCategoria(dados.getCategoria());p.setObservacao(dados.getObservacao());return repo.save(p);}
 @Transactional public void excluir(Long id){repo.delete(buscar(id));}
}
