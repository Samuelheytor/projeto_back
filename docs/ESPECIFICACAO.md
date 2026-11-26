# Especificação Técnica - Programa Recytec

Baseado no documento original: `projeto.PDF` (Programa de Coleta - 425 Toneladas)

## 1. Objetivos do Sistema

### 1.1 Objetivo Geral
Implementar sistema de gestão e monitoramento da coleta de lixo eletrônico com meta de 425 toneladas.

### 1.2 Objetivos Específicos
- Controlar volume coletado por região/município
- Categorizar resíduos por tipo (computadores, celulares, eletrodomésticos, etc.)
- Gerar relatórios mensais e anuais
- Identificar gaps de coleta
- Dashboard de acompanhamento em tempo real

## 2. Impactos Ambientais e Justificativas

- Redução de disposição inadequada em aterros
- Recuperação de metais preciosos e terras raras
- Redução de contaminação do solo e lençóis freáticos
- Geração de empregos na cadeia de reciclagem
- Cumprimento da Política Nacional de Resíduos Sólidos (PNRS)

## 3. Volume Coletado - Programa Recytec

**Meta Total**: 425 toneladas

### 3.1 Estrutura de Dados de Coleta

```json
{
  "coleta_id": "string (UUID)",
  "data": "ISO 8601 (YYYY-MM-DD)",
  "municipio": "string",
  "estado": "UF (2 letras)",
  "categoria": "enum: [computadores, celulares, tablets, tvs, eletrodomesticos, perifericos, cabos, baterias, outros]",
  "peso_kg": "number (float, > 0)",
  "origem": "enum: [residencial, comercial, industrial, orgao_publico, campanha]",
  "destino": "string (reciclador certificado)",
  "certificado_destinacao": "string (número do certificado)",
  "observacoes": "string (opcional)"
}
```

### 3.2 Metadados Necessários

**Municípios participantes**: Lista com código IBGE, nome, estado, população
**Categorias de resíduos**: Código, nome, descrição, perigosidade
**Recicladores certificados**: CNPJ, nome, endereço, certificações, capacidades

## 4. Requisitos Funcionais

### RF01 - Importação de Dados
- Importar CSV/Excel de planilhas de campo
- Importar PDFs de certificados de destinação
- Validação automática contra schema

### RF02 - Validação
- Peso > 0 e < limite por categoria
- Município válido (IBGE)
- Data dentro do período do programa
- Certificado de destinação válido

### RF03 - Relatórios
- **Mensal**: Volume total, por município, por categoria, por origem
- **Anual**: Consolidado, tendências, comparação com metas
- **Gap Analysis**: Municípios sem coleta, categorias sub-representadas

### RF04 - Dashboard
- Visualização web/CLI
- Filtros por período, região, categoria
- Indicadores: % meta atingida, top 10 municípios, evolução temporal

## 5. Requisitos Não-Funcionais

- **Performance**: Processar 10k registros em < 5s
- **Precisão**: 2 casas decimais para peso (kg)
- **Rastreabilidade**: Log de todas as importações/alterações
- **Backup**: Exportação completa em JSON/CSV

## 6. Referências Externas

- [Cuiabá MT - Notícias Reciclagem](https://www.cuiaba.mt.gov.br/noticias/prefeitura-participa-de-programa-coleta-425-toneladas-lixo-eletronico/712209)
- [PrimeiraGeminA - Central de Reciclagem](https://www.primeiragemina.com.br/cidadades/cartar-o-lixo-eletronico-graduado-por-sua-familia/712208)
- [Diário de Cuiabá - Saber Descartar](https://www.diariodecuiaba.com.br/cidadades/saber-descartar-o-lixo-eletronico-graduado-por-sua-familia/712208)
- [Cuiabá MT - Prefeitura Participa](https://www.cuiaba.mt.gov.br/noticias/prefeitura-participa-de-programa-coleta-lixo-eletronico-comeca-funcionar/712209)