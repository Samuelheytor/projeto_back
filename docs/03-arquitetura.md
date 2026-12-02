# 3.3 e 3.5 — Arquitetura MVC e implementação

## Fluxo de execução

```mermaid
flowchart LR
    U[Navegador] --> F[Spring Security]
    F --> C[Controllers MVC]
    C --> S[Services]
    S --> R[Repositories JPA]
    R --> B[(Banco H2)]
    C --> M[Model]
    M --> T[Templates Thymeleaf]
    T --> U
```

O controller recebe requisições HTTP; o service concentra as regras e transações; o repository utiliza JPA; os objetos de domínio são entidades persistentes; o Thymeleaf renderiza o HTML com os dados do Model.

## Diagrama de classes

```mermaid
classDiagram
    class PageController {
        +inicio() String
        +pagina(page) String
    }
    class PontoColetaController {
        +publico(cidade,model) String
        +novo(model) String
        +criar(ponto,errors) String
        +atualizar(id,ponto,errors,model) String
        +excluir(id) String
    }
    class PontoColetaService {
        +listar(cidade) List
        +buscar(id) PontoColeta
        +criar(dados) PontoColeta
        +atualizar(id,dados) PontoColeta
        +excluir(id)
    }
    class PontoColetaRepository {
        +findAllByOrderByCidadeAscNomeAsc()
        +findByCidadeOrderByNomeAsc(cidade)
    }
    class PontoColeta {
        -Long id
        -String nome
        -String cidade
        -String endereco
        -String categoria
        -String observacao
    }
    class QuizController {
        +quiz(model) String
        +enviar(dados,model) String
    }
    class QuizService {
        +questoes() List
        +corrigir(respostas) Resultado
    }
    class TentativaQuizRepository
    class TentativaQuiz {
        -Long id
        -int acertos
        -int total
        -OffsetDateTime realizadaEm
    }
    PontoColetaController --> PontoColetaService
    PontoColetaService --> PontoColetaRepository
    PontoColetaRepository --> PontoColeta
    QuizController --> QuizService
    QuizService --> TentativaQuizRepository
    TentativaQuizRepository --> TentativaQuiz
```

## Rotas

| Método | Rota | Acesso |
|---|---|---|
| GET | / e páginas educativas | Público |
| GET | /pontos-coleta?cidade=Cuiabá | Público |
| GET | /quiz | Público |
| POST | /quiz | Público + CSRF |
| GET | /admin/pontos | ADMIN |
| GET | /admin/pontos/novo | ADMIN |
| POST | /admin/pontos | ADMIN + CSRF |
| GET | /admin/pontos/{id}/editar | ADMIN |
| POST | /admin/pontos/{id} | ADMIN + CSRF |
| POST | /admin/pontos/{id}/excluir | ADMIN + CSRF |
| GET/POST | /login | Público |
| POST | /logout | CSRF |

## 3.6 — Integração e interface

O Maven chama [frontend-build.xml](../frontend-build.xml) na fase generate-resources: extrai o ZIP, copia CSS, JavaScript, logo, fotos e créditos, acrescenta atributos Thymeleaf e insere fragmentos dinâmicos nas páginas de consulta e quiz. O arquivo original não é modificado. Os templates administrativos são mantidos em src/main/resources/templates/admin. Os templates gerados ficam em target/generated-resources/reciclatec e são empacotados no JAR.

Validação de campos no HTML e Jakarta Validation no servidor. O Thymeleaf escapa os dados exibidos com th:text. Formulários POST incluem proteção CSRF pelo Spring Security. O diretório possui consulta dinâmica, e a pontuação do quiz não depende de valores de acerto enviados pelo navegador.
