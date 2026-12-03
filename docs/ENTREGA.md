# Entrega e demonstração do ReciclaTec

## Iniciar e apresentar

Java 17 e Maven: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.
Acesse http://localhost:8080/api/index.html. Para demonstrar administração, defina RECICLATEC_ADMIN_EMAIL e RECICLATEC_ADMIN_PASSWORD (senha de pelo menos 12 caracteres) antes de iniciar. Use somente informações fictícias. H2 perde dados ao reiniciar.

### Roteiro de 5–7 minutos (sugestão)

1. Problema: resíduos de eletrônicos, riscos ambientais e necessidade de logística reversa. Apresente o portal e a página de legislação.
2. Interface: mostre navegação, pontos de descarte informativos, quiz e serviços.
3. Arquitetura: navegador, Spring MVC/Thymeleaf, API REST, camada service, repository JPA e banco. Mostre o DER e casos de uso em BAREMA-RECICLATEC.md.
4. Demonstração: cadastrar empresa fictícia e selecionar categorias; cadastrar ponto com horário e modalidade; entrar como administrador para aprová-la; cadastrar cidadão; pesquisar por coordenadas próximas; solicitar coleta; como empresa, aceitar, iniciar e concluir; cidadão avalia. Os formulários usam a API real.
5. Relatórios: administrador visualiza quantidade por status, massa por categoria e empresa, tempo médio.
6. Evidências: histórico de commits, PR nº 2, GitHub Actions e testes automatizados. Distinguir testes de interface, API e banco. Não apresentar testes ainda não aprovados como concluídos.

### Base legal e privacidade

- Lei nº 12.305/2010 (PNRS), art. 33, VI: produtos eletroeletrônicos e componentes no sistema de logística reversa. https://www.planalto.gov.br/ccivil_03/_ato2007-2010/2010/lei/l12305.htm
- Decreto nº 10.240/2020: logística reversa de eletroeletrônicos domésticos. https://www.planalto.gov.br/ccivil_03/_ato2019-2022/2020/decreto/d10240.htm
- Lei nº 13.709/2018, arts. 6 e 46: necessidade e segurança no tratamento de dados. https://www.planalto.gov.br/ccivil_03/_ato2015-2018/2018/lei/l13709compilado.htm

A aplicação é um protótipo acadêmico, não emite licenças, não garante coleta física nem comprova conformidade integral com a LGPD. A publicação real exige definir controlador, bases legais, direitos do titular, retenção, canal de atendimento, HTTPS e revisão de segurança. Não usar dados pessoais reais na demonstração.

### Escopo e limitações

O artigo de fundamentação EcoCuiabá já prevê Java 17, Spring Boot, PostgreSQL e PostGIS opcional. A versão mantém a busca por coordenadas da empresa para solicitações residenciais. A área de serviços inclui CRUD de múltiplos pontos por empresa, pesquisa textual por bairro/endereço/cidade e filtro por categoria, telefone e horários, usando a migração V3. A aprovação administrativa e licença válida são pré-requisitos para exibição pública. A gestão administrativa de categorias permanece uma extensão; as categorias iniciais são cadastradas automaticamente.

### Conferência acadêmica

Anexe o artigo de fundamentação existente, o barema editável preenchido com dados reais, o repositório e a evidência dos testes. A equipe deve confirmar os nomes completos, papéis e contribuições, e anexar entrevistas realizadas (se existirem). Não fabricar entrevistas nem atribuir autoria individual sem confirmação. Confirme com o professor se a stack do enunciado inicial foi substituída pela proposta PostgreSQL do artigo; não há implementação MySQL ou Bootstrap integral nesta versão.
