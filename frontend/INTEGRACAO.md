# Integração da interface ReciclaTec

A interface conserva as páginas educativas e usa a API REST EcoCuiabá por HTTP/JSON. A página servicos.html inclui cadastro, autenticação, consulta de empresas, pedidos e gestão por perfil. O quiz funciona localmente. Tokens são mantidos apenas em memória (recarregar a página encerra a sessão). Dados de resposta são exibidos por textContent.

## Contrato de hospedagem
A interface espera a API na mesma origem, em /api/. O servidor precisa disponibilizar a interface e os recursos estáticos publicamente e preservar as regras de autenticação da API. O projeto atual não possui a dependência Thymeleaf nem rotas MVC de páginas. Solicitar ao responsável pelo servidor a configuração de Thymeleaf, mapeamento das páginas e liberação restrita dos recursos públicos. Não liberar endpoints protegidos. Nenhum Java, POM ou configuração do servidor foi modificado nesta entrega.

## Verificação pendente
Executar o servidor com banco adequado, conferir categorias cadastradas, login, cadastros, busca, pedido, transições, avaliação, erros HTTP, permissões e responsividade. O perfil dev com H2 pode não suportar as consultas PostGIS. A integração de ponta a ponta e a renderização Thymeleaf ainda dependem do servidor.
