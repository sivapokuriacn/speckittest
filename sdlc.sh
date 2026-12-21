#!/bin/sh
# Runs Spec Kit's `specify` with the tools the framework installed (specify, claude, java) on PATH, in any terminal.
#   ./sdlc.sh workflow run speckit -i spec="Describe the feature"      ./sdlc.sh workflow resume <run-id>
HERE="$(cd "$(dirname "$0")" && pwd)"
PATH="$HOME/.local/bin:$(python3 -m site --user-base 2>/dev/null)/bin:$PATH"; export PATH
if [ -z "$JAVA_HOME" ] && [ -f "$HERE/.claude/settings.local.json" ]; then
  JAVA_HOME="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1])).get("env", {}).get("JAVA_HOME", ""))' "$HERE/.claude/settings.local.json" 2>/dev/null)"
  if [ -n "$JAVA_HOME" ]; then export JAVA_HOME; else unset JAVA_HOME; fi
fi
[ -z "$JAVA_HOME" ] || PATH="$JAVA_HOME/bin:$PATH"
command -v specify >/dev/null 2>&1 || { echo "specify not found. Run ./sdlc-setup.sh first (add --install-prereqs to install what is missing)." >&2; exit 127; }
command -v claude >/dev/null 2>&1 || echo "Note: the claude CLI is not on PATH, so workflow steps will fail. Run ./sdlc-setup.sh --install-prereqs." >&2
cd "$HERE" && exec specify "$@"
