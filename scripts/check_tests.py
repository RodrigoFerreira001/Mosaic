"""Checks the rules of docs/testing.md that a machine can check. The others are for review."""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FILE_RULES = [
    ("T2", r"io\.mockk|org\.mockito|dev\.mokkery|io\.mockative", "mock library; use the real collaborator or a fake"),
    ("T8", r"Thread\.sleep\(", "real sleep; use virtual time"),
    ("T7", r"ByteArray\(\d+_000\)[\s\S]*\bassertContentEquals\((?:content|expected)\b", "prints the whole content when it fails; use assertSameBytes"),
    ("T12", r"@Ignore\b|@Disabled\b", "ignored test; fix the cause or report it"),
]
BODY_RULES = [
    ("T1", r"Class\.forName|\bdeclared(?:Methods|Fields)\b", "looks at the code instead of what it does"),
    ("T7", r"assertTrue\([^\n]*\.isFailure\b|\}\.isFailure\b", "accepts any failure; assert its type or message"),
]
DECIDES = (
    r"\bassert\w+(?:<[^\n(]*>)?\([^\n]*\b(?:if|when)\s*\(",
    r"(?m)^\s*(?:\} else |else )?if\s*\([^\n]*\)\s*\{?\s*assert",
    r"\bwhen\s*(?:\([^\n]*\)\s*)?\{[^}]*->\s*assert",
    r"\bval expected\w*\s*=\s*(?:if|when)\b",
    r"\bcatch\s*\(",
)
CLOCK = r"Clock\.System|System\.currentTimeMillis|Instant\.now\("
CLOCK_IS_THE_SUBJECT = {
    "currentDateTimeIsNowInUtc",
    "`a quota too small to start returns from start on the failure screen at once`",
    "`a slow network finishes in far less real time than it simulates`",
    "`a minute-long countdown runs in far less real time`",
}
PHASE = r"\b(given|whenever|then)(?:\([^()\n]*\))?\s*\{"
CASTS = {"assertNotNull", "assertIs"}
# What renders, touches or provokes an error. The run of Kotlin takes a lambda, the one of the harness does not.
ACTS = r"\b(show|showStill|looks|update|performTouchInput|performClick|performTextInput|performTextReplacement|failureOf|assertFails|assertFailsWith)(?:<[^>\n]*>)?\s*[({]|\b(?:harness\.)?(run|runToEnd)\("
VALUE_ASSERT = r"\b(?:assert(?:Equals|NotEquals|ContentEquals|SameBytes|True|False|Null|NotNull|Same|NotSame|Contains|Is|IsNot|Fails|FailsWith)|fail)(?:<[^\n(]*>)?\s*[({]"
OPERATORS = {
    "getValue", "setValue", "provideDelegate", "invoke", "plus", "minus", "times", "div", "rem", "get", "set", "contains", "iterator",
    "component1", "component2", "component3", "compareTo", "unaryMinus", "plusAssign", "minusAssign", "rangeTo", "not", "inc", "dec"
}
SNIPPETS = r"/snippets/|Snippets\w*Test\.kt$"
VALUES_OF_ASSERT = {
    "assertEquals": 2, "assertNotEquals": 2, "assertContentEquals": 2, "assertSameBytes": 2, "assertTrue": 1, "assertFalse": 1, "assertNull": 1, "assertNotNull": 1
}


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


def end_of(text, start):
    """The offset after the bracket that closes the one at start."""
    depth = 0
    for offset in range(start, len(text)):
        depth += (text[offset] in "({[") - (text[offset] in ")}]")
        if depth == 0:
            return offset + 1
    return len(text)


def arguments(text):
    text = re.sub(r"(?<=\w)<[\w<>, ?.*]*>", "", text).rstrip().rstrip(",")
    depth = commas = 0
    for char in text:
        depth += (char in "({[") - (char in ")}]")
        commas += char == "," and depth == 0
    return commas + 1


def silent_cases(body):
    """Whether an assert in a loop over cases does not say which case it is about."""
    for loop in re.finditer(r"\.forEach(?:Indexed)?\s*\{", body):
        block = body[loop.end() - 1:end_of(body, loop.end() - 1)]
        for call in re.finditer(r"(?m)^\s*(assert\w+)(?:<[^\n(]*>)?\(", block):
            inside = block[call.end():end_of(block, call.end() - 1) - 1]
            if arguments(inside) == VALUES_OF_ASSERT.get(call[1]):
                return True
    return False


def phases(body):
    """Yields the kind and the inside of every phase of a test."""
    offset = 0
    while phase := re.compile(PHASE).search(body, offset):
        offset = end_of(body, phase.end() - 1)
        yield phase[1], body[phase.end():offset - 1]


def outside_phases(body):
    offset, rest = 0, ""
    while phase := re.compile(PHASE).search(body, offset):
        rest += body[offset:phase.start()]
        offset = end_of(body, phase.end() - 1)
    return rest + body[offset:]


