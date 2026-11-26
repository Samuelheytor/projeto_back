#!/usr/bin/env python3
"""
Script de importação de dados de coleta de lixo eletrônico.
Suporta CSV, Excel e JSON. Valida contra schema JSON.
"""

import argparse
import csv
import json
import sys
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Any
import jsonschema


SCHEMA_DIR = Path(__file__).parent.parent / "schemas"
DATA_DIR = Path(__file__).parent.parent / "data"


def load_schema(name: str) -> Dict:
    """Carrega schema JSON."""
    schema_path = SCHEMA_DIR / f"{name}.json"
    with open(schema_path, "r", encoding="utf-8") as f:
        return json.load(f)


def validate_record(record: Dict, schema_name: str) -> List[str]:
    """Valida um registro contra o schema. Retorna lista de erros."""
    schema = load_schema(schema_name)
    validator = jsonschema.Draft7Validator(schema)
    errors = []
    for error in validator.iter_errors(record):
        errors.append(f"{'.'.join(str(p) for p in error.path)}: {error.message}")
    return errors


def read_csv(filepath: Path) -> List[Dict]:
    """Lê arquivo CSV e retorna lista de dicionários."""
    with open(filepath, "r", encoding="utf-8-sig") as f:
        reader = csv.DictReader(f)
        return list(reader)


def read_json(filepath: Path) -> List[Dict]:
    """Lê arquivo JSON (array de objetos ou objeto único)."""
    with open(filepath, "r", encoding="utf-8") as f:
        data = json.load(f)
        return data if isinstance(data, list) else [data]


def read_excel(filepath: Path) -> List[Dict]:
    """Lê arquivo Excel (requer openpyxl)."""
    try:
        import openpyxl
    except ImportError:
        raise ImportError("openpyxl não instalado. Execute: pip install openpyxl")

    wb = openpyxl.load_workbook(filepath, read_only=True)
    ws = wb.active

    headers = [cell.value for cell in next(ws.iter_rows(max_row=1))]
    rows = []
    for row in ws.iter_rows(min_row=2, values_only=True):
        rows.append(dict(zip(headers, row)))
    return rows


def import_file(filepath: Path, schema_name: str, output_dir: Path) -> Dict[str, Any]:
    """Importa arquivo e valida registros."""
    suffix = filepath.suffix.lower()

    if suffix == ".csv":
        records = read_csv(filepath)
    elif suffix == ".json":
        records = read_json(filepath)
    elif suffix in (".xlsx", ".xls"):
        records = read_excel(filepath)
    else:
        raise ValueError(f"Formato não suportado: {suffix}")

    valid_records = []
    invalid_records = []

    for i, record in enumerate(records):
        # Normaliza chaves (lowercase, underscores)
        normalized = {k.strip().lower().replace(" ", "_"): v for k, v in record.items()}

        # Converte tipos básicos
        for key, value in normalized.items():
            if isinstance(value, str):
                # Tenta converter números
                if key in ("peso_kg", "populacao", "capacidade_mensal_ton", "peso_medio_kg"):
                    try:
                        normalized[key] = float(value.replace(",", "."))
                    except ValueError:
                        pass
                elif key in ("perigoso", "ativo"):
                    normalized[key] = value.lower() in ("true", "sim", "yes", "1")

        errors = validate_record(normalized, schema_name)
        if errors:
            invalid_records.append({"linha": i + 1, "registro": normalized, "erros": errors})
        else:
            valid_records.append(normalized)

    # Salva arquivo validado
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    output_file = output_dir / f"{filepath.stem}_validado_{timestamp}.json"
    with open(output_file, "w", encoding="utf-8") as f:
        json.dump(valid_records, f, ensure_ascii=False, indent=2, default=str)

    return {
        "arquivo_origem": str(filepath),
        "total_registros": len(records),
        "validos": len(valid_records),
        "invalidos": len(invalid_records),
        "arquivo_saida": str(output_file),
        "erros": invalid_records
    }


def main():
    parser = argparse.ArgumentParser(description="Importa e valida dados de coleta")
    parser.add_argument("arquivo", help="Arquivo de entrada (CSV, JSON, XLSX)")
    parser.add_argument("--schema", default="coleta", help="Nome do schema (sem .json)")
    parser.add_argument("--output-dir", default=str(DATA_DIR / "coletas"), help="Diretório de saída")
    parser.add_argument("--verbose", "-v", action="store_true", help="Saída detalhada")

    args = parser.parse_args()

    filepath = Path(args.arquivo)
    if not filepath.exists():
        print(f"Erro: Arquivo não encontrado: {filepath}", file=sys.stderr)
        sys.exit(1)

    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)

    try:
        resultado = import_file(filepath, args.schema, output_dir)
    except Exception as e:
        print(f"Erro na importação: {e}", file=sys.stderr)
        sys.exit(1)

    print(f"\n=== Importação Concluída ===")
    print(f"Arquivo: {resultado['arquivo_origem']}")
    print(f"Total de registros: {resultado['total_registros']}")
    print(f"Válidos: {resultado['validos']}")
    print(f"Inválidos: {resultado['invalidos']}")
    print(f"Arquivo de saída: {resultado['arquivo_saida']}")

    if resultado["erros"] and args.verbose:
        print("\n--- Erros de Validação ---")
        for err in resultado["erros"]:
            print(f"  Linha {err['linha']}:")
            for e in err["erros"]:
                print(f"    - {e}")

    if resultado["invalidos"] > 0:
        sys.exit(1)


if __name__ == "__main__":
    main()