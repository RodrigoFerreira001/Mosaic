"""Checks the rules of docs/testing.md that a machine can check. The others are for review."""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FILE_RULES = [
    ("T2", r"io\.mockk|org\.mockito|dev\.mokkery|io\.mockative", "mock library; use the real collaborator or a fake"),
    ("T8", r"Thread\.sleep\(", "real sleep; use virtual time"),
    ("T12", r"@Ignore\b|@Disabled\b", "ignored test; fix the cause or report it"),
]
BODY_RULES = [
    ("T6", r"\bif\s*\(|\bwhen\s*[({]|\btry\s*\{", "decides inside the test body; write one test per case or a table"),
    ("T8", r"Clock\.System|System\.currentTimeMillis|Instant\.now\(", "reads the machine's clock"),
]


def blank(text):
    """Empties strings and comments, keeping the lines."""
    keep_lines = lambda match: '""' + "\n" * match[0].count("\n")
    text = re.sub(r'"""[\s\S]*?"""', keep_lines, text)
    text = re.sub(r'"(?:\\.|[^"\\\n])*"', '""', text)
    text = re.sub(r"/\*[\s\S]*?\*/", lambda match: "\n" * match[0].count("\n"), text)
    return re.sub(r"//.*", "", text)


def tests(source):
    """Yields the name, the offset and the body of every test; a body ends at the next member of its class."""
    starts = list(re.finditer(r"(?m)^( *)@Test\b", source))
    for start in starts:
        name = re.compile(r"fun\s+(`[^`]+`|\w+)").search(source, start.end())
        end = re.compile(rf"(?m)^{start[1]}(?:@|\}}|(?:private |internal |override )*(?:fun|val|var|class|object)\b)").search(source, name.end())
        yield name[1], name.start(), source[name.end():end.start() if end else len(source)]


tracked = subprocess.run(
    ["git", "ls-files", "--cached", "--others", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True, check=True
).stdout.splitlines()
files = [p for p in tracked if re.search(r"/src/\w*[tT]est/.*\.kt$", p) and (ROOT / p).is_file()]
problems, count = [], 0

for path in files:
    source = blank((ROOT / path).read_text())
    line = lambda offset: source.count("\n", 0, offset) + 1
    for rule, pattern, message in FILE_RULES:
        problems += [f"{path}:{line(m.start())}: {rule} {message}" for m in re.finditer(pattern, source)]
    for name, offset, body in tests(source):
        count += 1
        if re.match(r"`?test(?=[A-Z_ ])", name):
            problems.append(f"{path}:{line(offset)}: T4 {name} names no behavior")
        for rule, pattern, message in BODY_RULES:
            if re.search(pattern, body):
                problems.append(f"{path}:{line(offset)}: {rule} {name} {message}")
        if set(re.findall(r"\bassert\w+", body)) == {"assertNotNull"} and not re.search(r"assertNotNull\([^\n]*\)[.\w]|=\s*assertNotNull", body):
            problems.append(f"{path}:{line(offset)}: T7 {name} only asserts that something is not null")

print("\n".join(problems) or f"tests ok ({count})")
sys.exit(1 if problems else 0)
