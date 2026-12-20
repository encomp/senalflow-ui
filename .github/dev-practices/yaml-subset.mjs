// Tiny YAML subset: 2-space block maps/lists, inline {} and [], # comments, quoted scalars (no escapes), plain null/~.
const fail = (n, why) => { throw new Error(`line ${n}: ${why}`); };
const BAD_KEYS = ['__proto__', 'constructor', 'prototype'];

function put(obj, k, v, n) {
  if (BAD_KEYS.includes(k)) fail(n, `forbidden key "${k}"`);
  if (Object.hasOwn(obj, k)) fail(n, `duplicate key "${k}"`);
  obj[k] = v;
}

// A quote opens a string only where a token starts, so "don't" stays plain.
const opens = (s, i, c) => (c === '"' || c === "'") && (i === 0 || !/[\w]/.test(s[i - 1]));

function stripComment(s) {
  let q = null;
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (q) { if (c === q) q = null; } else if (opens(s, i, c)) q = c;
    else if (c === '#' && (i === 0 || s[i - 1] === ' ')) return s.slice(0, i);
  }
  return s;
}

// Split on `sep` outside quotes and brackets; throws on unbalanced brackets.
function splitTop(s, sep, n) {
  const out = [];
  let q = null, depth = 0, cur = '';
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (q) { if (c === q) q = null; }
    else if (opens(s, i, c)) q = c;
    else if (c === '{' || c === '[') depth++;
    else if (c === '}' || c === ']') { if (--depth < 0) fail(n, 'unbalanced bracket'); }
    else if (c === sep && depth === 0) { out.push(cur); cur = ''; continue; }
    cur += c;
  }
  if (depth || q) fail(n, 'unbalanced bracket or quote');
  out.push(cur);
  return out;
}

// True when the bracket at s[0] closes exactly at the last char.
function wraps(s, n) {
  const [open, close] = s[0] === '{' ? '{}' : '[]';
  let depth = 0, q = null;
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (q) { if (c === q) q = null; continue; }
    if (opens(s, i, c)) q = c;
    else if (c === open) depth++;
    else if (c === close && --depth === 0) return i === s.length - 1;
  }
  return fail(n, `unterminated ${open}`);
}

function scalar(raw, n) {
  const s = raw.trim();
  if (/^["']/.test(s)) {
    if (s.length < 2 || s.at(-1) !== s[0] || s.slice(1, -1).includes(s[0])) fail(n, 'bad quoted scalar');
    return s.slice(1, -1);
  }
  if (/^[&*|>!]/.test(s)) fail(n, `unsupported syntax "${s[0]}"`);
  if (/^[{[]/.test(s)) {
    if (!wraps(s, n)) fail(n, 'junk after inline value');
    const body = s.slice(1, -1).trim();
    if (s[0] === '[') return body ? splitTop(body, ',', n).map((x) => scalar(x, n)) : [];
    const obj = {};
    if (body) for (const p of splitTop(body, ',', n)) { const [k, v] = pair(p.trim(), n); put(obj, k, v === undefined ? '' : v, n); }
    return obj;
  }
  return s === 'null' || s === '~' ? null : s;
}

// "key: value" -> [key, value-or-undefined]
function pair(t, n) {
  const m = /^((?:"[^"]*"|'[^']*'|[^:"'{}[\]]+)):(?:\s+(.*))?$/.exec(t);
  if (!m) fail(n, 'expected "key: value"');
  return [scalar(m[1], n), m[2] === undefined ? undefined : scalar(m[2], n)];
}

export function parseYaml(text) {
  const rows = [];
  text.replace(/^﻿/, '').split(/\r?\n/).forEach((line, i) => {
    const n = i + 1;
    if (/^ *\t/.test(line)) fail(n, 'tab indentation');
    const body = stripComment(line).trimEnd();
    if (!body.trim()) return;
    const indent = body.length - body.trimStart().length;
    if (indent % 2) fail(n, 'indent must be a multiple of 2');
    rows.push({ n, indent, t: body.trim() });
  });
  let pos = 0;
  const isItem = (t) => t.startsWith('- ');
  function block(indent) {
    const list = isItem(rows[pos].t);
    const out = list ? [] : {};
    while (pos < rows.length && rows[pos].indent >= indent) {
      const { n, indent: ind, t } = rows[pos];
      if (ind !== indent) fail(n, 'bad indent');
      if (list && !isItem(t)) break; // a same-indent list ends at the next key
      if (isItem(t) !== list) fail(n, 'cannot mix list and map');
      pos++;
      if (list) { out.push(scalar(t.slice(2), n)); continue; }
      const [k, v] = pair(t, n);
      const next = rows[pos];
      if (v !== undefined) put(out, k, v, n);
      else if (next && next.indent === indent && isItem(next.t)) put(out, k, block(indent), n);
      else if (next && next.indent > indent) {
        if (next.indent !== indent + 2) fail(next.n, 'bad indent');
        put(out, k, block(indent + 2), n);
      } else put(out, k, null, n);
    }
    return out;
  }
  if (!rows.length) return {};
  if (isItem(rows[0].t)) fail(rows[0].n, 'top level must be a map');
  const res = block(0);
  if (pos < rows.length) fail(rows[pos].n, 'bad indent');
  return res;
}
