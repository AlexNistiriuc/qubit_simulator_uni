"""Check repository links, Java excerpts, figure references and reported test counts.

Run from any directory: python3 scripts/check_docs.py
This is a consistency check, not a substitute for compiling/rendering LaTeX.
"""
from pathlib import Path
import re
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
errors = []
java_sources = [path.read_text() for path in (ROOT / 'src').rglob('*.java')]
for path in [ROOT / 'README.md', *(ROOT / 'docs').glob('*.md')]:
    content = path.read_text()
    for target in re.findall(r'\]\(([^)]+)\)', content):
        if '://' in target or target.startswith('#'):
            continue
        if not (path.parent / unquote(target.split('#')[0])).exists():
            errors.append(f'{path.relative_to(ROOT)}: collegamento assente {target}')
    if path.name == 'ELABORATO.md':
        for excerpt in re.findall(r'```java\n(.*?)\n```', content, re.S):
            if not any(excerpt in source for source in java_sources):
                errors.append('ELABORATO.md: estratto Java non corrispondente ai sorgenti')

tex = (ROOT / 'tesina.tex').read_text()
for target in re.findall(r'\\includegraphics(?:\[[^\]]*\])?\{([^}]+)\}', tex):
    if not (ROOT / target).is_file():
        errors.append(f'tesina.tex: figura assente {target}')
labels = re.findall(r'\\label\{([^}]+)\}', tex)
if len(labels) != len(set(labels)):
    errors.append('tesina.tex: etichette duplicate')
for reference in re.findall(r'\\ref\{([^}]+)\}', tex):
    if reference not in labels:
        errors.append(f'tesina.tex: riferimento assente {reference}')
for excerpt in re.findall(r'\\begin\{lstlisting\}\[language=Java\]\n(.*?)\n\\end\{lstlisting\}', tex, re.S):
    if not any(excerpt in source for source in java_sources):
        errors.append('tesina.tex: estratto Java non corrispondente ai sorgenti')

test_count = sum(len(re.findall(r'@Test\s+void\s+', path.read_text()))
                 for path in (ROOT / 'src/test').rglob('*Test.java') if path.name != 'FxSmokeTest.java')
for path in [ROOT / 'README.md', ROOT / 'tesina.tex', ROOT / 'docs/TESTING.md', ROOT / 'docs/ELABORATO.md']:
    for reported in re.findall(r'(\d+) (?:metodi di test|test del nucleo)', path.read_text()):
        if int(reported) != test_count:
            errors.append(f'{path.name}: riportati {reported} test anziché {test_count}')

if errors:
    raise SystemExit('\n'.join(errors))
print(f'PASS documentazione: collegamenti, estratti Java, figure/riferimenti LaTeX e {test_count} test dichiarati.')
