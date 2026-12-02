# Relatório de acompanhamento — ReciclaTec

Disciplina: Programação Web Back-End (Java / Spring Boot).

Repositório: https://github.com/Samuelheytor/projeto_back

## 3. Barema geral

| Item | Artefatos e referências | Situação |
|---|---|---|
| 3.1 Concepção e requisitos | [Requisitos](01-requisitos.md) | Especificação preliminar elaborada; entrevistas reais pendentes |
| 3.2 Modelagem de dados | [DER e modelo relacional](02-modelagem-dados.md), schema.sql, data.sql | Artefatos publicados; execução a confirmar |
| 3.3 Modelagem de objetos e MVC | [Classes e arquitetura](03-arquitetura.md), src/main/java | Artefatos publicados; execução a confirmar |
| 3.4 Modelagem funcional | [Casos de uso](04-casos-de-uso.md) | Artefatos publicados |
| 3.5 Implementação Back-End | Controllers, Services, Repositories, Entities em src/main/java | Código publicado; testes a confirmar |
| 3.6 Integração e interface | ZIP original, frontend-build.xml, templates e fragmentos | Extração/adaptação verificada; renderização e integração a confirmar |
| 3.7 Controle de versão e equipe | [Histórico de commits](https://github.com/Samuelheytor/projeto_back/commits/main) e PRs | Histórico real disponível; participação individual a validar |

## 4. Matriz de contribuição individual

Preencher com nomes dos integrantes, tarefa efetivamente realizada, arquivos/PRs correspondentes e evidência. A divisão abaixo é proposta, não atribuição fictícia de trabalho realizado.

| Integrante | Papel | Responsabilidade prevista | Evidência real |
|---|---|---|---|
| A preencher | Lead Tech / Back-End | Estrutura Spring Boot, MVC e revisão | A preencher |
| A preencher | Back-End / Banco de Dados | Entidades, SQL, services e repositórios | A preencher |
| A preencher | Front-End (Thymeleaf/HTML) | Interface, formulários, integração | A preencher |
| A preencher | Documentação e Testes | Requisitos, diagramas, validação, relatório | A preencher |

O ZIP original foi enviado pela equipe. A implementação subsequente teve assistência de IA; não atribuir seus commits a integrantes que não fizeram ou revisaram o trabalho. A avaliação individual e as notas são definidas pelo professor.

## 5. Relatório de andamento

**Publicado:** estrutura Maven e Java, banco H2, CRUD e quiz, controle de acesso, pipeline de integração da interface, testes automatizados, documentação.

**Em andamento / a confirmar:** execução completa do Maven e testes Java, navegação real em navegador, login/logout, persistência entre reinícios.

**Riscos técnicos:** dependências Maven; possível falha de CI; pontos de descarte podem mudar; não expor o banco ou credenciais. A aplicação foi projetada para demonstração local.

**Riscos de gestão:** ausência de registros verificados de entrevistas e contribuições individuais; necessidade de revisão pela equipe.

**Próximos passos:** executar a CI, corrigir falhas observadas, validar os casos manuais, realizar levantamento com interessados, confirmar matriz de participação e anexar evidências. Não preencher pontuação sem orientação do professor.
