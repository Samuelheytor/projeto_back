#!/usr/bin/env python3
"""
Dashboard CLI simples para o Programa Recytec.
Mostra visão geral do progresso rumo à meta de 425 toneladas.
"""

import json
import sys
from pathlib import Path
from datetime import datetime
from collections import defaultdict
from typing import Dict, List, Any


DATA_DIR = Path(__file__).parent.parent / "data" / "coletas"
META_TON = 425  # Meta do programa em toneladas


def load_all_data(data_dir: Path) -> List[Dict]:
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


def compute_kpis(records: List[Dict]) -> Dict[str, Any]:
    total_kg = sum(r.get("peso_kg", 0) for r in records)
    total_ton = total_kg / 1000

    # Progresso
    progresso_pct = (total_ton / META_TON * 100) if META_TON > 0 else 0

    # Por categoria
    por_categoria = defaultdict(float)
    for r in records:
        por_categoria[r.get("categoria", "N/I")] += r.get("peso_kg", 0)

    # Por estado
    por_estado = defaultdict(float)
    for r in records:
        por_estado[r.get("estado", "N/I")] += r.get("peso_kg", 0)

    # Por mês
    por_mes = defaultdict(float)
    for r in records:
        data_str = r.get("data", "")
        if len(data_str) >= 7:
            mes = data_str[:7]  # YYYY-MM
            por_mes[mes] += r.get("peso_kg", 0)

    # Municípios únicos
    municipios = set(f"{r.get('municipio','')}/{r.get('estado','')}" for r in records)

    return {
        "total_ton": round(total_ton, 2),
        "meta_ton": META_TON,
        "progresso_pct": round(progresso_pct, 1),
        "registros": len(records),
        "municipios_ativos": len(municipios),
        "por_categoria": dict(sorted(por_categoria.items(), key=lambda x: x[1], reverse=True)),
        "por_estado": dict(sorted(por_estado.items(), key=lambda x: x[1], reverse=True)),
        "evolucao_mensal": dict(sorted(por_mes.items())),
        "ultima_atualizacao": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    }


def print_bar(label: str, value: float, max_value: float, width: int = 40):
    """Imprime barra de progresso."""
    if max_value > 0:
        filled = int((value / max_value) * width)
    else:
        filled = 0
    bar = "█" * filled + "░" * (width - filled)
    pct = (value / max_value * 100) if max_value > 0 else 0
    print(f"  {label:20s} |{bar}| {pct:>5.1f}% ({value:>8.2f}/{max_value:.2f})")


def print_dashboard(kpis: Dict[str, Any]):
    """Imprime dashboard formatado."""
    print(f"\n{'═'*70}")
    print(f"  ♻  DASHBOARD RECYTEC - COLETA DE LIXO ELETRÔNICO")
    print(f"{'═'*70}")
    print(f"  Atualizado em: {kpis['ultima_atualizacao']}")
    print(f"{'─'*70}")

    # KPI Principal
    print(f"\n  📊 PROGRESSO GERAL")
    print_bar("Meta 425 ton", kpis["total_ton"], kpis["meta_ton"], 45)
    print(f"  Total coletado: {kpis['total_ton']:.2f} ton | Registros: {kpis['registros']} | Municípios: {kpis['municipios_ativos']}")

    # Por categoria
    print(f"\n  📦 POR CATEGORIA")
    for cat, kg in kpis["por_categoria"].items():
        ton = kg / 1000
        print(f"  {cat:20s}: {ton:>8.2f} ton")

    # Por estado
    print(f"\n  🗺  POR ESTADO")
    for est, kg in kpis["por_estado"].items():
        ton = kg / 1000
        print(f"  {est:5s}: {ton:>8.2f} ton")

    # Evolução mensal
    print(f"\n  📈 EVOLUÇÃO MENSAL (ton)")
    for mes, kg in kpis["evolucao_mensal"].items():
        ton = kg / 1000
        # Barra simples proporcional ao máximo mensal
        max_mensal = max((v/1000 for v in kpis["evolucao_mensal"].values()), default=1)
        bar_len = int((ton / max_mensal) * 30) if max_mensal > 0 else 0
        bar = "▓" * bar_len
        print(f"  {mes}: {ton:>6.2f} ton {bar}")

    print(f"\n{'═'*70}")


