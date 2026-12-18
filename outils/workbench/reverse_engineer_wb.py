# -*- coding: utf-8 -*-
"""
II-4) Reverse engineering avec MySQL Workbench (sans clic), puis export du diagramme EER.

Équivaut à : Database > Reverse Engineer... (tables seulement) > placement sur un diagramme EER
> File > Export > Export as PNG / PDF, puis File > Save Model.

Lancement (Windows, Workbench fermé) :
    set WB_RE_SCHEMAS=dvdshop
    set WB_RE_OUT=C:\\chemin\\vers\\docs\\workbench\\dvdshop
    "C:\\Program Files\\MySQL\\MySQL Workbench 8.0\\MySQLWorkbench.exe" --run-script reverse_engineer_wb.py --quit-when-done

Variables d'environnement :
    WB_RE_SCHEMAS  schémas séparés par des virgules (ex. "client,boutique,stock")
    WB_RE_OUT      chemin de sortie sans extension (.pdf, .png, .mwb et .log sont ajoutés)
    WB_RE_USER / WB_RE_PASSWORD / WB_RE_HOST / WB_RE_PORT  (défaut : jpa_user / jpa_pass / 127.0.0.1 / 3306)
"""
import os
import traceback

import grt

SCHEMAS = [s.strip() for s in os.environ.get("WB_RE_SCHEMAS", "dvdshop").split(",") if s.strip()]
OUT = os.environ.get("WB_RE_OUT", os.path.join(os.path.expanduser("~"), "Desktop", "wb_reverse"))
USER = os.environ.get("WB_RE_USER", "jpa_user")
PASSWORD = os.environ.get("WB_RE_PASSWORD", "jpa_pass")
HOST = os.environ.get("WB_RE_HOST", "127.0.0.1")
PORT = int(os.environ.get("WB_RE_PORT", "3306"))

log_lines = []


def log(msg):
    log_lines.append(str(msg))
    with open(OUT + ".log", "w", encoding="utf-8") as f:
        f.write("\n".join(log_lines) + "\n")


def step(name, fn, *args):
    try:
        res = fn(*args)
        log("OK   %s -> %r" % (name, res))
        return True, res
    except Exception as e:
        log("FAIL %s : %s\n%s" % (name, e, traceback.format_exc()))
        return False, None


def main():
    log("Schémas : %s ; sortie : %s" % (SCHEMAS, OUT))

    # 1) Connexion (comme l'étape "Connection Options" de l'assistant)
    rdbms = grt.root.wb.rdbmsMgmt.rdbms[0]
    conn = grt.classes.db_mgmt_Connection()
    conn.name = "reverse-engineering"
    conn.driver = [d for d in rdbms.drivers if d.name == "MysqlNative"][0]
    conn.parameterValues["hostName"] = HOST
    conn.parameterValues["port"] = PORT
    conn.parameterValues["userName"] = USER
    conn.parameterValues["schema"] = ""
    conn.hostIdentifier = "Mysql@%s:%d" % (HOST, PORT)
    ok, _ = step("DbMySQLRE.connect", grt.modules.DbMySQLRE.connect, conn, PASSWORD)
    if not ok:
        return

    # 2) Reverse engineering des tables (sans vues, triggers ni routines)
    options = {"reverseEngineerTables": True, "reverseEngineerViews": False,
               "reverseEngineerTriggers": False, "reverseEngineerRoutines": False}
    ok, catalog = step("DbMySQLRE.reverseEngineer", grt.modules.DbMySQLRE.reverseEngineer,
                       conn, "def", SCHEMAS, options)
    grt.modules.DbMySQLRE.disconnect(conn)
    if not ok:
        return
    # Les références entre schémas laissent des schémas "stub" vides en double : on les retire
    for s in [s for s in catalog.schemata if len(s.tables) == 0 and len(s.views) == 0 and len(s.routines) == 0]:
        catalog.schemata.remove(s)
    for s in catalog.schemata:
        log("     schéma %s : %d tables, %d clés étrangères" % (
            s.name, len(s.tables), sum(len(t.foreignKeys) for t in s.tables)))

    # 3) Nouveau modèle EER contenant le catalogue obtenu
    ok, _ = step("Workbench.newDocument", grt.modules.Workbench.newDocument)
    if not ok:
        return
    model = grt.root.wb.doc.physicalModels[0]
    model.catalog = catalog
    catalog.owner = model
    log("     diagrammes avant : %d" % len(model.diagrams))

    # 4) Diagramme EER avec toutes les tables, puis mise en page automatique
    step("WbModel.createDiagramWithCatalog", grt.modules.WbModel.createDiagramWithCatalog, model, catalog)
    if len(model.diagrams) == 0:
        log("FAIL aucun diagramme créé")
        return
    diagram = model.diagrams[len(model.diagrams) - 1]
    diagram.name = "EER " + "+".join(SCHEMAS)
    log("     diagramme '%s' : %d figures" % (diagram.name, len(diagram.figures)))
    step("WbModel.autolayout", grt.modules.WbModel.autolayout, diagram)

    # 5) Exports (File > Export > Export as PNG / Export as Single-Page PDF)
    step("Workbench.activateDiagram", grt.modules.Workbench.activateDiagram, diagram)
    step("Workbench.exportDiagramToPng", grt.modules.Workbench.exportDiagramToPng, diagram, OUT + ".png")
    ok_pdf, _ = step("Workbench.exportPDF", grt.modules.Workbench.exportPDF, OUT + ".pdf")
    if not ok_pdf or not os.path.exists(OUT + ".pdf"):
        # Repli : impression du diagramme en PDF (pagination au format papier du modèle)
        step("WbPrinting.printToPDFFile", grt.modules.WbPrinting.printToPDFFile, diagram, OUT + ".pdf")
    step("Workbench.saveModelAs", grt.modules.Workbench.saveModelAs, OUT + ".mwb")
    for ext in (".png", ".pdf", ".mwb"):
        log("     %s : %s" % (ext, os.path.getsize(OUT + ext) if os.path.exists(OUT + ext) else "ABSENT"))
    log("FIN")


try:
    main()
except Exception as e:
    log("ERREUR INATTENDUE %s\n%s" % (e, traceback.format_exc()))
