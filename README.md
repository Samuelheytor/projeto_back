# ReciclaTec

Projeto acadêmico de Programação Web Back-End sobre sustentabilidade, resíduos eletrônicos e logística reversa. Integra o portal educacional ReciclaTec à API EcoCuiabá para cadastro de cidadãos e empresas, busca de coletoras, solicitações, avaliação de coleta e relatórios administrativos.

## Tecnologias

Java 17, Spring Boot 3.2, Spring MVC, Thymeleaf, Spring Security/JWT, JPA/Hibernate, Maven, H2, PostgreSQL/PostGIS, Flyway, HTML, CSS e JavaScript.

## Execução local

Com Java 17 e Maven instalados, na raiz:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Abra http://localhost:8080/api/index.html . A área de serviços está em /api/servicos.html e a documentação interativa da API em /api/swagger-ui.html. O H2 é um banco em memória, portanto os dados de demonstração não persistem após reiniciar.

Para habilitar um administrador de demonstração, configure as variáveis RECICLATEC_ADMIN_EMAIL e RECICLATEC_ADMIN_PASSWORD (mínimo 12 caracteres) antes de iniciar. Não publique credenciais. As categorias e os papéis são inicializados automaticamente; empresas reais não são cadastradas automaticamente.

## Testes e compilação

```bash
mvn test
mvn -DskipTests package
```

O GitHub Actions registra testes e compilação. Consulte os resultados do commit a ser entregue.

## Documentação

- [Integração e execução](frontend/INTEGRACAO.md)
- [Requisitos, DER, MVC, casos de uso e avaliação](docs/BAREMA-RECICLATEC.md)
- [Créditos e páginas educativas](frontend/README.md)
- [Roteiro de apresentação, legislação e limites da entrega](docs/ENTREGA.md)

O uso com PostgreSQL requer o segredo JWT_SECRET no ambiente e as migrações Flyway. Consulte a documentação de integração. O ambiente de desenvolvimento não deve ser exposto publicamente.
