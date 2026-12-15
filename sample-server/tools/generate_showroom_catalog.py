import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "sample-server/src/main/kotlin/dev/catbit/mosaic/sample/server/dsl/tiles/showroom"
PACKAGE = "dev.catbit.mosaic.sample.server.dsl.tiles.showroom"


def plain(text):
    text = re.sub(r"\*\*(.*?)\*\*", r"\1", text)
    text = text.replace("`", "")
    text = re.sub(r"\s+", " ", text).strip()
    return text


def kotlin(text):
    return '"' + text.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def parse(path):
    source = path.read_text()
    entries = {}
    category = None
    for block in re.split(r"(?m)^(?=#{2,3} )", source):
        heading = re.match(r"(#{2,3}) (.*)\n", block)
        if not heading:
            continue
        level, title = heading.group(1), heading.group(2).strip()
        if level == "##":
            category = plain(title)
            continue
        name = title.strip("`")
        body = block[heading.end():]
        rows = []
        table = re.search(r"\*\*Parameters[^\n]*\n\n((?:\|.*\n?)+)", body)
        if table:
            lines = table.group(1).strip().splitlines()
            for line in lines[2:]:
                cells = [c.strip() for c in re.split(r"(?<!\\)\|", line.strip().strip("|"))]
                if len(cells) >= 4:
                    rows.append(tuple(plain(c.replace("\\|", "|")) for c in cells[:4]))
        triggers = re.search(r"\*\*Triggers fired:\*\*\s*(.*?)(?=\n\n|\Z)", body, re.S)
        notes = re.search(r"\*\*Notes:\*\*\s*(.*?)(?=\n\n##|\n\n###|\Z)", body, re.S)
        entries[name] = dict(
            category=category,
            rows=rows,
            triggers=plain(triggers.group(1)) if triggers else None,
            notes=plain(notes.group(1)) if notes else None,
        )
    return entries


def generate(kind, catalog, function):
    entries = parse(ROOT / ".claude/context" / catalog)
    out = [f"package {PACKAGE}", ""]
    out.append(f"fun {function}(name: String): ShowroomCatalogData? = when (name) {{")
    for name in entries:
        out.append(f'    "{name}" -> {kind}{name}()')
    out.append("    else -> null")
    out.append("}")
    out.append("")
    for name, data in entries.items():
        out.append(f"private fun {kind}{name}() = ShowroomCatalogData(")
        out.append(f"    category = {kotlin(data['category'])},")
        out.append("    properties = listOf(")
        for parameter, type, default, description in data["rows"]:
            out.append(
                f"        ShowroomProperty({kotlin(parameter)}, {kotlin(type)}, {kotlin(default)}, {kotlin(description)}),"
            )
        out.append("    ),")
        out.append(f"    triggers = {kotlin(data['triggers']) if data['triggers'] else 'null'},")
        out.append(f"    notes = {kotlin(data['notes']) if data['notes'] else 'null'},")
        out.append(")")
        out.append("")
    file = OUT / ("ShowroomCatalogDataTiles.kt" if kind == "tile" else "ShowroomCatalogDataEvents.kt")
    file.write_text("\n".join(out))
    print(kind, len(entries), "entries,", sum(len(e["rows"]) for e in entries.values()), "properties")


generate("tile", "tiles-catalog.md", "tileCatalogData")
generate("event", "events-catalog.md", "eventCatalogData")
