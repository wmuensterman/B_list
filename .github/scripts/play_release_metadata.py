import json
import os
from pathlib import Path
import subprocess


MAX_VERSION_CODE = 2_100_000_000
MAX_NOTES_UNITS = 500


def version_code(base, run_number, run_attempt):
    base = int(base)
    run_number = int(run_number)
    run_attempt = int(run_attempt)
    if base < 0 or run_number < 1 or not 1 <= run_attempt <= 99:
        raise ValueError("Invalid version-code base, workflow run number, or attempt")
    result = base + run_number * 100 + run_attempt
    if result > MAX_VERSION_CODE:
        raise ValueError("Calculated version code exceeds the Google Play limit")
    return result


def release_notes(subjects):
    text = "\n".join(f"- {subject.strip()}" for subject in subjects if subject.strip())
    if not text:
        raise ValueError("No commit subjects available for release notes")
    encoded = text.encode("utf-16-le")
    if len(encoded) > MAX_NOTES_UNITS * 2:
        text = encoded[: (MAX_NOTES_UNITS - 1) * 2].decode("utf-16-le", errors="ignore") + "…"
    return text


def main():
    base = os.environ.get("PLAY_VERSION_CODE_BASE")
    if not base:
        raise ValueError("Set the PLAY_VERSION_CODE_BASE repository variable before publishing")
    code = version_code(base, os.environ["GITHUB_RUN_NUMBER"], os.environ["GITHUB_RUN_ATTEMPT"])

    with open(os.environ["GITHUB_EVENT_PATH"], encoding="utf-8") as event_file:
        event = json.load(event_file)
    before = event.get("before", "")
    sha = os.environ["GITHUB_SHA"]
    revision = f"{before}..{sha}" if before and set(before) != {"0"} else sha
    args = ["git", "log", "--reverse", "--format=%s"]
    if revision == sha:
        args.append("-1")
    subjects = subprocess.check_output(args + [revision], text=True, encoding="utf-8").splitlines()

    notes_dir = Path(os.environ["RUNNER_TEMP"]) / "play-whatsnew"
    notes_dir.mkdir(parents=True, exist_ok=True)
    (notes_dir / "whatsnew-en-US").write_text(release_notes(subjects), encoding="utf-8")
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        output.write(f"version_code={code}\n")
    print(f"Prepared version code {code} and English release notes.")


if __name__ == "__main__":
    main()
