// Compiles and runs the Java examples of the documentation and stores their output next to them.
//
// Usage, from the docs directory, after `mvn -q compile` in the repository root:
//   node scripts/examples/run-examples.mjs [--check] [Name ...]
//
// Every modules/ROOT/examples/<Name>.java is compiled into its own temporary folder, run, and its standard output
// written to <Name>.txt. With --check nothing is written and the run fails if any output differs. Names (with or
// without .java) restrict the run to those examples.
//
// Convention for an example: license header, default package, a class named as the file with a main method, fixed
// seeds, output printed with String.format(Locale.ROOT, ...) with at most 6 significant digits, and a
// `// tag::usage[]` ... `// end::usage[]` region with what the page shows.

import { spawnSync } from 'node:child_process';
import { existsSync, mkdtempSync, readdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { delimiter, dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const docs = resolve(dirname(fileURLToPath(import.meta.url)), '../..');
const examples = join(docs, 'modules/ROOT/examples');
const classes = resolve(docs, '../target/classes');

const args = process.argv.slice(2);
const check = args.includes('--check');
const unknownOptions = args.filter((arg) => arg.startsWith('--') && arg !== '--check');
if (unknownOptions.length > 0) {
    console.error(`unknown option: ${unknownOptions.join(', ')}`);
    process.exit(2);
}
const selected = args.filter((arg) => !arg.startsWith('--')).map((arg) => arg.replace(/\.java$/, ''));

if (!existsSync(classes)) {
    console.error(`${classes} does not exist: run "mvn -q compile" in the repository root first`);
    process.exit(2);
}

const all = existsSync(examples)
    ? readdirSync(examples).filter((file) => file.endsWith('.java')).map((file) => file.slice(0, -5)).sort()
    : [];
const missing = selected.filter((name) => !all.includes(name));
if (missing.length > 0) {
    console.error(`no such example: ${missing.join(', ')}`);
    process.exit(2);
}
const names = selected.length > 0 ? all.filter((name) => selected.includes(name)) : all;

const temporary = mkdtempSync(join(tmpdir(), 'examples-'));
const failures = [];

function run(command, commandArgs) {
    return spawnSync(command, commandArgs, { encoding: 'utf8', timeout: 120000, maxBuffer: 16 * 1024 * 1024 });
}

function describe(result) {
    return result.error ? result.error.message : `${result.stderr}${result.stdout}`.trim();
}

try {
    for (const name of names) {
        const output = join(temporary, name);
        const compilation = run('javac',
            ['-encoding', 'UTF-8', '-cp', classes, '-d', output, join(examples, `${name}.java`)]);
        if (compilation.status !== 0) {
            failures.push(`${name}: does not compile\n${describe(compilation)}`);
            continue;
        }

        const execution = run('java',
            ['-Dstdout.encoding=UTF-8', '-cp', [classes, output].join(delimiter), name]);
        if (execution.status !== 0) {
            failures.push(`${name}: exits with an error\n${describe(execution)}`);
            continue;
        }

        const actual = execution.stdout.replace(/\r\n/g, '\n');
        const expectedFile = join(examples, `${name}.txt`);
        if (!check) {
            writeFileSync(expectedFile, actual);
            console.log(`${name}: written`);
        } else if (!existsSync(expectedFile)) {
            failures.push(`${name}: ${name}.txt is missing`);
        } else if (readFileSync(expectedFile, 'utf8') !== actual) {
            failures.push(`${name}: the output differs from ${name}.txt`);
        } else {
            console.log(`${name}: up to date`);
        }
    }
} finally {
    rmSync(temporary, { recursive: true, force: true });
}

if (failures.length > 0) {
    console.error(failures.join('\n'));
    process.exit(1);
}
console.log(`${names.length} example(s) ${check ? 'checked' : 'run'}`);
