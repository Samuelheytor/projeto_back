#!/usr/bin/env python3
"""
Testes unitários para validar.py
"""

import json
import tempfile
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent.parent / "scripts"))

import validar


def test_validate_file_valid():
    """Testa validação de arquivo JSON válido."""
    valid_data = [
        {
            "coleta_id": "550e8400-e29b-41d4-a716-446655440000",
            "data": "2026-11-15",
            "municipio": "Cuiabá",
            "estado": "MT",
            "categoria": "computadores",
            "peso_kg": 150.5,
            "origem": "residencial",
            "destino": "ReciclaTech",
            "certificado_destinacao": "CERT-12345"
        }
    ]
    with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as f:
        json.dump(valid_data, f)
        temp_path = f.name

    try:
        result = validar.validate_file(Path(temp_path), "coleta")
        assert result["valido"] is True
        assert result["registros"] == 1
        assert len(result["erros_validacao"]) == 0
    finally:
        os.unlink(temp_path)


def test_validate_file_invalid_json():
    """Testa arquivo com JSON inválido."""
    with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as f:
        f.write("{ invalid json }")
        temp_path = f.name

    try:
        result = validar.validate_file(Path(temp_path), "coleta")
        assert result["valido"] is False
        assert "erro_json" in result
    finally:
        os.unlink(temp_path)


def test_validate_file_invalid_records():
    """Testa arquivo com registros inválidos."""
    invalid_data = [
        {
            "municipio": "Cuiabá",
            "estado": "MT"
            # Faltando campos obrigatórios
        }
    ]
    with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as f:
        json.dump(invalid_data, f)
        temp_path = f.name

    try:
        result = validar.validate_file(Path(temp_path), "coleta")
        assert result["valido"] is False
        assert len(result["erros_validacao"]) > 0
        assert result["registros"] == 1
    finally:
        os.unlink(temp_path)


if __name__ == "__main__":
    import pytest
    pytest.main([__file__, "-v"])