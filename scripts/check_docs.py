"""Checks that the project's knowledge base stays navigable: sizes, links, single catalog, complete catalog."""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAX_LINES = {"AGENTS.md": 200, "CLAUDE.md": 5, "ROADMAP.md": 120}
MAX_SKILL_LINES = 500
CATALOGS = {"Tile": "tiles.md", "Event": "events.md"}
REFERENCES = ROOT / "skill/mosaic-server/references"
RETIRED = re.compile(r"handoff\.md|ROADMAD|\.agents/context|(?:tiles|events)-catalog\.md")

problems = []
tracked = subprocess.run(
    ["git", "ls-files", "--cached", "--others", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True, check=True
).stdout.splitlines()
live = [p for p in tracked if (ROOT / p).is_file() and not p.startswith("openspec/changes/")]
docs = [p for p in live if p.endswith(".md") and "openspec-" not in p and not p.startswith(".claude/commands/")]

for name, limit in MAX_LINES.items():
    lines = len((ROOT / name).read_text().splitlines())
    if lines > limit:
        problems.append(f"{name}: {lines} lines, the limit is {limit}. Move detail to docs/ or a skill and link it.")

for path in (p for p in docs if p.startswith(".claude/skills/") and p.endswith("SKILL.md")):
    text = (ROOT / path).read_text()
    if len(text.splitlines()) > MAX_SKILL_LINES:
        problems.append(f"{path}: over {MAX_SKILL_LINES} lines. Move reference material to a file next to it.")
    if not re.match(r"---\nname: .+\ndescription: .+\n", text):
        problems.append(f"{path}: needs name and description in its frontmatter.")

for path in docs:
    text = re.sub(r"```[\s\S]*?```", "", (ROOT / path).read_text())
    for target in re.findall(r"\]\((?!https?:|#|mailto:)([^)\s#]+)", text):
        if not ((ROOT / path).parent / target).exists():
            problems.append(f"{path}: broken link to {target}.")

for path in ("AGENTS.md", *(p for p in docs if p.startswith((".claude/skills/", "docs/")))):
    text = re.sub(r"```[\s\S]*?```", "", (ROOT / path).read_text())
    for target in re.findall(r"`((?:docs|skill|scripts|openspec|\.claude|sample-server/tools)/[\w./-]+\.(?:md|py))`", text):
        if not (ROOT / target).exists():
            problems.append(f"{path}: names {target}, which does not exist.")

for path in live:
    if path == "scripts/check_docs.py" or not path.endswith((".md", ".kt", ".kts", ".py", ".yaml", ".yml", ".json")):
        continue
    if RETIRED.search((ROOT / path).read_text(errors="ignore")):
        problems.append(f"{path}: mentions a retired document (handoff, ROADMAD, .agents/context or a *-catalog.md).")

serializer = next((ROOT / "mosaic-core/src/commonMain").rglob("MosaicSerializer.kt")).read_text()
for kind, catalog in CATALOGS.items():
    entries = set(re.findall(r"^### `?(\w+)`?", (REFERENCES / catalog).read_text(), re.M))
    schemas = set(re.findall(rf"(\w+){kind}Schema::class to", serializer))
    for name in sorted(schemas - entries):
        problems.append(f"{catalog}: no entry for {name}{kind}Schema, which MosaicSerializer registers.")
    for name in sorted(entries - schemas):
        problems.append(f"{catalog}: {name} has an entry but MosaicSerializer does not register it.")

print("\n".join(problems) or "docs ok")
sys.exit(1 if problems else 0)
