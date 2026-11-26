# Guia de Uso - Projeto Recytec

## Visão Rápida

Este guia explica como usar os scripts e ferramentas do projeto para gerenciar dados de coleta de lixo eletrônico.

## Pré-requisitos

```bash
# Instalar dependências
make install
# ou
pip install -r requirements.txt
```

## Comandos Principais (via Makefile)

### Validar todos os dados
```bash
make validate
```

### Importar novo arquivo de coleta
```bash
# CSV
make import FILE=dados/coletas_outubro.csv

# JSON
make import FILE=dados/coletas_novembro.json

# Excel
make import FILE=dados/coletas_dezembro.xlsx
```

### Gerar relatório mensal
```bash
make report MES=2026-11
# Salva JSON em data/relatorios/relatorio_2026-11.json
```

### Ver dashboard no terminal
```bash
make dashboard
```

### Exportar dashboard para HTML
```bash
make dashboard-html
# Gera dashboard.html no diretório raiz
```

### Validar configurações
```bash
make validate-config
```

### Executar todos os testes
```bash
make test
```

### Verificação completa (validação + testes)
```bash
make check
```

## Uso Direto dos Scripts Python

### Importar dados
```bash
python scripts/importar_dados.py dados.csv --schema coleta --output-dir data/coletas
python scripts/importar_dados.py dados.json --schema municipio --output-dir data/meta
```

### Validar dados
```bash
# Valida todos os arquivos em data/coletas
python scripts/validar.py --dir data/coletas

# Valida arquivo específico
python scripts/validar.py --file data/coletas/coletas_validado_20261115.json

# Valida configurações
python scripts/validar.py --schema municipio --file config/municipios.json
python scripts/validar.py --schema categoria --file config/categorias.json
python scripts/validar.py --schema reciclador --file config/recicladores.json
```

### Relatório mensal
```bash
# Apenas no terminal
python scripts/relatorio_mensal.py --mes 2026-11

# Salva JSON também
python scripts/relatorio_mensal.py --mes 2026-11 --json
```

### Dashboard
```bash
# Terminal
python scripts/dashboard.py

# JSON (para integração)
python scripts/dashboard.py --json

# HTML (para web)
python scripts/dashboard.py --html dashboard.html
```

## Formato dos Dados de Entrada

### CSV de Coleta (colunas obrigatórias)
```csv
coleta_id,data,municipio,estado,categoria,peso_kg,origem,destino,certificado_destinacao
550e8400-e29b-41d4-a716-446655440000,2026-11-15,Cuiabá,MT,computadores,150.5,residencial,ReciclaTech,CERT-12345
```

### Categorias válidas
- `computadores` - Computadores e Notebooks
- `celulares` - Celulares e Smartphones
- `tablets` - Tablets
- `tvs` - Televisores e Monitores
- `eletrodomesticos` - Eletrodomésticos
- `perifericos` - Periféricos e Acessórios
- `cabos` - Cabos e Fios
- `baterias` - Baterias e Pilhas
- `outros` - Outros Resíduos Eletrônicos

### Origens válidas
- `residencial`
- `comercial`
- `industrial`
- `orgao_publico`
- `campanha`

### Estados
Use siglas de 2 letras maiúsculas: `MT`, `SP`, `RJ`, `MG`, etc.

## Estrutura de Diretórios

```
data/
├── coletas/          # Arquivos JSON validados de coleta
│   └── .gitkeep
├── meta/             # Metadados (opcional)
│   └── .gitkeep
├── relatorios/       # Relatórios mensais gerados (JSON)
schemas/
├── coleta.json       # Schema principal de validação
├── municipio.json    # Schema de metadados de município
├── categoria.json    # Schema de categorias
└── reciclador.json   # Schema de recicladores
config/
├── municipios.json   # Municípios participantes
├── categorias.json   # Detalhes das categorias
├── metas.json        # Metas do programa
└── recicladores.json # Recicladores certificados
scripts/
├── importar_dados.py
├── validar.py
├── relatorio_mensal.py
└── dashboard.py
```

## Fluxo de Trabalho Recomendado

1. **Recebe planilha** de campo (CSV/Excel)
2. **Importa e valida**: `make import FILE=planilha.csv`
3. **Verifica erros** (se houver, corrige na planilha original e reimporta)
4. **Valida tudo**: `make validate`
4. **Gera relatório**: `make report MES=2026-11`
5. **Acompanha no dashboard**: `make dashboard`

## Solução de Problemas

### Erro: "jsonschema não encontrado"
```bash
pip install jsonschema
```

### Erro: "openpyxl não encontrado" (para arquivos Excel)
```bash
pip install openpyxl
```

### Erro de validação: "estado deve ter 2 letras maiúsculas"
Corrija a coluna `estado` no CSV para usar siglas como `MT`, `SP`, `RJ` (maiúsculas).

### Erro: "categoria não está no enum"
Use apenas as categorias válidas listadas acima.

### Muitos erros de validação
Use `--verbose` para ver detalhes:
```bash
python scripts/validar.py --dir data/coletas --verbose
python scripts/importar_dados.py dados.csv --verbose
```