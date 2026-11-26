#!/usr/bin/env python3
"""
Testes unitários para importar_dados.py
"""

import json
import tempfile
import os
import sys
from pathlib import Path

# Adiciona scripts ao path
sys.path.insert(0, str(Path(__file__).parent.parent / "scripts"))

import importar_dados


def test_validate_record_valid():
    """Testa validação de registro válido."""
    record = {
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
    errors = importar_dados.validate_record(record, "coleta")
    assert len(errors) == 0, f"Registro válido não deveria ter erros: {errors}"


def test_validate_record_invalid_missing_fields():
    """Testa validação com campos obrigatórios faltando."""
    record = {
        "municipio": "Cuiabá",
        "estado": "MT"
    }
    errors = importar_dados.validate_record(record, "coleta")
    assert len(errors) > 0, "Registro incompleto deveria ter erros"
    # Verifica que campos obrigatórios aparecem nos erros
    error_fields = " ".join(errors)
    assert "coleta_id" in error_fields
    assert "data" in error_fields


def test_validate_record_invalid_peso():
    """Testa validação de peso inválido."""
    record = {
        "coleta_id": "550e8400-e29b-41d4-a716-446655440000",
        "data": "2026-11-15",
        "municipio": "Cuiabá",
        "estado": "MT",
        "categoria": "computadores",
        "peso_kg": -10,  # Inválido: negativo
        "origem": "residencial",
        "destino": "ReciclaTech",
        "certificado_destinacao": "CERT-12345"
    }
    errors = importar_dados.validate_record(record, "coleta")
    assert len(errors) > 0, "Peso negativo deveria gerar erro"


def test_validate_record_invalid_categoria():
    """Testa validação de categoria inválida."""
    record = {
        "coleta_id": "550e8400-e29b-41d4-a716-446655440000",
        "data": "2026-11-15",
        "municipio": "Cuiabá",
        "estado": "MT",
        "categoria": "geladeiras",  # Não está no enum
        "peso_kg": 100,
        "origem": "residencial",
        "destino": "ReciclaTech",
        "certificado_destinacao": "CERT-12345"
    }
    errors = importar_dados.validate_record(record, "coleta")
    assert len(errors) > 0, "Categoria inválida deveria gerar erro"


def test_validate_record_invalid_estado():
    """Testa validação de estado inválido (não 2 letras maiúsculas)."""
    record = {
        "coleta_id": "550e8400-e29b-41d4-a716-446655440000",
        "data": "2026-11-15",
        "municipio": "Cuiabá",
        "estado": "Mt",  # Deveria ser MT
        "categoria": "computadores",
        "peso_kg": 100,
        "origem": "residencial",
        "destino": "ReciclaTech",
        "certificado_destinacao": "CERT-12345"
    }
    errors = importar_dados.validate_record(record, "coleta")
    assert len(errors) > 0, "Estado com lowercase deveria gerar erro"


def test_read_csv():
    """Testa leitura de CSV."""
    csv_content = """coleta_id,data,municipio,estado,categoria,peso_kg,origem,destino,certificado_destinacao
550e8400-e29b-41d4-a716-446655440000,2026-11-15,Cuiabá,MT,computadores,150.5,residencial,ReciclaTech,CERT-12345
550e8400-e29b-41d4-a716-446655440001,2026-11-16,Várzea Grande,MT,celulares,25.3,comercial,GreenCycle,CERT-12346
"""
    with tempfile.NamedTemporaryFile(mode="w", suffix=".csv", delete=False, encoding="utf-8") as f:
        f.write(csv_content)
        temp_path = f.name

    try:
        records = importar_dados.read_csv(Path(temp_path))
        assert len(records) == 2
        assert records[0]["municipio"] == "Cuiabá"
        assert records[1]["categoria"] == "celulares"
    finally:
        os.unlink(temp_path)


def test_read_json():
    """Testa leitura de JSON."""
    json_data = [
        {"coleta_id": "550e8400-e29b-41d4-a716-446655440000", "municipio": "Cuiabá"},
        {"coleta_id": "550e8400-e29b-41d4-a716-446655440001", "municipio": "Várzea Grande"}
    ]
    with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as f:
        json.dump(json_data, f)
        temp_path = f.name

    try:
        records = importar_dados.read_json(Path(temp_path))
        assert len(records) == 2
        assert records[0]["municipio"] == "Cuiabá"
    finally:
        os.unlink(temp_path)


def test_import_file_csv():
    """Testa importação completa de arquivo CSV válido."""
    csv_content = """coleta_id,data,municipio,estado,categoria,peso_kg,origem,destino,certificado_destinacao
550e8400-e29b-41d4-a716-446655440000,2026-11-15,Cuiabá,MT,computadores,150.5,residencial,ReciclaTech,CERT-12345
550e8400-e29b-41d4-a716-446655440001,2026-11-16,Várzea Grande,MT,celulares,25.3,comercial,GreenCycle,CERT-12346
"""
    with tempfile.NamedTemporaryFile(mode="w", suffix=".csv", delete=False, encoding="utf-8") as f:
        f.write(csv_content)
        temp_path = f.name

    with tempfile.TemporaryDirectory() as tmpdir:
        try:
            result = importar_dados.import_file(Path(temp_path), "coleta", Path(tmpdir))
            assert result["total_registros"] == 2
            assert result["validos"] == 2
            assert result["invalidos"] == 0
            assert Path(result["arquivo_saida"]).exists()
        finally:
            os.unlink(temp_path)


if __name__ == "__main__":
    import pytest
    pytest.main([__file__, "-v"])