package br.edu.reciclatec.service;
import br.edu.reciclatec.model.TentativaQuiz;
import br.edu.reciclatec.repository.TentativaQuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class QuizService {
 public record Questao(String enunciado,List<String> alternativas,int correta,String explicacao){}
 public record Resultado(int acertos,int total,List<Boolean> corretas){}
 private static final List<Questao> QUESTOES=List.of(
 new Questao("Onde entregar eletrônicos sem uso?",List.of("Lixo comum","Ponto de coleta autorizado","Terreno vazio"),1,"A logística reversa encaminha os resíduos ao tratamento adequado."),
 new Questao("O que fazer antes de descartar um celular?",List.of("Apagar dados e remover contas","Quebrar a bateria","Deixar os dados no aparelho"),0,"Proteja os dados pessoais e siga as orientações do coletor."),
 new Questao("Qual prática prolonga a vida útil de um eletrônico?",List.of("Trocar a cada lançamento","Descartar se estiver lento","Reparar quando possível"),2,"O reparo reduz a demanda por novos materiais."),
 new Questao("Como lidar com uma bateria danificada?",List.of("Perfurá-la","Consultar orientação específica de descarte","Misturá-la ao lixo comum"),1,"Baterias danificadas podem oferecer risco de incêndio."),
 new Questao("Qual é a finalidade da economia circular?",List.of("Manter materiais em uso pelo maior tempo possível","Aumentar o descarte","Usar recursos apenas uma vez"),0,"Reuso, reparo e reciclagem conservam recursos."),
 new Questao("Antes de ir a um ponto de coleta, é importante:",List.of("Presumir que aceita qualquer resíduo","Deixar o resíduo do lado de fora","Confirmar funcionamento e materiais aceitos"),2,"As condições de atendimento podem mudar.")
 );
 private final TentativaQuizRepository repo;
 public QuizService(TentativaQuizRepository repo){this.repo=repo;}
 public List<Questao> questoes(){return QUESTOES;}
 @Transactional public Resultado corrigir(List<Integer> respostas){
 if(respostas.size()!=QUESTOES.size()||respostas.stream().anyMatch(r->r==null||r<0||r>2))throw new IllegalArgumentException("Responda todas as questões.");
 List<Boolean> corretas=new ArrayList<>();int acertos=0;
 for(int i=0;i<QUESTOES.size();i++){boolean ok=respostas.get(i)==QUESTOES.get(i).correta();corretas.add(ok);if(ok)acertos++;}
 repo.save(new TentativaQuiz(acertos,QUESTOES.size()));return new Resultado(acertos,QUESTOES.size(),List.copyOf(corretas));
 }
}
