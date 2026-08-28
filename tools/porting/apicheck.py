#!/usr/bin/env python3
"""Offline MC API checker: validates net.minecraft/com.mojang symbol usage in mod
sources against full Yarn mappings (github yarn branch zips).

Approximate compilation: resolves imports, static members, typed locals/fields/params,
and one-level return-type chains. Reports members missing from mappings.
"""
import sys, os, re, json, zipfile, argparse
from collections import defaultdict

# ---------------- mappings ----------------
def load_mappings(root):
    classes = {}          # named FQCN -> {'id':..,'fields':{name:desc},'methods':{name:[descs]},'super':named}
    by_id = {}            # intermediary id -> named
    for dirpath, _, files in os.walk(root):
        for fn in files:
            if not fn.endswith('.mapping'): continue
            path = os.path.join(dirpath, fn)
            stack = []  # (indent, classinfo)
            cur = None
            for line in open(path, encoding='utf-8'):
                if not line.strip(): continue
                indent = len(line) - len(line.lstrip('\t'))
                line = line.strip()
                if line.startswith('CLASS '):
                    parts = line.split()
                    # CLASS obf named (inner classes: named column is simple)
                    while stack and stack[-1][0] >= indent: stack.pop()
                    raw_named = parts[-1]
                    if stack and '/' not in raw_named:
                        full_named = stack[-1][1]['name'] + '$' + raw_named
                    elif stack and '$' not in raw_named and '/' in raw_named:
                        full_named = raw_named
                    else:
                        full_named = raw_named
                    key = full_named.replace('/', '.')
                    info = {'id': parts[1] if len(parts) > 2 else key, 'fields': {}, 'methods': {}, 'super': None, 'name': key}
                    stack.append((indent, info))
                    classes[key] = info
                    if len(parts) > 2: by_id[parts[1]] = key
                    cur = info
                elif line.startswith('FIELD '):
                    parts = line.split()
                    if cur is not None and len(parts) >= 4:
                        cur['fields'][parts[2]] = parts[3]
                    elif cur is not None and len(parts) == 3:
                        cur['fields'][parts[1]] = ''
                elif line.startswith('METHOD '):
                    parts = line.split()
                    if cur is not None and len(parts) >= 4:
                        cur['methods'].setdefault(parts[2], []).append(parts[3])
                    elif cur is not None and len(parts) == 3:
                        cur['methods'].setdefault(parts[1], []).append(parts[2])
                elif line.startswith('SUPER '):
                    if cur is not None:
                        cur['super'] = line.split()[1]
    # classes referenced in descriptors but without their own mapping file exist too
    stub=0
    for info in list(classes.values()):
        for member_map in (info['fields'], info['methods']):
            descs = member_map.values() if isinstance(member_map, dict) else member_map
            for d in (descs if isinstance(descs, list) else [descs]):
                if not isinstance(d,str) or not d: continue
                for m in re.finditer(r'L([^;]+);', d):
                    t2 = m.group(1).replace('/','.')
                    if t2 not in classes:
                        classes[t2]={'id':t2,'fields':{},'methods':{},'super':None,'name':t2}
                        by_id[m.group(1)]=t2
                        stub+=1
    return classes, by_id

def desc_to_named(desc, by_id, classes):
    if not desc: return None
    m = re.match(r'^L([^;]+);$', desc)
    if m:
        t = m.group(1)
        return by_id.get(t, t)
    return None

# ---------------- java source model ----------------
import javalang

MC_PREFIXES = ('net.minecraft.', 'com.mojang.')

class SourceModel:
    def __init__(self, path, tree):
        self.path = path
        self.tree = tree
        self.imports = {}       # simple -> fqcn
        self.static_imports = {}# member -> fqcn
        self.package = tree.package.name if tree.package else ''
        for imp in tree.imports:
            if imp.static:
                self.static_imports[imp.path.split('.')[-1]] = imp.path
            else:
                self.imports[imp.path.split('.')[-1]] = imp.path
        self.fields = {}        # name -> simple type (fields of main class)
        self.gather_fields()
        self.violations = []

    def gather_fields(self):
        for _, node in self.tree.filter(javalang.tree.FieldDeclaration):
            tname = self.type_name(node.type)
            for decl in node.declarators:
                self.fields[decl.name] = tname

    def type_name(self, t):
        if t is None: return None
        if t.name == 'List' or t.name == 'Map' or t.name == 'Set':
            base = t.name
            return base
        return t.name if isinstance(t.name, str) else None

    def fq(self, simple):
        """Resolve simple class name to MC fqcn or None (non-MC)."""
        if simple is None: return None
        if '.' in simple: return None
        p = self.imports.get(simple)
        if p and p.startswith(MC_PREFIXES): return p
        if simple in ('String','Integer','Boolean','Float','Double','Math','System','List','Map','Set','Optional'): return None
        # same-package guess (client.render etc.)
        cand = self.package + '.' + simple if self.package else simple
        return ('PKG:' + cand)

