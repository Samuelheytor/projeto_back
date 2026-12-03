# Integração ReciclaTec / EcoCuiabá

O Maven inclui frontend/*.html como templates Thymeleaf e frontend/assets/ como recursos estáticos. O PortalController renderiza as páginas autorizadas. A página de serviços renderiza inicialmente as categorias no servidor e consulta a API REST via JavaScript, na mesma origem. Os endpoints protegidos exigem JWT; os tokens ficam apenas em memória.

## Executar localmente (Java 17 e Maven)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Abra http://localhost:8080/api/index.html. Swagger: http://localhost:8080/api/swagger-ui.html. O banco H2 é volátil. As categorias e perfis são inicializados automaticamente. Não há senha administrativa padrão: para criar um administrador, defina RECICLATEC_ADMIN_EMAIL e RECICLATEC_ADMIN_PASSWORD (mínimo 12 caracteres) antes de iniciar. Nunca versione essas credenciais.

O PostgreSQL utiliza a migração V2 para adequar coordenadas. Defina JWT_SECRET com segredo aleatório forte no ambiente antes de iniciar com PostgreSQL. Não exponha o perfil dev na internet.

## Validação
```bash
mvn test
```
Confirme no navegador navegação, quiz, cadastro, login, busca, aprovação, solicitação, transições, avaliação e mensagens de erro. A execução integral depende de testes reais; não confundir implementação com validação.
