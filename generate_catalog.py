import json
from pathlib import Path


ROOT = Path(__file__).resolve().parent
resources = []

for pdf in sorted(ROOT.glob("*.pdf"), key=lambda path: path.name.casefold()):
    resources.append({
        "name": pdf.stem,
        "file": pdf.name,
    })

manifest = {
    "resources": resources,
}

(ROOT / "pdf_manifest.json").write_text(
    json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
    encoding="utf-8",
)

print(f"Generated pdf_manifest.json with {len(resources)} PDFs")