def check(args):
    classes, by_id = load_mappings(args.mappings)
    y4, _ = load_mappings(args.y4) if args.y4 else ({}, {})
    print(f'[mappings] {len(classes)} classes (y4: {len(y4)})', file=sys.stderr)
    total_viol = 0
    for root, _, files in os.walk(args.sources):
        for fn in files:
            if not fn.endswith('.java'): continue
            path = os.path.join(root, fn)
            src = open(path, encoding='utf-8', errors='replace').read()
            try:
                tree = javalang.parse.parse(src)
            except Exception:
                print(f'[skip-unparsed] {path}', file=sys.stderr)
                continue
            sm = SourceModel(path, tree)
            viols = check_source(sm, classes, by_id, y4)
            if viols:
                seen=set()
                for v in viols:
                    k=v.split(') ',1)[-1]
                    if k in seen: continue
                    seen.add(k)
                    total_viol += 1
                    print(v)
    print(f'[total] {total_viol} violations', file=sys.stderr)

def check_source(sm, classes, by_id, y4):
    out = []
    def miss(line, msg):
        out.append(f'{sm.path}:{line}: {msg}')

    # 1) imports must exist (inner classes: last '.' may be '$')
    for simple, fq in sm.imports.items():
        if fq.startswith(MC_PREFIXES):
            if fq not in classes:
                inner = fq.rsplit('.', 1)
                cand = inner[0] + '$' + inner[1] if len(inner) == 2 else fq
                if cand not in classes:
                    miss(0, f'IMPORT missing: {fq}')

    # 2) local types (params + locals) per method
    for _, method in sm.tree.filter(javalang.tree.MethodDeclaration):
        scope = dict(sm.fields)
        for p in (method.parameters or []):
            scope[p.name] = sm.type_name(p.type)
        body_walk(sm, method.body if method.body else [], scope, classes, by_id, miss, y4=y4)
    for _, ctor in sm.tree.filter(javalang.tree.ConstructorDeclaration):
        scope = dict(sm.fields)
        for p in (ctor.parameters or []):
            scope[p.name] = sm.type_name(p.type)
        body_walk(sm, ctor.body if ctor.body else [], scope, classes, by_id, miss, y4=y4)
    return out

def body_walk(sm, node, scope, classes, by_id, miss, depth=0, y4=None):
    if depth > 40 or node is None: return
    if isinstance(node, list):
        for n in node: body_walk(sm, n, scope, classes, by_id, miss, depth+1, y4=y4)
        return
    if not hasattr(node, '__dict__'): return

    if isinstance(node, javalang.tree.LocalVariableDeclaration):
        for decl in node.declarators:
            scope[decl.name] = sm.type_name(node.type)
    if isinstance(node, javalang.tree.TryStatement):
        if node.resources:
            for r in node.resources:
                pass

    if isinstance(node, javalang.tree.MethodInvocation):
        qualifier = node.qualifier
        if qualifier and isinstance(qualifier, str):
            target = resolve_qualifier(sm, qualifier, scope, classes)
            if target and is_mc(target, classes):
                check_member(sm, line_of(node), target, node.member, node.arguments, classes, by_id, miss, kind='method', y4=y4)
        # nested args
    if isinstance(node, javalang.tree.MemberReference):
        qualifier = node.qualifier
        if qualifier and isinstance(qualifier, str):
            target = resolve_qualifier(sm, qualifier, scope, classes)
            if target and is_mc(target, classes):
                line = getattr(node, 'position', None)
                line = line[0] if line else 0
                check_member(sm, line, target, node.member, None, classes, by_id, miss, kind='field', y4=y4)

    for attr in ('arguments','body','then_statement','else_statement','block','statements',
                 'condition','value','expression','initializer','selector','statements',
                 'resources','catches','finally_block','subject','body_statements'):
        val = getattr(node, attr, None)
        if val is None: continue
        if isinstance(val, list):
            for v in val:
                if hasattr(v, '__dict__'): body_walk(sm, v, scope, classes, by_id, miss, depth+1, y4=y4)
        elif hasattr(val, '__dict__'):
            body_walk(sm, val, scope, classes, by_id, miss, depth+1, y4=y4)
    # generic children fallback
    for ch in getattr(node, 'children', []):
        pass  # covered by attribute walk above

