# Builds RobeDrip without Gradle: compiles with javac against the jars in the local Maven repository and packs the jar.
import pathlib, shutil, subprocess, sys, zipfile

ROOT = pathlib.Path(__file__).resolve().parent
REPO = pathlib.Path.home() / ".m2" / "repository"
BUILD = ROOT / "build"
CLASSES = BUILD / "classes"
JAR = BUILD / "libs" / "RobeDrip-1.0.0.jar"

shutil.rmtree(BUILD, ignore_errors=True)
CLASSES.mkdir(parents=True)
JAR.parent.mkdir(parents=True)

jars = [p.as_posix() for p in REPO.rglob("*.jar") if not p.name.endswith(("-sources.jar", "-javadoc.jar"))]
args = BUILD / "cp.args"
args.write_text('-cp\n"' + ";".join(jars) + '"\n', encoding="utf-8")
sources = [p.as_posix() for p in (ROOT / "src" / "main" / "java").rglob("*.java")]
result = subprocess.run(["javac", "--release", "21", "-encoding", "UTF-8", "-Xlint:deprecation",
                         "-d", CLASSES.as_posix(), "@" + args.as_posix()] + sources)
args.unlink()
if result.returncode != 0:
    sys.exit(result.returncode)

for resource in (ROOT / "src" / "main" / "resources").iterdir():
    shutil.copy(resource, CLASSES / resource.name)

with zipfile.ZipFile(JAR, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n")
    for p in sorted(CLASSES.rglob("*")):
        if p.is_file():
            z.write(p, p.relative_to(CLASSES).as_posix())
print(len(jars), "jars on the classpath")
print(JAR, JAR.stat().st_size, "bytes")
print(zipfile.ZipFile(JAR).namelist())
