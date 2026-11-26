#!/usr/bin/env python3
"""
Testes de validação dos arquivos de configuração contra schemas.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent.parent / "scripts"))

import validar


def test_municipios_config():
    """Testa config/municipios.json contra schema municipio."""
    config_path = Path(__file__).parent.parent / "config" / "municipios.json"
    with open(config_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    # O schema espera um objeto, mas o config tem {"municipios": [...]}
    # Vamos testar cada município individualmente
    for municipio in data["municipios"]:
        result = validar.validate_file.__wrapped__(validar, Path(config_path), "municipio")
        # Como o validate_file lê o arquivo inteiro, criamos um temp para cada
        import tempfile
        with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as tf:
            json.dump(municipio, tf)
            temp_path = tf.name
        try:
            result = validar.validate_file(Path(temp_path), "municipio")
            assert result["valido"], f"Município inválido: {municipio['nome']} - {result['erros_validacao']}"
        finally:
            import os
            os.unlink(temp_path)


def test_categorias_config():
    """Testa config/categorias.json contra schema categoria."""
    config_path = Path(__file__).parent.parent / "config" / "categorias.json"
    with open(config_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    for categoria in data["categorias"]:
        import tempfile, os
        with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as tf:
            json.dump(categoria, tf)
            temp_path = tf.name
        try:
            result = validar.validate_file(Path(temp_path), "categoria")
            assert result["valido"], f"Categoria inválida: {categoria['codigo']} - {result['erros_validacao']}"
        finally:
            os.unlink(temp_path)


def test_recicladores_config():
    """Testa config/recicladores.json contra schema reciclador."""
    config_path = Path(__file__).parent.parent / "config" / "recicladores.json"
    with open(config_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    for reciclador in data["recicladores"]:
        import tempfile, os
        with tempfile.NamedTemporaryFile(mode="w", suffix=".json", delete=False, encoding="utf-8") as tf:
            json.dump(reciclador, tf)
            temp_path = tf.name
        try:
            result = validar.validate_file(Path(temp_path), "reciclador")
            assert result["valido"], f"Reciclador inválido: {reciclador['nome']} - {result['erros_validacao']}"
        finally:
            os.unlink(temp_path)


def test_metas_config_structure():
    """Testa estrutura básica de config/metas.json."""
    config_path = Path(__file__).parent.parent / "config" / "metas.json"
    with open(config_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    assert "meta_global_ton" in data
    assert data["meta_global_ton"] == 425
    assert "periodo" in data
    assert "inicio" in data["periodo"]
    assert "fim" in data["periodo"]
    assert "metas_mensais_ton" in data
    assert "alertas" in data
    assert len(data["metas_mensais_ton"]) > 0


if __name__ == "__main__":
    import pytest
    pytest.main([__file__, "-v"])