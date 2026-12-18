"""
II-4) Reverse engineering d'une base MySQL vers un diagramme entité-relation Mermaid.

Lit information_schema (tables, colonnes, clés primaires/étrangères/uniques) et écrit un fichier .mmd.
Usage :
    python gen_er.py <sortie.mmd> <base1> [<base2> ...]
La connexion utilise le login-path MySQL "local" (mysql_config_editor) ou les variables
MYSQL_USER / MYSQL_PASSWORD.
"""
import os
import subprocess
import sys

MYSQL = os.environ.get("MYSQL_BIN", r"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe")


def query(sql):
    if os.environ.get("MYSQL_USER"):
        auth = ["-u", os.environ["MYSQL_USER"], "-p" + os.environ.get("MYSQL_PASSWORD", "")]
    else:
        auth = ["--login-path=local"]
    out = subprocess.run([MYSQL, *auth, "-N", "-B", "-e", sql],
                         capture_output=True, text=True, encoding="utf-8", check=True).stdout
    return [line.split("\t") for line in out.splitlines() if line]


def main():
    out_file, dbs = sys.argv[1], sys.argv[2:]
    multi = len(dbs) > 1
    in_list = ",".join(f"'{d}'" for d in dbs)

    def ident(schema, table):
        return f"{schema}_{table}" if multi else table

    tables = query(f"""SELECT TABLE_SCHEMA, TABLE_NAME FROM information_schema.TABLES
                       WHERE TABLE_SCHEMA IN ({in_list}) AND TABLE_TYPE='BASE TABLE'
                       ORDER BY TABLE_SCHEMA, TABLE_NAME""")
    cols = query(f"""SELECT TABLE_SCHEMA, TABLE_NAME, COLUMN_NAME, DATA_TYPE, IFNULL(CHARACTER_MAXIMUM_LENGTH,''),
                            IS_NULLABLE, COLUMN_KEY
                     FROM information_schema.COLUMNS WHERE TABLE_SCHEMA IN ({in_list})
                     ORDER BY TABLE_SCHEMA, TABLE_NAME, ORDINAL_POSITION""")
    fks = query(f"""SELECT k.TABLE_SCHEMA, k.TABLE_NAME, k.COLUMN_NAME,
                           k.REFERENCED_TABLE_SCHEMA, k.REFERENCED_TABLE_NAME
                    FROM information_schema.KEY_COLUMN_USAGE k
                    WHERE k.TABLE_SCHEMA IN ({in_list}) AND k.REFERENCED_TABLE_NAME IS NOT NULL
                    ORDER BY 1, 2, 3""")
    table_set = {(s, t) for s, t in tables}
    fk_cols = {(s, t, c) for s, t, c, _, _ in fks}
    nullable = {(s, t, c): n == "YES" for s, t, c, _, _, n, _ in cols}
    unique = {(s, t, c) for s, t, c, _, _, _, k in cols if k == "UNI"}

    lines = ["erDiagram"]
    for s, t in tables:
        label = f'["{s}.{t}"]' if multi else ""
        lines.append(f"    {ident(s, t)}{label} {{")
        for cs, ct, c, typ, length, _, key in cols:
            if (cs, ct) != (s, t):
                continue
            typ = f"{typ}({length})" if typ in ("varchar", "char") and length else typ
            marks = []
            if key == "PRI":
                marks.append("PK")
            if (s, t, c) in fk_cols:
                marks.append("FK")
            if key == "UNI":
                marks.append("UK")
            lines.append(f"        {typ} {c} {','.join(marks)}".rstrip())
        lines.append("    }")

    for s, t, c, rs, rt in fks:
        if (rs, rt) not in table_set:
            continue
        child_card = "o|" if (s, t, c) in unique else "o{"
        parent_card = "|o" if nullable[(s, t, c)] else "||"
        lines.append(f'    {ident(rs, rt)} {parent_card}--{child_card} {ident(s, t)} : "{c}"')

    with open(out_file, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print(f"{out_file}: {len(tables)} tables, {len(fks)} clés étrangères")


if __name__ == "__main__":
    main()