def export_html(kpis: Dict[str, Any], output_path: Path):
    """Exporta dashboard simples em HTML."""
    html = f"""<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <title>Dashboard Recytec</title>
    <style>
        body {{ font-family: Arial, sans-serif; margin: 20px; background: #f5f5f5; }}
        .container {{ max-width: 900px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }}
        h1 {{ color: #2e7d32; }}
        .kpi {{ display: flex; align-items: center; gap: 15px; margin: 15px 0; }}
        .kpi-label {{ width: 150px; font-weight: bold; }}
        .kpi-bar {{ flex: 1; height: 24px; background: #e0e0e0; border-radius: 12px; overflow: hidden; }}
        .kpi-fill {{ height: 100%; background: linear-gradient(90deg, #4caf50, #8bc34a); border-radius: 12px; transition: width 0.3s; }}
        .section {{ margin: 25px 0; }}
        table {{ width: 100%; border-collapse: collapse; }}
        th, td {{ padding: 8px; text-align: left; border-bottom: 1px solid #eee; }}
        th {{ background: #f5f5f5; color: #333; }}
        .progress {{ color: #2e7d32; font-weight: bold; }}
    </style>
</head>
<body>
    <div class="container">
        <h1>♻ Dashboard Recytec - Coleta de Lixo Eletrônico</h1>
        <p>Atualizado em: {kpis['ultima_atualizacao']}</p>

        <div class="section">
            <h2>📊 Progresso Geral</h2>
            <div class="kpi">
                <span class="kpi-label">Meta (425 ton)</span>
                <div class="kpi-bar"><div class="kpi-fill" style="width: {kpis['progresso_pct']}%"></div></div>
                <span class="progress">{kpis['total_ton']:.2f} ton ({kpis['progresso_pct']:.1f}%)</span>
            </div>
            <p>Registros: {kpis['registros']} | Municípios ativos: {kpis['municipios_ativos']}</p>
        </div>

        <div class="section">
            <h2>📦 Por Categoria</h2>
            <table>
                <tr><th>Categoria</th><th>Toneladas</th></tr>
                {''.join(f'<tr><td>{cat}</td><td>{kg/1000:.2f} ton</td></tr>' for cat, kg in kpis['por_categoria'].items())}
            </table>
        </div>

        <div class="section">
            <h2>🗺 Por Estado</h2>
            <table>
                <tr><th>Estado</th><th>Toneladas</th></tr>
                {''.join(f'<tr><td>{est}</td><td>{kg/1000:.2f} ton</td></tr>' for est, kg in kpis['por_estado'].items())}
            </table>
        </div>

        <div class="section">
            <h2>📈 Evolução Mensal</h2>
            <table>
                <tr><th>Mês</th><th>Toneladas</th></tr>
                {''.join(f'<tr><td>{mes}</td><td>{kg/1000:.2f} ton</td></tr>' for mes, kg in kpis['evolucao_mensal'].items())}
            </table>
        </div>
    </div>
</body>
</html>"""
    output_path.write_text(html, encoding="utf-8")


def main():
    import argparse

    parser = argparse.ArgumentParser(description="Dashboard Recytec")
    parser.add_argument("--data-dir", default=str(DATA_DIR), help="Diretório com dados")
    parser.add_argument("--html", help="Exportar para arquivo HTML")
    parser.add_argument("--json", action="store_true", help="Saída em JSON")

    args = parser.parse_args()

    records = load_all_data(Path(args.data_dir))
    kpis = compute_kpis(records)

    if args.json:
        print(json.dumps(kpis, ensure_ascii=False, indent=2))
    elif args.html:
        export_html(kpis, Path(args.html))
        print(f"Dashboard exportado para: {args.html}")
    else:
        print_dashboard(kpis)


if __name__ == "__main__":
    main()