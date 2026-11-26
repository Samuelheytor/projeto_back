# Projeto Recytec - Reciclagem de Lixo Eletrônico

Sistema de gestão e monitoramento do Programa Recytec de coleta de lixo eletrônico (meta: 425 toneladas).

## Visão Geral

Este projeto implementa a infraestrutura de dados e relatórios para o programa de coleta de resíduos eletrônicos, baseado no documento técnico original.

## Estrutura

```
├── data/              # Dados de coleta (CSV/JSON)
│   ├── coletas/       # Dados por região/mês
│   └── meta/          # Metadados (municípios, categorias)
├── schemas/           # JSON Schemas para validação
├── scripts/           # Scripts de processamento
├── config/            # Configurações do programa
├── docs/              # Documentação
└── tests/             # Testes automatizados
```

## Objetivos

- **Meta principal**: 425 toneladas de lixo eletrônico coletadas
- **Monitoramento**: Volume por região, categoria, período
- **Relatórios**: Mensais, anuais, comparativos
- **Validação**: Qualidade e consistência dos dados

## Início Rápido

```bash
# Instalar dependências
pip install -r requirements.txt

# Validar dados
python scripts/validar.py

# Gerar relatório mensal
python scripts/relatorio_mensal.py --mes 2026-11

# Dashboard
python scripts/dashboard.py
```

## Documentação

- [Especificação Técnica](docs/ESPECIFICACAO.md)
- [Guia de Uso](docs/USO.md)
- [API Reference](docs/API.md)