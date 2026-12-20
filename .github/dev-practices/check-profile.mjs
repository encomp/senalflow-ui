// CI coverage check: .claude/dev-profile.yaml must list every detected platform and point at real files.
// Imports only siblings, so repos can copy profile.mjs, yaml-subset.mjs and this file together.
import { existsSync, realpathSync } from 'node:fs';
import { join, resolve, isAbsolute } from 'node:path';
import { fileURLToPath } from 'node:url';
import { readProfile, detectPlatforms } from './profile.mjs';

function check(dir) {
  const prof = readProfile(dir);
  if (prof.guessed && !prof.warnings.length) return { prof, problems: ['no .claude/dev-profile.yaml'] };
  const problems = [...prof.warnings];
  if (prof.guessed) return { prof, problems }; // broken profile: platform list is only a guess
  for (const p of detectPlatforms(dir)) {
    if (!(p in prof.platforms)) problems.push(`platform "${p}" detected in the repo but missing from platforms`);
  }
  const inside = (f) => !isAbsolute(f) && !f.split(/[\\/]/).includes('..');
  if (prof.rules === '') problems.push('rules is empty');
  else if (prof.rules && !inside(prof.rules)) problems.push(`rules "${prof.rules}" must be a path inside the repo`);
  else if (prof.rules && !existsSync(join(dir, prof.rules))) problems.push(`rules path "${prof.rules}" does not exist`);
  for (const d of prof.docs) {
    if (!inside(d)) problems.push(`docs entry "${d}" must be a path inside the repo`);
    else if (!existsSync(join(dir, d))) problems.push(`docs entry "${d}" does not exist`);
  }
  return { prof, problems };
}

export const checkProfile = (dir) => check(dir).problems;

// Node realpaths the main module, so realpath argv[1] too; on error run the CLI rather than skip it.
const isMain = () => { try { return realpathSync(process.argv[1]) === fileURLToPath(import.meta.url); } catch { return true; } };
if (process.argv[1] && isMain()) {
  const dir = resolve(process.argv[2] ?? '.');
  const { prof, problems } = check(dir);
  if (problems.length) {
    console.error(problems.join('\n'));
    process.exit(1);
  }
  console.log(`dev-profile OK: ${Object.keys(prof.platforms).join(', ')}`);
}
