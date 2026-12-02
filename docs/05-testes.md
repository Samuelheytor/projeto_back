# Plano de testes e evidências

Os testes automatizados são implementados em src/test/java. A verificação integral depende da execução real do Maven ou GitHub Actions.

| ID | Cenário | Resultado esperado |
|---|---|---|
| T01 | Acessar as 15 páginas e a cópia inicial | HTTP 200 |
| T02 | Verificar CSS, JS, logo e fotografia | HTTP 200 |
| T03 | Consultar carga inicial e filtrar Várzea Grande | 8 registros iniciais; filtro não retorna pontos de Cuiabá |
| T04 | Acessar administração sem login | Redirecionamento |
| T05 | Acessar como usuário sem perfil ADMIN | HTTP 403 |
| T06 | Cadastrar com campos inválidos | Mensagens de validação |
| T07 | Cadastrar, editar e excluir registro de teste | Persistência e redirecionamento |
| T08 | Excluir sem CSRF ou editar ID inexistente | HTTP 403 ou 404 |
| T09 | Quiz com todas as respostas corretas | 6/6 e uma tentativa persistida |
| T10 | Quiz com entrada inválida | Mensagem e nenhuma tentativa adicionada |
| T11 | Quiz com pontuação parcial | 4/6 e persistência |
| T12 | Reiniciar aplicação após exclusão (manual) | Registro não reaparece |
| T13 | Conferir menus e layout em celular (manual) | Conteúdo legível e navegação funcional |
| T14 | Testar login/logout real (manual) | Administração protegida após sair |

## Execução

`mvn clean verify` executa a compilação, preparação do Front-End e testes. O perfil de teste usa banco em memória; os testes de integração usam MockMvc e rollback para não alterar a base de demonstração.

Verificação efetivamente executada fora do Maven: o script Ant de extração/adaptação foi testado com o ZIP original, gerou 16 HTML e 11 fotos, inseriu os fragmentos nas páginas de quiz e coleta e preservou os arquivos de recursos.

**Não há resultado confirmado da suíte Java neste registro.** Consulte [GitHub Actions](https://github.com/Samuelheytor/projeto_back/actions) para execução e relatórios. Registre data, commit, resultado e evidência apenas após teste real. Testes manuais também permanecem a confirmar.
