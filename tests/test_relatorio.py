#!/usr/bin/env python3
"""
Testes unitários para relatorio_mensal.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent.parent / "scripts"))

import relatorio_mensal


def test_filter_by_month():
    """Testa filtro por mês."""
    records = [
        {"data": "2026-11-01", "peso_kg": 100},
        {"data": "2026-11-15", "peso_kg": 200},
        {"data": "2026-10-20", "peso_kg": 50},
        {"data": "2026-12-01", "peso_kg": 300},
    ]
    filtered = relatorio_mensal.filter_by_month(records, "2026-11")
    assert len(filtered) == 2
    assert all(r["data"].startswith("2026-11") for r in filtered)


def test_generate_report_empty():
    """Testa geração de relatório vazio."""
    report = relatorio_mensal.generate_report([], "2026-11")
    assert report["periodo"] == "2026-11"
    assert report["total_kg"] == 0
    assert report["registros"] == 0


def test_generate_report_with_data():
    """Testa geração de relatório com dados."""
    records = [
        {"municipio": "Cuiabá", "estado": "MT", "categoria": "computadores", "peso_kg": 100, "origem": "residencial"},
        {"municipio": "Cuiabá", "estado": "MT", "categoria": "celulares", "peso_kg": 50, "origem": "comercial"},
        {"municipio": "Várzea Grande", "estado": "MT", "categoria": "computadores", "peso_kg": 200, "origem": "residencial"},
    ]
    report = relatorio_mensal.generate_report(records, "2026-11")

    assert report["periodo"] == "2026-11"
    assert report["total_kg"] == 350
    assert report["total_ton"] == 0.35
    assert report["registros"] == 3

    # Verifica agregação por município
    assert "Cuiabá (MT)" in report["por_municipio"]
    assert report["por_municipio"]["Cuiabá (MT)"] == 150
    assert report["por_municipio"]["Várzea Grande (MT)"] == 200

    # Verifica agregação por categoria
    assert report["por_categoria"]["computadores"] == 300
    assert report["por_categoria"]["celulares"] == 50

    # Verifica agregação por origem
    assert report["por_origem"]["residencial"] == 300
    assert report["por_origem"]["comercial"] == 50

    # Verifica top 10
    assert len(report["top_10_municipios"]) == 2
    assert report["top_10_municipios"][0][0] == "Várzea Grande (MT)"


if __name__ == "__main__":
    import pytest
    pytest.main([__file__, "-v"])