def shared_checks(sources):
    """The functions that hold phases, or that call one that does: a test may leave its phases to them."""
    bodies = {}
    for source in sources:
        for declared in re.finditer(r"(?m)^( *)(?:[\w@]+ )*fun (?:<[^>\n]*> )?(?:[\w<>?.]+\.)?(\w+)\(", source):
            end = re.compile(rf"(?m)^{declared[1]}(?:\}}|(?:[\w@]+ )*(?:fun|val|var|class|object)\b)").search(source, declared.end())
            before = source[max(0, declared.start() - 200):declared.start()]
            if not re.search(r"@Test\s*$", before):
                bodies[declared[2]] = bodies.get(declared[2], "") + source[declared.end():end.start() if end else len(source)]
    known = {name for name, body in bodies.items() if {"whenever", "then"} <= {kind for kind, _ in phases(body)}}
    while more := {n for n, body in bodies.items() if n not in known and any(re.search(rf"\b{k}\s*[({{]", body) for k in known)}:
        known |= more
    return known


def verifies(code):
    """Whether the code asserts something; assertNotNull and assertIs may only be reading a value."""
    return any(re.match(r"\w+", found[0])[0] not in CASTS for found in re.finditer(VALUE_ASSERT, code))


def format_problems(body, shared):
    kinds = [kind for kind, _ in phases(body)]
    delegates = any(call in shared for call in re.findall(r"\b(\w+)(?:<[^>\n]*>)?\s*[({]", outside_phases(body)))
    if not delegates and not {"whenever", "then"} <= set(kinds):
        yield "has no whenever and then"
    if verifies(outside_phases(body)):
        yield "asserts outside the phases"
    for kind, inside in phases(body):
        if kind == "whenever" and verifies(inside):
            yield "asserts inside whenever; the check goes in then"
        if kind == "then" and (act := re.search(ACTS, inside)):
            yield f"acts inside then, with {act[1] or act[2]}; the action goes in whenever and what it is compared to in given"


def unused_imports(text):
    """The imports whose name appears nowhere else in the file."""
    code = re.sub(r"(?m)^(?:import|package) .*$", "", text)
    for line in re.finditer(r"(?m)^import ([\w.`]+?)(\.\*)?(?: as (\w+))?$", text):
        name = (line[3] or line[1].split(".")[-1]).strip("`")
        if not line[2] and name not in OPERATORS and not re.search(rf"(?<!\w)`?{re.escape(name)}`?(?!\w)", code):
            yield line.start(), line[1]


tracked = subprocess.run(
    ["git", "ls-files", "--cached", "--others", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True, check=True
).stdout.splitlines()
files = [p for p in tracked if re.search(r"/src/\w*[tT]est/.*\.kt$", p) and (ROOT / p).is_file()]
problems, count = [], 0
texts = {path: (ROOT / path).read_text() for path in files}
sources = {path: blank(text) for path, text in texts.items()}
shared = shared_checks(source for path, source in sources.items() if not re.search(SNIPPETS, path))

for path in files:
    source = sources[path]
    line = lambda offset: source.count("\n", 0, offset) + 1
    for rule, pattern, message in FILE_RULES:
        problems += [f"{path}:{line(m.start())}: {rule} {message}" for m in re.finditer(pattern, source)]
    problems += [f"{path}:{texts[path].count(chr(10), 0, offset) + 1}: T15 {name} is imported and not used" for offset, name in unused_imports(texts[path])]
    for name, offset, body in tests(source):
        count += 1
        if not re.search(SNIPPETS, path):
            problems += [f"{path}:{line(offset)}: T14 {name} {problem}" for problem in dict.fromkeys(format_problems(body, shared))]
        if re.match(r"`?test(?=[A-Z_ ])", name):
            problems.append(f"{path}:{line(offset)}: T4 {name} names no behavior")
        for rule, pattern, message in BODY_RULES:
            if re.search(pattern, body):
                problems.append(f"{path}:{line(offset)}: {rule} {name} {message}")
        if any(re.search(pattern, body) for pattern in DECIDES):
            problems.append(f"{path}:{line(offset)}: T6 {name} decides what to expect; write one test per case or a table")
        if silent_cases(body):
            problems.append(f"{path}:{line(offset)}: T6 {name} asserts in a loop without the case in the message")
        if re.search(CLOCK, body) and name not in CLOCK_IS_THE_SUBJECT:
            problems.append(f"{path}:{line(offset)}: T8 {name} reads the machine's clock")
        if set(re.findall(r"\bassert\w+", body)) == {"assertNotNull"} and not re.search(r"assertNotNull\([^\n]*\)[.\w]|=\s*assertNotNull", body):
            problems.append(f"{path}:{line(offset)}: T7 {name} only asserts that something is not null")

print("\n".join(problems) or f"tests ok ({count})")
sys.exit(1 if problems else 0)
