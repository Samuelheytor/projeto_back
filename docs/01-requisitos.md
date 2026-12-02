# 3.1 — Concepção e requisitos

## Problema e objetivo

O descarte incorreto de eletrônicos pode causar contaminação e desperdício de recursos. O ReciclaTec organiza conteúdos educativos, oferece uma consulta de pontos de coleta e permite revisar o aprendizado. O administrador mantém o diretório atualizado.

## Interessados

| Ator | Necessidade presumida a validar |
|---|---|
| Visitante/estudante | Entender o tema, localizar opções e revisar conceitos |
| Administrador do portal | Manter o cadastro confiável |
| Professor | Verificar arquitetura MVC, persistência, integração e rastreabilidade |

Levantamento preliminar baseado na interface e no barema. Não foram realizadas entrevistas verificadas. Sugestões de perguntas para a equipe validar: quais resíduos geram maior dúvida? Como confirmar um endereço? Quem poderá cadastrar e corrigir pontos? Como avaliar o aprendizado? Registre data, participante (com consentimento), síntese e decisão após entrevista real.

## Requisitos funcionais

| ID | Requisito | Critério de aceitação |
|---|---|---|
| RF01 | Navegar pelo portal | As 15 páginas de conteúdo e recursos respondem corretamente |
| RF02 | Consultar pontos | Exibir os registros persistidos e filtrar por cidade |
| RF03 | Autenticar administrador | Área restrita redireciona visitantes para login |
| RF04 | Cadastrar ponto | Validar nome, cidade, endereço, categoria e observação |
| RF05 | Editar ponto | Alteração persistida e exibida na consulta |
| RF06 | Excluir ponto | Exclusão por POST autenticado, com CSRF; sem restaurar ao reiniciar |
| RF07 | Responder quiz | Seis respostas válidas recebem resultado e explicações |
| RF08 | Registrar tentativa | Persistir número de acertos, total e data/hora, sem dados pessoais |

## Requisitos não funcionais

| ID | Requisito | Verificação |
|---|---|---|
| RNF01 | Responsividade e preservação visual | Revisar em desktop e celular |
| RNF02 | Segurança | Spring Security, perfil ADMIN, CSRF, validação no servidor, sem senha no Git |
| RNF03 | Persistência | Dados mantidos em H2 em arquivo entre reinicializações |
| RNF04 | Manutenibilidade | Camadas MVC, serviços, repositórios, nomes claros e testes |
| RNF05 | Rastreabilidade | Git, commits, documentação e evidências reais |
| RNF06 | Privacidade | Quiz anônimo; não solicitar CPF, e-mail ou dados pessoais |
| RNF07 | Informação responsável | Aviso de confirmação dos pontos e fontes originais preservadas |

## Escopo e limites

Não há geolocalização em tempo real, coleta física de resíduos, cadastro público de usuários ou confirmação automática de estabelecimentos. H2 foi escolhido para demonstração escolar local; produção pública exigiria revisão de infraestrutura, autenticação e atualização das dependências.
