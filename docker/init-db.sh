#!/usr/bin/env bash
set -euo pipefail

DB_HOST="${DB_SERVER:-sqlserver}"
DB_PORT="${DB_PORT:-1433}"
DB_USER="${DB_USERNAME:-sa}"
DB_PASS="${DB_PASSWORD:-Bboytqa1@}"

SQLCMD=""
SQLCMD_OPTS=()
if [ -x /opt/mssql-tools18/bin/sqlcmd ]; then
    SQLCMD="/opt/mssql-tools18/bin/sqlcmd"
    SQLCMD_OPTS=(-C)
elif [ -x /opt/mssql-tools/bin/sqlcmd ]; then
    SQLCMD="/opt/mssql-tools/bin/sqlcmd"
elif command -v sqlcmd >/dev/null 2>&1; then
    SQLCMD="$(command -v sqlcmd)"
    SQLCMD_OPTS=(-C)
else
    echo "ERROR: sqlcmd not found in container"
    exit 1
fi

echo "Waiting for SQL Server at ${DB_HOST}:${DB_PORT}..."
for i in $(seq 1 60); do
    if "$SQLCMD" "${SQLCMD_OPTS[@]}" -S "${DB_HOST},${DB_PORT}" -U "${DB_USER}" -P "${DB_PASS}" -Q "SELECT 1" -b >/dev/null 2>&1; then
        echo "SQL Server is ready."
        break
    fi
    if [ "$i" -eq 60 ]; then
        echo "ERROR: Timed out waiting for SQL Server."
        exit 1
    fi
    sleep 2
done

EXISTS=$("$SQLCMD" "${SQLCMD_OPTS[@]}" -S "${DB_HOST},${DB_PORT}" -U "${DB_USER}" -P "${DB_PASS}" -h -1 -W -Q "SET NOCOUNT ON; IF DB_ID(N'LibraryDB') IS NOT NULL AND OBJECT_ID(N'LibraryDB.dbo.USERS', N'U') IS NOT NULL SELECT 1 ELSE SELECT 0" | tr -d '[:space:]')

if [ "$EXISTS" = "1" ]; then
    echo "Database LibraryDB already exists."
    HAS_IMAGE_COL=$("$SQLCMD" "${SQLCMD_OPTS[@]}" -S "${DB_HOST},${DB_PORT}" -U "${DB_USER}" -P "${DB_PASS}" -h -1 -W -Q "SET NOCOUNT ON; IF COL_LENGTH(N'LibraryDB.dbo.BOOK', N'ImageUrl') IS NOT NULL SELECT 1 ELSE SELECT 0" | tr -d '[:space:]')
    if [ "$HAS_IMAGE_COL" != "1" ]; then
        echo "Migrating LibraryDB (adding BOOK.ImageUrl and 48 sample books) from /init/script_update_books.sql..."
        "$SQLCMD" "${SQLCMD_OPTS[@]}" -S "${DB_HOST},${DB_PORT}" -U "${DB_USER}" -P "${DB_PASS}" -b -i /init/script_update_books.sql
        echo "Database LibraryDB migrated successfully."
    else
        echo "Schema is up to date. Skipping init scripts."
    fi
else
    echo "Initializing LibraryDB from /init/script.sql..."
    "$SQLCMD" "${SQLCMD_OPTS[@]}" -S "${DB_HOST},${DB_PORT}" -U "${DB_USER}" -P "${DB_PASS}" -b -i /init/script.sql
    echo "Database LibraryDB initialized successfully."
fi
