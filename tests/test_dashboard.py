#!/usr/bin/env python3
"""
Testes unitários para dashboard.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent.parent / "scripts"))

import dashboard


def test_compute_kpis_empty():
    """Testa KPIs com dados vazios."""
    kpis = dashboard.compute_kpis([])
    assert kpis["total_ton"] == 0
    assert kpis["progresso_pct"] == 0
    assert kpis["registros"] == 0
    assert kpis["municipios_ativos"] == 0


def test_compute_kpis_with_data():
    """Testa KPIs com dados de exemplo."""
    records = [
        {"municipio": "Cuiabá", "estado": "MT", "categoria": "computadores", "peso_kg": 100000, "data": "2026-11-01"},
        {"municipio": "Cuiabá", "estado": "MT", "categoria": "celulares", "peso_kg": 50000, "data": "2026-11-15"},
        {"municipio": "Várzea Grande", "estado": "MT", "categoria": "computadores", "peso_kg": 200000, "data": "2026-10-20"},
        {"municipio": "São Paulo", "estado": "SP", "categoria": "tvs", "peso_kg": 150000, "data": "2026-11-10"},
    ]
    kpis = dashboard.compute_kpis(records)

    # Total: 500 toneladas
    assert kpis["total_ton"] == 500.0
    assert kpis["progresso_pct"] == round(500 / 425 * 100, 1)
    assert kpis["registros"] == 4
    assert kpis["municipios_ativos"] == 3

    # Por categoria
    assert kpis["por_categoria"]["computadores"] == 300000
    assert kpis["por_categoria"]["celulares"] == 50000
    assert kpis["por_categoria"]["tvs"] == 150000

    # Por estado
    assert kpis["por_estado"]["MT"] == 350000
    assert kpis["por_estado"]["SP"] == 150000

    # Evolução mensal
    assert "2026-11" in kpis["evolucao_mensal"]
    assert "2026-10" in kpis["evolucao_mensal"]
    assert kpis["evolucao_mensal"]["2026-11"] == 300000
    assert kpis["evolucao_mensal"]["2026-10"] == 200000


def test_compute_kpis_progress_over_100():
    """Testa progresso acima de 100%."""
    records = [
        {"municipio": "Cuiabá", "estado": "MT", "categoria": "computadores", "peso_kg": 500000, "data": "2026-11-01"},
    ]
    kpis = dashboard.compute_kpis(records)
    assert kpis["total_ton"] == 500.0
    assert kpis["progresso_pct"] > 100


if __name__ == "__main__":
    import pytest
    pytest.main([__file__, "-v"])