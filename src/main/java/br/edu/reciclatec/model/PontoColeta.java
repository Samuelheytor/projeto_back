package br.edu.reciclatec.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
@Entity @Table(name="ponto_coleta")
public class PontoColeta {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Size(max=160) @Column(nullable=false,length=160) private String nome;
 @NotBlank @Pattern(regexp="Cuiabá|Várzea Grande",message="Selecione uma cidade válida") @Column(nullable=false,length=40) private String cidade;
 @NotBlank @Size(max=250) @Column(nullable=false,length=250) private String endereco;
 @NotBlank @Size(max=120) @Column(nullable=false,length=120) private String categoria;
 @NotBlank @Size(max=1000) @Column(nullable=false,length=1000) private String observacao;
 public Long getId(){return id;} public String getNome(){return nome;} public void setNome(String v){nome=v;}
 public String getCidade(){return cidade;} public void setCidade(String v){cidade=v;}
 public String getEndereco(){return endereco;} public void setEndereco(String v){endereco=v;}
 public String getCategoria(){return categoria;} public void setCategoria(String v){categoria=v;}
 public String getObservacao(){return observacao;} public void setObservacao(String v){observacao=v;}
}
