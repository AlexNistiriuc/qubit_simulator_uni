"""Render the canonical UML sources to PNG and SVG with a local PlantUML JAR.

Usage: python3 docs/diagrams/render.py --jar /path/to/plantuml.jar
Alternatively set PLANTUML_JAR. No download is performed by this script.
The Smetana layout engine is embedded in PlantUML; Graphviz is not required.
"""
from pathlib import Path
import argparse
import os
import shutil
import subprocess


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jar', default=os.environ.get('PLANTUML_JAR'))
    args = parser.parse_args()
    if not args.jar or not Path(args.jar).is_file():
        parser.error('Indica un JAR PlantUML esistente con --jar o PLANTUML_JAR.')
    java_home = os.environ.get('JAVA_HOME')
    bundled = Path('/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home/bin/java')
    java = str(Path(java_home) / 'bin/java') if java_home else (
        str(bundled) if bundled.is_file() else shutil.which('java'))
    if not java:
        parser.error('Java non disponibile: configura JAVA_HOME.')
    root = Path(__file__).resolve().parent
    sources = sorted(str(path) for path in root.glob('*.puml'))
    for output_format in ('png', 'svg'):
        subprocess.run([java, '-Djava.awt.headless=true', '-jar', str(Path(args.jar).resolve()),
                        '-charset', 'UTF-8', '-failfast2', '-t' + output_format, *sources], check=True)
    for svg in root.glob('*.svg'):
        svg.write_text('\n'.join(line.rstrip() for line in svg.read_text().splitlines()) + '\n')
    print(f'Generati {len(sources)} diagrammi in PNG e SVG dai sorgenti PlantUML.')


if __name__ == '__main__':
    main()
