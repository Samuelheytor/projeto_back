# ReciclaTec — portal de sustentabilidade

Projeto escolar de Programação Web Back-End. Portal educacional sobre o ciclo de vida dos eletrônicos, reciclagem e descarte responsável, com diretório de coleta em Cuiabá e Várzea Grande e quiz de aprendizagem.

## Funcionalidades

- 15 páginas de conteúdo com a identidade visual original, menu responsivo e fotografias creditadas.
- Diretório de oito locais/opções de descarte oriundos da interface original, consulta por cidade e aviso para confirmar atendimento. A situação atual dos locais não foi verificada.
- Administração autenticada de pontos: cadastro, consulta, edição e exclusão (CRUD).
- Quiz de seis questões, correção e persistência do resultado anônimo no servidor.
- Validação de dados, proteção CSRF e autorização por perfil ADMIN.
- Banco H2 persistente em arquivo, inicializado por SQL sem recriar registros excluídos.
- Testes automatizados e workflow de integração contínua.

## Tecnologias

Java 17, Maven, Spring Boot 3.5.8, Spring MVC, Thymeleaf, Spring Data JPA/Hibernate, H2, Jakarta Validation, Spring Security, JUnit 5 e MockMvc.

## Executar

Pré-requisitos: Java JDK 17 (ou 21), Maven 3.9+ e Git. No terminal:

```bash
git clone https://github.com/Samuelheytor/projeto_back.git
cd projeto_back
mvn clean spring-boot:run
```

Abra http://localhost:8080. O endereço está limitado à interface local. O Maven extrai e adapta o ZIP original durante a fase generate-resources; não descompacte manualmente nem remova o ZIP do repositório.

Área administrativa: http://localhost:8080/admin/pontos. Usuário: admin. Sem senha definida por variável de ambiente, consulte a senha aleatória gerada pelo Spring Security no log de inicialização. Para definir uma senha própria apenas na sessão local:

PowerShell: `$env:SPRING_SECURITY_USER_PASSWORD = Read-Host "Senha do administrador"`

Bash: `read -rs -p "Senha do administrador: " SPRING_SECURITY_USER_PASSWORD; export SPRING_SECURITY_USER_PASSWORD; echo`

Em seguida execute o Maven. Nunca inclua senhas reais nos commits. Os dados ficam em data/ (ignorado pelo Git).

## Compilar e testar

```bash
mvn clean verify
java -jar target/reciclatec-1.0.0.jar
```

A aba [Actions](https://github.com/Samuelheytor/projeto_back/actions) contém o workflow CI ReciclaTec; quando executado com sucesso, disponibiliza o JAR e relatórios dos testes. O status deve ser verificado antes da entrega. Não foram declarados resultados que não tenham sido efetivamente observados.

## Documentação do barema

- [Requisitos e concepção](docs/01-requisitos.md)
- [Modelagem de dados e DER](docs/02-modelagem-dados.md)
- [Arquitetura MVC e classes](docs/03-arquitetura.md)
- [Casos de uso](docs/04-casos-de-uso.md)
- [Plano de testes](docs/05-testes.md)
- [Relatório de acompanhamento e matriz](docs/06-barema.md)
- [Roteiro de apresentação](docs/07-apresentacao.md)
- [Créditos originais](Semana_15_24-11-2026.zip) (README interno, também disponibilizado pelo servidor em /creditos-interface.md).

A interface original permanece preservada no ZIP; os arquivos gerados não são editados manualmente. As páginas dinâmicas usam fragments/dinamico.html. O projeto foi implementado com assistência de IA. A equipe deve confirmar requisitos com interessados, registrar contribuições reais e verificar a execução. Não há alegação de entrevistas, revisões humanas ou testes não realizados.
