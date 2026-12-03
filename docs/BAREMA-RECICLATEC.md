# ReciclaTec — documentação técnica para acompanhamento

Documento de referência técnica, baseado no código do projeto. Não substitui o preenchimento e a validação da equipe no barema oficial. Não foram fornecidos registros de entrevistas; não se presume que tenham ocorrido.

## 3.1 Concepção e requisitos
Objetivo: orientar o descarte de resíduos eletrônicos e facilitar o acesso a empresas coletoras.
| ID | Requisito funcional | Evidência |
|---|---|---|
| RF01 | Consultar conteúdo educativo, pontos de descarte e quiz | frontend/*.html |
| RF02 | Cadastrar cidadão/empresa e autenticar | AuthController, AuthService |
| RF03 | Buscar empresas aprovadas por localização/categoria | CompanyController, CompanyRepository |
| RF04 | Solicitar e acompanhar coleta | CollectionOrderController, CollectionOrderService |
| RF05 | Aceitar, iniciar, concluir, cancelar e avaliar coletas | CollectionOrderService |
| RF06 | Aprovar, recusar e suspender empresas | AdminCompanyController |
| RF08 | Cadastrar, editar, remover e consultar pontos de coleta | CollectionPointController, CollectionPointService |
| RF07 | Consultar indicadores de coleta | ReportController, ReportService |
| RNF01 | Validar entradas no cliente e servidor | HTML, Jakarta Validation |
| RNF02 | Proteger credenciais e endpoints | Spring Security, BCrypt, JWT |
| RNF03 | Interface responsiva, navegação acessível e feedback | CSS, JavaScript, formulários |
| RNF04 | Reproduzir build/testes | Maven, GitHub Actions |

Entrevistas e aceite de stakeholders: pendentes de comprovação pela equipe.

## 3.2 Modelagem de dados
As chaves e restrições são implementadas em src/main/resources/db/migration/V1__init_schema.sql, V2__coordinate_columns.sql e V3__collection_points.sql. O H2 utiliza as entidades JPA.

```mermaid
erDiagram
  USER ||--o{ USER_ROLE : possui
  ROLE ||--o{ USER_ROLE : associa
  USER ||--o| COMPANY : representa
  COMPANY ||--o| ENVIRONMENTAL_LICENSE : possui
  COMPANY ||--o{ COLLECTION_POINT : mantém
  COLLECTION_POINT ||--o{ POINT_CATEGORY : aceita
  CATEGORY ||--o{ POINT_CATEGORY : classifica
  COMPANY ||--o{ COMPANY_CATEGORY : aceita
  CATEGORY ||--o{ COMPANY_CATEGORY : classifica
  USER ||--o{ COLLECTION_ORDER : solicita
  COMPANY o|--o{ COLLECTION_ORDER : atende
  CATEGORY ||--o{ COLLECTION_ORDER : classifica
  COLLECTION_ORDER ||--o{ COLLECTION_STATUS_HISTORY : registra
  USER ||--o{ COLLECTION_STATUS_HISTORY : altera
  COLLECTION_ORDER ||--o| RATING : recebe
  USER ||--o{ RATING : avalia
```

Modelo relacional: USER(id, email único); ROLE(id, name único); USER_ROLE(user_id, role_id); COMPANY(id, user_id único, cnpj único, latitude, longitude); ENVIRONMENTAL_LICENSE(id, company_id único); CATEGORY(id, code único); COMPANY_CATEGORY(id, company_id, category_id); COLLECTION_ORDER(id, citizen_id, company_id opcional, category_id, status); COLLECTION_STATUS_HISTORY(id, order_id, changed_by); RATING(id, order_id único, citizen_id); COLLECTION_POINT(id, company_id, nome, endereço, bairro, cidade, horário, modalidade, ativo); POINT_CATEGORY(point_id, category_id). A migração V2 preserva colunas geográficas anteriores e adiciona coordenadas numéricas.

## 3.3 Arquitetura MVC e classes de domínio
```mermaid
flowchart LR
  B[Navegador] --> V[PortalController / Thymeleaf]
  B --> A[REST Controllers]
  V --> S[Services]
  A --> S
  S --> R[JPA Repositories]
  R --> D[(H2 ou PostgreSQL)]
  V --> T[Templates HTML e assets]
```

```mermaid
classDiagram
  User "*" -- "*" Role
  User "1" -- "0..1" Company
  Company "1" -- "0..1" EnvironmentalLicense
  Company "1" -- "*" CollectionPoint
  CollectionPoint "*" -- "*" Category
  Company "1" -- "*" CompanyCategory
  Category "1" -- "*" CompanyCategory
  User "1" -- "*" CollectionOrder : cidadão
  Company "0..1" -- "*" CollectionOrder
  Category "1" -- "*" CollectionOrder
  CollectionOrder "1" -- "*" CollectionStatusHistory
  CollectionOrder "1" -- "0..1" Rating
```

Controllers recebem requisições; DTOs definem contratos e validações; services aplicam regras; repositories persistem entidades. PortalController renderiza o Thymeleaf, mantendo os endpoints REST.

## 3.4 Modelagem funcional / casos de uso
```mermaid
flowchart LR
  V[Visitante] --> E[Consultar conteúdo e quiz]
  V --> B[Buscar coletoras]
  V --> C[Cadastro e login]
  CI[Cidadão] --> P[Solicitar / consultar / cancelar / avaliar coleta]
  EM[Empresa] --> CP[Gerenciar pontos de coleta]
  V --> BP[Pesquisar pontos por bairro e categoria]
  EM --> G[Aceitar / recusar / iniciar / concluir]
  AD[Administrador] --> AP[Aprovar / recusar / suspender empresa]
  AD --> R[Consultar relatórios]
```

| Caso | Pré-condição | Fluxo e resultado |
|---|---|---|
| UC01 Cadastro e login | Dados válidos | Registrar, autenticar e receber JWT; entradas inválidas retornam erro |
| UC02 Buscar empresa | Coordenadas e raio válidos | Listar empresas aprovadas com licença válida; resultado vazio é permitido |
| UC03 Solicitar coleta | Cidadão autenticado | Informar categoria/endereço/coordenadas; criar pedido REQUESTED, atribuir empresa elegível se encontrada |
| UC04 Gerenciar coleta | Empresa atribuída | REQUESTED → ACCEPTED → IN_PROGRESS → COMPLETED; registrar histórico, peso e quantidade |
| UC05 Cancelar/avaliar | Cidadão proprietário | Cancelar nos estados permitidos ou avaliar uma coleta concluída uma única vez |
| UC06 Aprovar empresa | Administrador | Verificar licença e aprovar/recusar/suspender |
| UC08 Pontos de coleta | Empresa autenticada | Cadastrar, editar e excluir pontos próprios; visitante consulta pontos ativos de empresas aprovadas e licenciadas |
| UC07 Relatórios | Administrador | Consultar contagens, peso e duração média de coletas concluídas |

## 3.5 Implementação Back-End
Código em src/main/java/com/ecocuiaba, configurações em src/main/resources, testes em src/test/java. Camadas Controller, Service, Repository e Entity estão presentes. Swagger documenta os contratos REST.

## 3.6 Integração e interface
Templates em frontend/*.html, empacotados pelo Maven em templates; assets em static. PortalController serve o HTML pelo Thymeleaf. servicos.html usa th:each, th:text e th:content para renderizar categorias e configurar a API. Formulários HTML e JS validam dados e apresentam erros; a validação de servidor continua obrigatória. O portal original e créditos das fotografias foram mantidos.

## 3.7 Git e trabalho em equipe
Consulte o histórico e o Pull Request nº 2. Commits originais do portal e commits do Back-End foram preservados nesta integração. A matriz individual deve ser preenchida pelos integrantes com as contribuições efetivamente realizadas, incluindo assistência de ferramentas conforme as regras da disciplina. Não atribuir tarefas por suposição.

## Testes, riscos e próximos passos
- O workflow Java and portal integration executa Maven, compilação, verificações de JavaScript e teste HTTP do JAR.
- PortalIntegrationTest cobre renderização, autenticação, permissões e fluxo de coleta.
- Registrar o resultado real da execução associada à versão entregue; não presumir aprovação.
- H2 perde dados ao reiniciar. PostgreSQL e navegação manual em diferentes tamanhos de tela exigem validação complementar.
- Não são realizadas coletas reais por esta demonstração. Confirmar políticas de privacidade, licenças e condições de pontos de entrega antes de uso público.
