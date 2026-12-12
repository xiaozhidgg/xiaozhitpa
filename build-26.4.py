"""Build the three server mods against the unobfuscated official 26.4 API.
Run with Python 3.10+; pass TPA_DEPS for a custom local dependency cache.
"""
from pathlib import Path
import os, subprocess, tempfile, sys

ROOT = Path(__file__).resolve().parent
CACHE = Path(os.environ.get('TPA_DEPS', ROOT.parent / '_tmp/tpa264')).resolve()
JDK = CACHE / 'jdk' if (CACHE / 'jdk').is_dir() else Path(os.environ['JAVA_HOME'])
LIBRARIES = {
    'neoforge': ['neo.jar', 'n/*'],  # 26.4.0.23-beta, FML 13.0.0, bus 8.0.5, mergetool-api 2.0.7
    'forge': ['forge.jar', 'f/*'],  # 67.0.4 universal + FML, eventbus 7.0.6, forgespi 8.0.0
    'fabric': ['fabric.jar', 'api/*'],  # loader 0.20.1 + Fabric API 0.169.3+26.4 nested jars
}


def build(loader):
    project = ROOT / (loader + '-26.4')
    output = project / 'build/libs'
    output.mkdir(parents=True, exist_ok=True)
    artifact = output / f'xiaozhi_tpa-1.0.3-{loader}-26.4.jar'
    sources = sorted((project / 'src/main/java').rglob('*.java'))
    classpath = os.pathsep.join(str(CACHE / entry) for entry in ['server/*', *LIBRARIES[loader]])
    with tempfile.TemporaryDirectory(dir=project / 'build') as scratch:
        subprocess.run([JDK / 'bin/javac', '-J-Duser.language=en', '-encoding', 'UTF-8', '--release', '25',
                        '-proc:none', '-classpath', classpath, '-d', scratch, *sources], check=True)
        subprocess.run([JDK / 'bin/jar', '--create', '--file', artifact, '-C', scratch, '.',
                        '-C', project / 'src/main/resources', '.'], check=True)
    print(artifact.name, artifact.stat().st_size, flush=True)


if __name__ == '__main__':
    failed = []
    for loader in sys.argv[1:] or LIBRARIES:
        try:
            build(loader)
        except subprocess.CalledProcessError:
            failed.append(loader)
    if failed:
        sys.exit('Build failed: ' + ', '.join(failed))
