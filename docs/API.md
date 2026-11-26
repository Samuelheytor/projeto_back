# API Reference - Projeto Recytec

Documentação das funções e classes principais dos scripts.

## Módulo: scripts.importar_dados

### `load_schema(name: str) -> Dict`
Carrega schema JSON do diretório `schemas/`.

**Parâmetros:**
- `name`: Nome do schema sem extensão (ex: "coleta", "municipio")

**Retorna:** Dict com o schema carregado.

---

### `validate_record(record: Dict, schema_name: str) -> List[str]`
Valida um registro contra o schema especificado.

**Parâmetros:**
- `record`: Dicionário com os dados do registro
- `schema_name`: Nome do schema para validação

**Retorna:** Lista de strings com mensagens de erro (vazia se válido).

---

### `read_csv(filepath: Path) -> List[Dict]`
Lê arquivo CSV e retorna lista de dicionários.

**Parâmetros:**
- `filepath`: Caminho para o arquivo CSV

**Retorna:** Lista de dicionários (uma por linha).

---

### `read_json(filepath: Path) -> List[Dict]`
Lê arquivo JSON (array ou objeto único).

**Parâmetros:**
- `filepath`: Caminho para o arquivo JSON

**Retorna:** Lista de dicionários.

---

### `read_excel(filepath: Path) -> List[Dict]`
Lê arquivo Excel (.xlsx, .xls). Requer `openpyxl`.

**Parâmetros:**
- `filepath`: Caminho para o arquivo Excel

**Retorna:** Lista de dicionários.

---

### `import_file(filepath: Path, schema_name: str, output_dir: Path) -> Dict`
Importa, valida e salva arquivo processado.

**Parâmetros:**
- `filepath`: Arquivo de entrada (CSV, JSON, XLSX)
- `schema_name`: Schema para validação
- `output_dir`: Diretório de saída

**Retorna:** Dict com:
- `arquivo_origem`: Caminho do arquivo original
- `total_registros`: Total lido
- `validos`: Registros válidos
- `invalidos`: Registros com erro
- `arquivo_saida`: Caminho do JSON validado gerado
- `erros`: Lista de erros detalhados

---

## Módulo: scripts.validar

### `load_schema(name: str) -> Dict`
Carrega schema JSON (mesma função de importar_dados).

---

### `validate_file(filepath: Path, schema_name: str) -> Dict`
Valida arquivo JSON completo contra schema.

**Parâmetros:**
- `filepath`: Arquivo JSON a validar
- `schema_name`: Nome do schema

**Retorna:** Dict com:
- `arquivo`: Caminho do arquivo
- `valido`: Boolean
- `registros`: Número de registros
- `erros_validacao`: Lista de erros (cada um com `indice`, `campo`, `mensagem`)
- `erro_json`: String se JSON inválido

---

## Módulo: scripts.relatorio_mensal

### `load_all_data(data_dir: Path) -> List[Dict]`
Carrega todos os arquivos JSON válidos de um diretório.

---

### `filter_by_month(records: List[Dict], year_month: str) -> List[Dict]`
Filtra registros por ano-mês (formato "YYYY-MM").

---

### `generate_report(records: List[Dict], year_month: str) -> Dict`
Gera relatório agregado mensal.

**Retorna:** Dict com:
- `periodo`: "YYYY-MM"
- `total_kg`: Float
- `total_ton`: Float
- `registros`: Int
- `por_municipio`: Dict[str, float] (ordenado decrescente)
- `por_categoria`: Dict[str, float] (ordenado decrescente)
- `por_origem`: Dict[str, float] (ordenado decrescente)
- `top_10_municipios`: List[Tuple[str, float]]

---

### `print_report(report: Dict)`
Imprime relatório formatado no console.

---

### `save_json(report: Dict, output_dir: Path) -> Path`
Salva relatório em JSON no diretório especificado.

---

## Módulo: scripts.dashboard

### `load_all_data(data_dir: Path) -> List[Dict]`
Carrega todos os dados de coleta (mesma função de relatorio_mensal).

---

### `compute_kpis(records: List[Dict]) -> Dict`
Calcula KPIs principais do programa.

**Retorna:** Dict com:
- `total_ton`: Float
- `meta_ton`: Int (425)
- `progresso_pct`: Float
- `registros`: Int
- `municipios_ativos`: Int
- `por_categoria`: Dict[str, float] (kg, ordenado)
- `por_estado`: Dict[str, float] (kg, ordenado)
- `evolucao_mensal`: Dict[str, float] (kg por "YYYY-MM", ordenado)
- `ultima_atualizacao`: String "YYYY-MM-DD HH:MM:SS"

---

### `print_dashboard(kpis: Dict)`
Imprime dashboard formatado no terminal com barras de progresso.

---

### `export_html(kpis: Dict, output_path: Path)`
Exporta dashboard em HTML standalone.

---

## Schemas JSON

Todos os schemas estão em `schemas/` e seguem JSON Schema Draft 7.

### `schemas/coleta.json`
Registro principal de coleta. Campos obrigatórios:
- `coleta_id` (UUID)
- `data` (date ISO)
- `municipio` (string)
- `estado` (pattern: `^[A-Z]{2}$`)
- `categoria` (enum: 9 valores)
- `peso_kg` (number, 0.01 a 50000)
- `origem` (enum: 5 valores)
- `destino` (string)
- `certificado_destinacao` (string)
- `observacoes` (string, opcional)

### `schemas/municipio.json`
Metadados de município participante:
- `codigo_ibge` (string, 7 dígitos)
- `nome` (string)
- `estado` (pattern: `^[A-Z]{2}$`)
- `populacao` (integer >= 0)
- `participa_desde` (date)
- `ativo` (boolean, default: true)

### `schemas/categoria.json`
Metadados de categoria:
- `codigo` (enum: 9 valores)
- `nome` (string)
- `descricao` (string)
- `perigoso` (boolean)
- `peso_medio_kg` (number > 0)
- `materiais_recuperaveis` (array de strings)

### `schemas/reciclador.json`
Metadados de reciclador:
- `cnpj` (string, 14 dígitos)
- `nome` (string)
- `endereco` (string)
- `certificacoes` (array de strings)
- `capacidade_mensal_ton` (number >= 0)
- `categorias_aceitas` (array de enum das 9 categorias)
- `ativo` (boolean, default: true)

## Códigos de Saída (CLI)

Todos os scripts retornam:
- `0`: Sucesso
- `1`: Erro (validação falhou, arquivo não encontrado, etc.)

## Exceções

Os scripts podem levantar:
- `FileNotFoundError`: Arquivo não existe
- `json.JSONDecodeError`: JSON inválido
- `jsonschema.exceptions.ValidationError`: Falha de validação (capturada e convertida em lista de erros)
- `ImportError`: Dependência opcional não instalada (ex: openpyxl)