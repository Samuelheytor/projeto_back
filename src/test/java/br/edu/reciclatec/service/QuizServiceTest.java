package br.edu.reciclatec.service;
import br.edu.reciclatec.repository.TentativaQuizRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
class QuizServiceTest {
 @Test void pontuacaoParcial(){
  var repo=mock(TentativaQuizRepository.class);
  var quiz=new QuizService(repo);
  var r=quiz.corrigir(List.of(1,1,2,0,0,2));
  assertThat(r.acertos()).isEqualTo(4);
  assertThat(r.total()).isEqualTo(6);
  verify(repo).save(argThat(t->t.getAcertos()==4&&t.getTotal()==6));
 }
 @Test void rejeitaRespostasInvalidas(){
  var repo=mock(TentativaQuizRepository.class);
  var quiz=new QuizService(repo);
  assertThatThrownBy(()->quiz.corrigir(List.of(0))).isInstanceOf(IllegalArgumentException.class);
  assertThatThrownBy(()->quiz.corrigir(List.of(1,0,2,1,0,99))).isInstanceOf(IllegalArgumentException.class);
  verifyNoInteractions(repo);
 }
}
