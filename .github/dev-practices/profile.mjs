// Repo profile reader: .claude/dev-profile.yaml (tiny YAML subset) or guessed from the repo root.
import { existsSync, readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { parseYaml } from './yaml-subset.mjs';

export { parseYaml };

const WEB_DEPS = ['react', 'vue', 'svelte', '@angular/core', 'next', 'nuxt', 'vite', 'solid-js', 'preact', 'astro', 'lit'];
const PLATFORMS = ['android', 'ios', 'web'];
const MODES = ['full', 'compile-only'];

export function detectPlatforms(dir) {
  const has = (f) => existsSync(join(dir, f));
  const found = [];
  if (['build.gradle', 'build.gradle.kts', 'settings.gradle', 'settings.gradle.kts'].some(has)) found.push('android');
  let names = [];
  try { names = readdirSync(dir, { withFileTypes: true }); } catch { /* unreadable dir: nothing detected */ }
  if (has('Package.swift') || names.some((d) => d.isDirectory() && d.name.endsWith('.xcodeproj'))) found.push('ios');
  try {
    const pkg = JSON.parse(readFileSync(join(dir, 'package.json'), 'utf8'));
    const deps = { ...pkg.dependencies, ...pkg.devDependencies };
    if (WEB_DEPS.some((d) => d in deps)) found.push('web');
  } catch { /* no or bad package.json */ }
  return found.sort();
}

function validate(y) {
  const p = y.platforms;
  if (!p || typeof p !== 'object' || Array.isArray(p)) throw new Error('platforms must be a map');
  const platforms = {};
  for (const [name, v] of Object.entries(p)) {
    if (!PLATFORMS.includes(name)) throw new Error(`unknown platform "${name}"`);
    if (v !== null && (typeof v !== 'object' || Array.isArray(v))) throw new Error(`platform "${name}" must be a map`);
    if (v?.mode !== undefined && !MODES.includes(v.mode)) throw new Error(`unknown mode "${v.mode}" for "${name}"`);
    if (name === 'web' && v?.mode === 'compile-only') throw new Error('compile-only is not used for web');
    platforms[name] = { ...v };
  }
  const docs = y.docs ?? [];
  if (!Array.isArray(docs)) throw new Error('docs must be a list');
  if (docs.some((d) => typeof d !== 'string')) throw new Error('docs entries must be strings');
  if (y.rules != null && typeof y.rules !== 'string') throw new Error('rules must be a string');
  return { platforms, rules: y.rules ?? null, docs };
}

export function readProfile(dir) {
  const source = join(dir, '.claude', 'dev-profile.yaml');
  const guess = (warnings) => ({
    platforms: Object.fromEntries(detectPlatforms(dir).map((p) => [p, {}])),
    rules: null, docs: [], guessed: true, warnings, source: null,
  });
  if (!existsSync(source)) return guess([]);
  try {
    return { ...validate(parseYaml(readFileSync(source, 'utf8'))), guessed: false, warnings: [], source };
  } catch (e) {
    return guess([`dev-profile.yaml: ${e.message}; using guessed platforms`]);
  }
}
