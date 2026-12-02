package br.edu.reciclatec.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
@Entity @Table(name="tentativa_quiz")
public class TentativaQuiz {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private int acertos;
 @Column(nullable=false) private int total;
 @Column(name="realizada_em",nullable=false) private OffsetDateTime realizadaEm;
 protected TentativaQuiz(){}
 public TentativaQuiz(int acertos,int total){this.acertos=acertos;this.total=total;this.realizadaEm=OffsetDateTime.now();}
 public Long getId(){return id;} public int getAcertos(){return acertos;} public int getTotal(){return total;} public OffsetDateTime getRealizadaEm(){return realizadaEm;}
}
