#!/usr/bin/env python3
"""
Gera relatórios mensais de coleta de lixo eletrônico.
"""

import argparse
import json
import sys
from pathlib import Path
from datetime import datetime
from collections import defaultdict
from typing import Dict, List, Any


DATA_DIR = Path(__file__).parent.parent / "data" / "coletas"
META_DIR = Path(__file__).parent.parent / "data" / "meta"


def load_all_data(data_dir: Path) -> List[Dict]:
    """Carrega todos os arquivos JSON válidos do diretório."""
    all_records = []
    for filepath in data_dir.glob("*.json"):
        try:
            with open(filepath, "r", encoding="utf-8") as f:
                data = json.load(f)
                if isinstance(data, list):
                    all_records.extend(data)
                else:
                    all_records.append(data)
        except (json.JSONDecodeError, OSError):
            continue
    return all_records


def filter_by_month(records: List[Dict], year_month: str) -> List[Dict]:
    """Filtra registros por ano-mês (YYYY-MM)."""
    filtered = []
    for r in records:
        data_str = r.get("data", "")
        if data_str.startswith(year_month):
            filtered.append(r)
    return filtered


def generate_report(records: List[Dict], year_month: str) -> Dict[str, Any]:
    """Gera relatório agregado."""
    if not records:
        return {"periodo": year_month, "total_kg": 0, "registros": 0}

    total_kg = sum(r.get("peso_kg", 0) for r in records)

    # Por município
    por_municipio = defaultdict(float)
    for r in records:
        key = f"{r.get('municipio', 'N/I')} ({r.get('estado', 'N/I')})"
        por_municipio[key] += r.get("peso_kg", 0)

    # Por categoria
    por_categoria = defaultdict(float)
    for r in records:
        por_categoria[r.get("categoria", "N/I")] += r.get("peso_kg", 0)

    # Por origem
    por_origem = defaultdict(float)
    for r in records:
        por_origem[r.get("origem", "N/I")] += r.get("peso_kg", 0)

    # Top 10 municípios
    top_municipios = sorted(por_municipio.items(), key=lambda x: x[1], reverse=True)[:10]

    return {
        "periodo": year_month,
        "total_kg": round(total_kg, 2),
        "total_ton": round(total_kg / 1000, 2),
        "registros": len(records),
        "por_municipio": dict(sorted(por_municipio.items(), key=lambda x: x[1], reverse=True)),
        "por_categoria": dict(sorted(por_categoria.items(), key=lambda x: x[1], reverse=True)),
        "por_origem": dict(sorted(por_origem.items(), key=lambda x: x[1], reverse=True)),
        "top_10_municipios": top_municipios
    }


def print_report(report: Dict[str, Any]):
    """Imprime relatório formatado no console."""
    print(f"\n{'='*60}")
    print(f"RELATÓRIO MENSAL - {report['periodo']}")
    print(f"{'='*60}")
    print(f"Total: {report['total_ton']:.2f} ton ({report['total_kg']:.2f} kg)")
    print(f"Registros: {report['registros']}")

    print(f"\n--- Por Categoria ---")
    for cat, kg in report["por_categoria"].items():
        pct = (kg / report['total_kg'] * 100) if report['total_kg'] > 0 else 0
        print(f"  {cat:20s}: {kg:>10.2f} kg ({pct:>5.1f}%)")

    print(f"\n--- Por Origem ---")
    for orig, kg in report["por_origem"].items():
        pct = (kg / report['total_kg'] * 100) if report['total_kg'] > 0 else 0
        print(f"  {orig:20s}: {kg:>10.2f} kg ({pct:>5.1f}%)")

    print(f"\n--- Top 10 Municípios ---")
    for i, (mun, kg) in enumerate(report["top_10_municipios"], 1):
        pct = (kg / report['total_kg'] * 100) if report['total_kg'] > 0 else 0
        print(f"  {i:2d}. {mun:30s}: {kg:>10.2f} kg ({pct:>5.1f}%)")


def save_json(report: Dict[str, Any], output_dir: Path):
    """Salva relatório em JSON."""
    output_dir.mkdir(parents=True, exist_ok=True)
    filepath = output_dir / f"relatorio_{report['periodo']}.json"
    with open(filepath, "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=2, default=str)
    return filepath


def main():
    parser = argparse.ArgumentParser(description="Gera relatório mensal de coleta")
    parser.add_argument("--mes", required=True, help="Mês no formato YYYY-MM (ex: 2026-11)")
    parser.add_argument("--data-dir", default=str(DATA_DIR), help="Diretório com dados de coleta")
    parser.add_argument("--output-dir", default=str(DATA_DIR.parent / "relatorios"), help="Diretório de saída")
    parser.add_argument("--json", action="store_true", help="Salvar também em JSON")

    args = parser.parse_args()

    try:
        datetime.strptime(args.mes, "%Y-%m")
    except ValueError:
        print("Erro: Formato de mês inválido. Use YYYY-MM", file=sys.stderr)
        sys.exit(1)

    records = load_all_data(Path(args.data_dir))
    filtered = filter_by_month(records, args.mes)
    report = generate_report(filtered, args.mes)

    print_report(report)

    if args.json:
        filepath = save_json(report, Path(args.output_dir))
        print(f"\nRelatório salvo em: {filepath}")


if __name__ == "__main__":
    main()