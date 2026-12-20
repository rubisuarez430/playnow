#!/usr/bin/env python3
"""Builds database/playnow.sql from the migrations V1, V2, V3...

The complete script creates the database from zero (for pgAdmin or Neon's SQL editor)
and records the migrations in schema_history with the same checksum the application
calculates, so the application does not apply them again when it starts.

Usage:  python3 tools/build_db_script.py
"""
import re
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MIGRATIONS = ROOT / "backend/src/main/resources/db/migration"
OUTPUT = ROOT / "database/playnow.sql"

HEADER = """-- =============================================================
-- PlayNow - Online auction platform
-- Complete PostgreSQL script: schema, audit log, rules and sample data
-- =============================================================
-- GENERATED FILE: do not edit it by hand. It is built from
-- backend/src/main/resources/db/migration with tools/build_db_script.py
--
-- WARNING: it deletes the PlayNow tables and creates them again.
-- The application also creates and updates the database by itself
-- (migrations), so this script is only needed to start from zero.
-- Sample data dates are relative to now(), so auctions are active
-- whenever the script is loaded. Times are stored in Colombia time.
SET TIME ZONE 'America/Bogota';

DROP VIEW IF EXISTS v_auction_summary CASCADE;
DROP TABLE IF EXISTS schema_history, audit_log_archive, audit_log, product_images, ai_suggestions,
    notifications, bids, auctions, products, users CASCADE;
DROP FUNCTION IF EXISTS fn_audit_changes(), fn_set_updated_at(), fn_validate_bid(),
    fn_protect_audit_log(), fn_archive_audit_log(integer) CASCADE;

-- Tables of the previous schema version (Spanish names), no longer used
DROP TABLE IF EXISTS sugerencia_ia, notificacion, puja, subasta, producto, usuario CASCADE;
"""

HISTORY = """
-- =============================================================
-- Migration history (the application reads it when it starts)
-- =============================================================
CREATE TABLE schema_history (
    version      INTEGER      PRIMARY KEY,
    description  VARCHAR(200) NOT NULL,
    checksum     BIGINT       NOT NULL,
    type         VARCHAR(20)  NOT NULL,
    installed_at TIMESTAMP    NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota')
);
"""


def checksum(sql: str) -> int:
    """Same calculation as MigrationRunner.checksumOf: CRC32 of the text with LF line endings."""
    return zlib.crc32(sql.replace("\r\n", "\n").encode("utf-8")) & 0xFFFFFFFF


def main() -> None:
    pattern = re.compile(r"V(\d+)__(.+)\.sql")
    files = sorted((f for f in MIGRATIONS.iterdir() if pattern.fullmatch(f.name)),
                   key=lambda f: int(pattern.fullmatch(f.name).group(1)))
    parts = [HEADER]
    rows = []
    for file in files:
        version, name = pattern.fullmatch(file.name).groups()
        sql = file.read_text(encoding="utf-8")
        parts.append(f"\n-- >>>>> Migration {file.name}\n{sql.rstrip()}\n")
        rows.append(f"    ({int(version)}, '{name.replace('_', ' ')}', {checksum(sql)}, 'applied')")
    parts.append(HISTORY)
    parts.append("INSERT INTO schema_history (version, description, checksum, type) VALUES\n" + ",\n".join(rows) + ";\n")
    OUTPUT.write_text("".join(parts), encoding="utf-8", newline="\n")
    print(f"{OUTPUT.relative_to(ROOT)}: {len(files)} migrations")


if __name__ == "__main__":
    main()