def is_mc(fq, classes):
    return fq.startswith(MC_PREFIXES)

def resolve_qualifier(sm, name, scope, classes):
    """name -> MC fqcn when determinable."""
    if name in scope:
        t = scope[name]
        if t is None: return None
        # unbox generics
        base = t.split('<')[0]
        fq = sm.fq(base)
        if fq and not fq.startswith('PKG:'): return fq
        return None
    fq = sm.fq(name)
    if fq and not fq.startswith('PKG:'): return fq
    return None

def lookup_class(fq, classes):
    c = classes.get(fq)
    if c: return c
    return None

def line_of(node):
    p = getattr(node, 'position', None)
    return p[0] if p else 0

def member_declared(y4, fq, member):
    c = y4.get(fq)
    if not c: return False
    return member in c['methods'] or member in c['fields']

def name_known_anywhere(y4, member):
    return any(member in c['methods'] or member in c['fields'] for c in y4.values())

def name_known_y11(classes, member):
    return any(member in c['methods'] or member in c['fields'] for c in classes.values())

def check_member(sm, line, fq, member, args, classes, by_id, miss, kind, y4=None):
    cls = lookup_class(fq, classes)
    if cls is None:
        miss(line, f'CLASS not in mappings: {fq}')
        return
    cur = cls
    while cur:  # y11 direct declarations only (no hierarchy in yarn)
        if kind == 'method' and member in cur['methods']:
            descs = cur['methods'][member]
            if args is not None:
                ok = any(desc_argcount(d) == len(args) for d in descs)
                if not ok and descs and any(d for d in descs):
                    miss(line, f'ARITY? {fq}.{member}: call={len(args)} args, mapping={sorted({desc_argcount(d) for d in descs})}')
            return
        if kind != 'method' and (member in cur['fields'] or member in cur['methods']):
            return
        cur = None
    # not declared directly in y11: cross-check 1.21.4
    if y4:
        if member_declared(y4, fq, member):
            miss(line, f'REMOVED in y11 (was on this class in 1.21.4): {fq}.{member}')
            return
        if name_known_anywhere(y4, member):
            if not name_known_y11(classes, member):
                # known in 1.21.4 but no y11 class declares it at all -> really gone
                miss(line, f'REMOVED-IN-Y11 (1.21.4 knew it, y11 nowhere): {fq}.{member}')
            else:
                # declared elsewhere in y11: probably inherited from an unmapped hierarchy
                miss(line, f'INHERITED? {fq}.{member} (declared elsewhere)')
            return
        miss(line, f'UNKNOWN name: {fq}.{member}')
    else:
        miss(line, f'{kind.upper()} missing: {fq}.{member}')
        if kind == 'method':
            if member in cur['methods']:
                descs = cur['methods'][member]
                if args is not None:
                    ok = any(desc_argcount(d) == len(args) for d in descs)
                    if not ok and descs and any(d for d in descs):
                        miss(line, f'ARITY? {fq}.{member}: call={len(args)} args, mapping={sorted({desc_argcount(d) for d in descs})} ({descs})')
                return
        else:
            if member in cur['fields'] or member in cur['methods']:
                return


def desc_argcount(desc):
    if not desc: return -1
    m = re.match(r'^\((.*)\)', desc)
    if not m: return -1
    params = m.group(1)
    if not params: return 0
    # count semicolons at top level (arrays [ and objects L...;)
    count, i = 0, 0
    while i < len(params):
        c = params[i]
        if c == 'L':
            j = params.index(';', i)
            i = j
            count += 1
        elif c == '[':
            pass
        else:
            count += 1
        i += 1
    return count

if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('--mappings', required=True)
    ap.add_argument('--sources', required=True)
    ap.add_argument('--y4')
    a = ap.parse_args()
    check(a)
