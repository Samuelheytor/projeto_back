# 3.2 — Modelagem de dados

## Diagrama Entidade-Relacionamento (DER)

```mermaid
erDiagram
    PONTO_COLETA {
        bigint id PK
        varchar nome
        varchar cidade
        varchar endereco
        varchar categoria
        varchar observacao
    }
    TENTATIVA_QUIZ {
        bigint id PK
        integer acertos
        integer total
        timestamp realizada_em
    }
    CARGA_INICIAL {
        integer versao PK
    }
```

PONTO_COLETA e TENTATIVA_QUIZ são entidades independentes. O quiz não depende de um ponto de descarte nem identifica usuários. CARGA_INICIAL controla a execução da carga inicial; não representa entidade do domínio. Não existe relacionamento artificial entre elas.

## Modelo relacional e regras

| Relação | Chave primária | Atributos obrigatórios |
|---|---|---|
| ponto_coleta | id BIGINT IDENTITY | nome VARCHAR(160), cidade VARCHAR(40), endereco VARCHAR(250), categoria VARCHAR(120), observacao VARCHAR(1000) |
| tentativa_quiz | id BIGINT IDENTITY | acertos INT, total INT, realizada_em TIMESTAMP WITH TIME ZONE |
| carga_inicial | versao INT | marcador de versão |

- Identificadores gerados pelo banco; todos os atributos são atômicos.
- Cidade é limitada a Cuiabá ou Várzea Grande na validação do domínio.
- Acertos entre zero e total, e total maior que zero, com CHECK no DDL.
- Não há chaves estrangeiras porque as entidades são independentes.
- A tabela de controle evita duplicar a carga inicial a cada inicialização normal; as exclusões são mantidas.

## DDL e carga

[Script DDL](../src/main/resources/schema.sql) e [carga inicial](../src/main/resources/data.sql). O Hibernate valida o esquema. O H2 local mantém dados em data/reciclatec.mv.db. Nos testes é usado H2 em memória.

Os oito registros iniciais vieram da interface anterior; não são verificação atualizada de horários, aceitação ou funcionamento. O Aeroporto Marechal Rondon está explicitamente classificado como opção sob confirmação.
