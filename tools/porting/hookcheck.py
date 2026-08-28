#!/usr/bin/env python3
"""hookcheck.py - validate @Hook annotation targets against Yarn mappings.

Index mappings by INTERMEDIARY id (method_XXXXX / field_XXXXX) and check every
@Hook(method=..., desc=...) resolves on its target class. Target resolution:
explicit target=Foo.class -> @HookClass(Foo.class) -> first parameter type.

Inner classes: source uses dots (VertexConsumerProvider.Immediate), mappings use $
(...VertexConsumerProvider$Immediate); both are probed.

Verdicts:
  LIVE              method id + desc present on target class
  DESC-MISMATCH     id present, desc differs (signature changed -> hook won't bind)
  MOVED             id absent on target but present on another y11 class
  REMOVED           id on target in 1.21.4 but nowhere in y11
  UNVERIFIABLE      id not in either mapping subset (tiny-mapping named-subset gap)

Usage: hookcheck.py --mappings <y11 dir> [--y4 <y4 dir>] --sources <src dir>
"""
import argparse
import re
import sys
from pathlib import Path

HOOK_RE = re.compile(
    r"@Hook\((.*?)\)\s*\r?\n\s*(?:public|private|protected)\s+static\s+[\w<>\[\],.\s]+?\s+(\w+)\s*\(",
    re.S,
)
TARGET_RE = re.compile(r"target\s*=\s*([\w.$]+)\.class")
METHOD_RE = re.compile(r'method\s*=\s*"([^"]+)"')
DESC_RE = re.compile(r'desc\s*=\s*"([^"]*)"')
FIRSTPARAM_RE = re.compile(r"\(\s*([\w.$]+)\s+\w+\s*[,)]")
HOOKCLASS_RE = re.compile(r"@HookClass\(([\w.$]+)\.class\)")
IMPORT_RE = re.compile(r"import\s+(?:static\s+)?([\w.]+)\s*;")


def load(root):
    """FQ($-style, dot-for-pkg) -> {'methods': {id: set(descs)}, 'fields': {id: desc}};
    plus flat {id: set(classFQ)} for existence-anywhere checks."""
    classes = {}
    anywhere = {"m": {}, "f": {}}
    for path in Path(root).rglob("*.mapping"):
        stack = []
        for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
            if not line.strip():
                continue
            indent = len(line) - len(line.lstrip("\t"))
            s = line.strip()
            if s.startswith("CLASS "):
                parts = s.split()
                while stack and stack[-1][0] >= indent:
                    stack.pop()
                named = parts[-1]
                if stack and "$" not in named and "/" not in named:
                    full = stack[-1][1] + "$" + named
                else:
                    full = named
                full = full.replace("/", ".")
                stack.append((indent, full))
                classes.setdefault(full, {"methods": {}, "fields": {}})
            elif s.startswith("METHOD ") or s.startswith("FIELD "):
                parts = s.split()
                kind = "methods" if s.startswith("METHOD") else "fields"
                flat = "m" if kind == "methods" else "f"
                if len(parts) >= 4:
                    mid, desc = parts[1], parts[3]
                elif len(parts) == 3:
                    mid, desc = parts[1], parts[2]
                else:
                    continue
                if not (kind == "methods" and len(parts) < 4) and not mid.startswith(("method_", "field_", "<init>", "<clinit>")):
                    continue  # named-only row has no intermediary
                if stack:
                    cls = classes[stack[-1][1]]
                    if kind == "methods":
                        cls["methods"].setdefault(mid, set()).add(desc)
                    else:
                        cls["fields"][mid] = desc
                    anywhere[flat].setdefault(mid, set()).add(stack[-1][1])
    return classes, anywhere


def class_candidates(fq_dotted):
    """net.a.B.C -> [net.a.B$C, net.a.B.C] (mappings use $ for inners)."""
    fq = fq_dotted
    cands = [fq]
    # replace the LAST dot-chain that could be an inner class
    for i in range(fq.count(".")):
        parts = fq.split(".")
        cands.append(".".join(parts[: len(parts) - 1 - i]) + "$" + ".".join(parts[len(parts) - 1 - i:]))
    return list(dict.fromkeys(cands))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mappings", required=True)
    ap.add_argument("--y4", default="")
    ap.add_argument("--sources", required=True)
    args = ap.parse_args()

    y11, anywhere11 = load(args.mappings)
    y4, anywhere4 = (load(args.y4) if args.y4 else ({}, {"m": {}, "f": {}}))
    src = Path(args.sources)

    stats = {"LIVE": 0, "DESC-MISMATCH": 0, "MOVED": 0, "REMOVED": 0, "UNVERIFIABLE": 0, "NOCLASS": 0}
    rows = []
    for f in sorted(src.rglob("*.java")):
        text = f.read_text(encoding="utf-8", errors="replace")
        pkg_m = re.search(r"package\s+([\w.]+)\s*;", text)
        pkg = pkg_m.group(1) if pkg_m else ""
        imports = {im.group(1).rsplit(".", 1)[-1]: im.group(1) for im in IMPORT_RE.finditer(text)}
        hookclass = None
        hc_m = HOOKCLASS_RE.search(text)
        if hc_m:
            hookclass = hc_m.group(1)
        for hm in HOOK_RE.finditer(text):
            ann, hookname = hm.group(1), hm.group(2)
            method_m = METHOD_RE.search(ann)
            if not method_m:
                continue
            mid = method_m.group(1)
            desc = (DESC_RE.search(ann) or type("x", (), {"group": lambda s, n: ""})()).group(1)
            tgt_m = TARGET_RE.search(ann)
            sig_m = FIRSTPARAM_RE.search(text[hm.end():hm.end() + 400])
            tname = None
            if tgt_m:
                tname = tgt_m.group(1)
            elif hookclass:
                tname = hookclass
            elif sig_m:
                tname = sig_m.group(1)
            if tname is None or tname == "void":
                verdict = "UNVERIFIABLE"
                note = "target unresolved"
            else:
                fq = imports.get(tname, (pkg + "." + tname) if pkg else tname)
                cands = [c for c in class_candidates(fq) if c in y11]
                line = text[:hm.start()].count("\n") + 1
                if not cands:
                    cands4 = [c for c in class_candidates(fq) if c in y4]
                    verdict = "NOCLASS"
                    note = f"class {fq} not in y11 subset" + (" (in y4!)" if cands4 else "")
                else:
                    descs = set()
                    for c in cands:
                        descs |= y11[c]["methods"].get(mid, set())
                    if not descs:
                        if mid in anywhere11["m"]:
                            where = sorted(anywhere11["m"][mid])
                            verdict = "MOVED"
                            note = f"{mid} now on {where[:3]}"
                        elif mid in anywhere4["m"]:
                            verdict = "REMOVED"
                            note = f"{mid} was 1.21.4 {sorted(anywhere4['m'][mid])[:2]}, absent in y11"
                        else:
                            verdict = "UNVERIFIABLE"
                            note = "id not in either subset"
                    elif desc and desc not in descs:
                        verdict = "DESC-MISMATCH"
                        note = f"{mid} descs={sorted(descs)}"
                    else:
                        verdict = "LIVE"
                        note = ""
                line = text[:hm.start()].count("\n") + 1
            stats[verdict] += 1
            if verdict != "LIVE":
                rows.append(f"{f}:{line}: {hookname} -> {mid} {desc} :: {verdict}: {note}")

    print(f"[hookcheck] " + " ".join(f"{k}={v}" for k, v in stats.items()))
    for r in rows:
        print(r)


if __name__ == "__main__":
    main()
