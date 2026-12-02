# 3.4 — Modelagem funcional

## Diagrama de casos de uso

```mermaid
flowchart LR
    V([Visitante])
    A([Administrador])
    subgraph RT[ReciclaTec]
      UC1([UC01 — Navegar])
      UC2([UC02 — Consultar pontos])
      UC3([UC03 — Responder quiz])
      UC4([UC04 — Autenticar])
      UC5([UC05 — Cadastrar ponto])
      UC6([UC06 — Editar ponto])
      UC7([UC07 — Excluir ponto])
    end
    V --- UC1
    V --- UC2
    V --- UC3
    A --- UC4
    A --- UC5
    A --- UC6
    A --- UC7
    UC5 -. requer sessão ADMIN .-> UC4
    UC6 -. requer sessão ADMIN .-> UC4
    UC7 -. requer sessão ADMIN .-> UC4
```

## Especificações textuais

| Caso | Ator e pré-condição | Fluxo principal | Alternativa e pós-condição |
|---|---|---|---|
| UC01 — Navegar | Visitante; sistema disponível | Acessar início, escolher assunto, ler conteúdo | Rota inválida: 404. Sem alteração no banco |
| UC02 — Consultar pontos | Visitante | Abrir diretório, opcionalmente selecionar cidade, consultar lista | Sem resultados: mensagem; dados exibidos sem alterações |
| UC03 — Responder quiz | Visitante | Abrir quiz, marcar seis alternativas, enviar, visualizar acertos e explicações | Respostas inválidas: aviso, não persistir; sucesso: tentativa anônima gravada |
| UC04 — Autenticar | Administrador com credenciais | Acessar administração, informar usuário e senha | Erro: login não realizado; sucesso: sessão ADMIN |
| UC05 — Cadastrar | Administrador autenticado | Abrir novo, preencher dados, salvar | Campo inválido: erro; sucesso: registro persistido |
| UC06 — Editar | Administrador autenticado; ponto existente | Selecionar editar, modificar campos, salvar | Registro inexistente: 404; campo inválido: erro; sucesso: registro atualizado |
| UC07 — Excluir | Administrador autenticado; ponto existente | Selecionar excluir, confirmar, enviar POST | Cancelamento: sem mudança; CSRF ausente: 403; sucesso: registro removido |

## Sequência: cadastro

```mermaid
sequenceDiagram
    actor A as Administrador
    participant C as Controller
    participant S as Service
    participant R as Repository
    participant D as H2
    A->>C: POST /admin/pontos
    C->>C: Validar dados
    alt Dados válidos
      C->>S: criar(ponto)
      S->>R: save(ponto)
      R->>D: INSERT
      D-->>R: registro
      C-->>A: redirecionar à lista
    else Dados inválidos
      C-->>A: formulário com erros
    end
```
