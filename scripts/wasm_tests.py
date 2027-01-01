#!/usr/bin/env python3
"""Runs the Wasm suite of mosaic-client in parts, each in a browser of its own.

The whole suite in one browser takes long enough to look stuck, and its reports only come at the end.

  wasm_tests.py            every part, one after another
  wasm_tests.py 2/5        only the second of five parts (one CI job each)
  wasm_tests.py --list     the classes of each part, without running them

The parts come from the test files, so a new class is in one of them without being listed anywhere.
A class that did not run fails the script, and so does a part that takes longer than LIMIT_MINUTES.
"""
import pathlib
import re
import signal
import subprocess
import sys
import xml.etree.ElementTree as ElementTree

ROOT = pathlib.Path(__file__).resolve().parent.parent
MODULE = ROOT / "mosaic-client"
RESULTS = MODULE / "build/test-results/wasmJsBrowserTest"
TASK = ":mosaic-client:wasmJsBrowserTest"
DEFAULT_PARTS = 15
LIMIT_MINUTES = 30


def excluded_classes():
    """The classes the build keeps out of the browser."""
    build = (MODULE / "build.gradle.kts").read_text()
    block = re.search(r'listOf\(([^)]*)\)\.forEach \{\s*filter\.excludeTestsMatching', build)
    if not block:
        sys.exit("wasm_tests.py: the exclusion list of wasmJsBrowserTest was not found in mosaic-client/build.gradle.kts")
    return set(re.findall(r'"(\w+)"', block.group(1)))


def test_classes():
    excluded = excluded_classes()
    found = set()
    for source_set in ("commonTest", "wasmJsTest"):
        for file in (MODULE / "src" / source_set).rglob("*.kt"):
            found.update(re.findall(r"^(?:internal )?class (\w+Test)\b", file.read_text(), re.M))
    return sorted(found - excluded)


def stop(process):
    process.send_signal(signal.SIGINT)
    try:
        process.wait(60)
    except subprocess.TimeoutExpired:
        process.kill()


def run(name, classes, gradle_arguments):
    for report in RESULTS.glob("*.xml"):
        report.unlink()
    filters = [argument for test_class in classes for argument in ("--tests", f"*.{test_class}.*")]
    process = subprocess.Popen(["./gradlew", TASK, *filters, *gradle_arguments], cwd=ROOT)
    problems = []
    try:
        if process.wait(LIMIT_MINUTES * 60) != 0:
            problems.append("Gradle failed")
    except subprocess.TimeoutExpired:
        stop(process)
        problems.append(f"stopped after {LIMIT_MINUTES} minutes")
    except KeyboardInterrupt:
        stop(process)
        raise

    ran, count = set(), 0
    for report in RESULTS.glob("*.xml"):
        for case in ElementTree.parse(report).getroot().iter("testcase"):
            count += 1
            ran.add(case.get("classname").split(".")[-1])
            if case.find("failure") is not None:
                problems.append(f"{case.get('classname').split('.')[-1]}.{case.get('name')}")
    problems += [f"{test_class} did not run" for test_class in classes if test_class not in ran]
    print(f"part {name}: {count} tests, {len(problems)} problems", flush=True)
    return [f"part {name}: {problem}" for problem in problems]


def main(arguments):
    listing = "--list" in arguments
    selection = next((a for a in arguments if re.fullmatch(r"\d+/\d+", a)), None)
    gradle_arguments = [a for a in arguments if a not in ("--list", selection)]
    part, parts = map(int, selection.split("/")) if selection else (None, DEFAULT_PARTS)
    if part is not None and not 1 <= part <= parts:
        sys.exit(f"wasm_tests.py: there is no part {selection}")

    classes = test_classes()
    problems = []
    for index in range(1, parts + 1):
        if part in (None, index):
            group = classes[index - 1::parts]
            if listing:
                print(f"{index}/{parts}: {' '.join(group)}")
            else:
                problems += run(f"{index}/{parts}", group, gradle_arguments)
    if problems:
        sys.exit("\n".join(problems))


if __name__ == "__main__":
    main(sys.argv[1:])
