#!/usr/bin/env python3
"""
Script de validação de todos os dados de coleta.
Valida arquivos JSON em data/coletas/ contra o schema.
"""

import json
import sys
from pathlib import Path
from typing import List, Dict, Any
import jsonschema


SCHEMA_DIR = Path(__file__).parent.parent / "schemas"
DATA_DIR = Path(__file__).parent.parent / "data" / "coletas"


def load_schema(name: str) -> Dict:
    schema_path = SCHEMA_DIR / f"{name}.json"
    with open(schema_path, "r", encoding="utf-8") as f:
        return json.load(f)


def validate_file(filepath: Path, schema_name: str) -> Dict[str, Any]:
    """Valida um arquivo JSON contra o schema."""
    schema = load_schema(schema_name)
    validator = jsonschema.Draft7Validator(schema)

    with open(filepath, "r", encoding="utf-8") as f:
        try:
            data = json.load(f)
        except json.JSONDecodeError as e:
            return {
                "arquivo": str(filepath),
                "valido": False,
                "erro_json": str(e),
                "registros": 0,
                "erros_validacao": []
            }

    if not isinstance(data, list):
        data = [data]

    erros_validacao = []
    for i, record in enumerate(data):
        for error in validator.iter_errors(record):
            erros_validacao.append({
                "indice": i,
                "campo": ".".join(str(p) for p in error.path),
                "mensagem": error.message
            })

    return {
        "arquivo": str(filepath),
        "valido": len(erros_validacao) == 0,
        "registros": len(data),
        "erros_validacao": erros_validacao
    }


def main():
    import argparse

    parser = argparse.ArgumentParser(description="Valida dados de coleta contra schemas")
    parser.add_argument("--schema", default="coleta", help="Schema a usar (coleta, municipio, categoria, reciclador)")
    parser.add_argument("--dir", default=str(DATA_DIR), help="Diretório com arquivos JSON")
    parser.add_argument("--file", help="Arquivo específico para validar")
    parser.add_argument("--verbose", "-v", action="store_true", help="Mostrar detalhes dos erros")

    args = parser.parse_args()

    target_dir = Path(args.dir)

    if args.file:
        files = [Path(args.file)]
    else:
        files = list(target_dir.glob("*.json"))

    if not files:
        print(f"Nenhum arquivo JSON encontrado em {target_dir}")
        sys.exit(0)

    print(f"Validando {len(files)} arquivo(s) contra schema '{args.schema}'...\n")

    total_registros = 0
    total_erros = 0
    arquivos_com_erro = 0

    for filepath in files:
        resultado = validate_file(filepath, args.schema)
        total_registros += resultado["registros"]

        if resultado.get("erro_json"):
            print(f"❌ {filepath.name}: JSON inválido - {resultado['erro_json']}")
            arquivos_com_erro += 1
            continue

        if resultado["valido"]:
            print(f"✅ {filepath.name}: {resultado['registros']} registro(s) - OK")
        else:
            print(f"❌ {filepath.name}: {resultado['registros']} registro(s) - {len(resultado['erros_validacao'])} erro(s)")
            arquivos_com_erro += 1
            total_erros += len(resultado["erros_validacao"])

            if args.verbose:
                for err in resultado["erros_validacao"]:
                    print(f"   [{err['indice']}] {err['campo']}: {err['mensagem']}")

    print(f"\n=== Resumo ===")
    print(f"Arquivos processados: {len(files)}")
    print(f"Arquivos com erro: {arquivos_com_erro}")
    print(f"Total de registros: {total_registros}")
    print(f"Total de erros de validação: {total_erros}")

    if arquivos_com_erro > 0:
        sys.exit(1)


if __name__ == "__main__":
    main()