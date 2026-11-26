# Makefile - Comandos de automação do Projeto Recytec
.PHONY: help install test validate import report dashboard clean

# Variáveis
PYTHON := python3
PIP := pip3
SCRIPTS_DIR := scripts
DATA_DIR := data/coletas
CONFIG_DIR := config
SCHEMA_DIR := schemas

# Default target
help:
	@echo "Comandos disponíveis:"
	@echo "  make install      - Instala dependências Python"
	@echo "  make test         - Executa testes"
	@echo "  make validate     - Valida todos os dados em data/coletas"
	@echo "  make import       - Importa arquivo (usage: make import FILE=dados.csv)"
	@echo "  make report       - Gera relatório mensal (usage: make report MES=2026-11)"
	@echo "  make dashboard    - Mostra dashboard no terminal"
	@echo "  make dashboard-html - Exporta dashboard para HTML"
	@echo "  make clean        - Remove arquivos temporários"

# Instalação
install:
	$(PIP) install -r requirements.txt

# Testes
test:
	$(PYTHON) -m pytest tests/ -v

# Validação
validate:
	$(PYTHON) $(SCRIPTS_DIR)/validar.py --dir $(DATA_DIR)

# Importação (ex: make import FILE=coletas_novembro.csv)
import:
	@if [ -z "$(FILE)" ]; then echo "Uso: make import FILE=arquivo.csv"; exit 1; fi
	$(PYTHON) $(SCRIPTS_DIR)/importar_dados.py $(FILE) --schema coleta --output-dir $(DATA_DIR)

# Relatório mensal (ex: make report MES=2026-11)
report:
	@if [ -z "$(MES)" ]; then echo "Uso: make report MES=2026-11"; exit 1; fi
	$(PYTHON) $(SCRIPTS_DIR)/relatorio_mensal.py --mes $(MES) --data-dir $(DATA_DIR) --json

# Dashboard
dashboard:
	$(PYTHON) $(SCRIPTS_DIR)/dashboard.py --data-dir $(DATA_DIR)

dashboard-html:
	$(PYTHON) $(SCRIPTS_DIR)/dashboard.py --data-dir $(DATA_DIR) --html dashboard.html
	@echo "Dashboard gerado: dashboard.html"

# Validação de configurações
validate-config:
	$(PYTHON) $(SCRIPTS_DIR)/validar.py --schema municipio --file $(CONFIG_DIR)/municipios.json
	$(PYTHON) $(SCRIPTS_DIR)/validar.py --schema categoria --file $(CONFIG_DIR)/categorias.json
	$(PYTHON) $(SCRIPTS_DIR)/validar.py --schema reciclador --file $(CONFIG_DIR)/recicladores.json

# Limpeza
clean:
	find . -type d -name "__pycache__" -exec rm -rf {} + 2>/dev/null || true
	find . -name "*.pyc" -delete 2>/dev/null || true
	find . -name "*.pyo" -delete 2>/dev/null || true
	rm -f dashboard.html
	rm -rf .pytest_cache
	rm -rf .coverage

# Verificação completa
check: validate validate-config test
	@echo "Todas as verificações passaram!"