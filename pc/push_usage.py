#!/usr/bin/env python3
"""Le o uso do Claude (token do Claude Code) e publica num gist secreto.
Uso: python3 push_usage.py <GIST_ID>      (precisa de `gh auth login`)
Rode a cada 10 min (cron / Agendador de Tarefas)."""
import json, os, subprocess, sys, tempfile, urllib.request

cred = json.load(open(os.path.expanduser("~/.claude/.credentials.json")))
token = cred["claudeAiOauth"]["accessToken"]
req = urllib.request.Request(
    "https://api.anthropic.com/api/oauth/usage",
    headers={"Authorization": f"Bearer {token}", "anthropic-beta": "oauth-2025-04-20"},
)
data = json.load(urllib.request.urlopen(req, timeout=15))
out = {k: data.get(k) for k in ("five_hour", "seven_day")}
path = os.path.join(tempfile.gettempdir(), "usage.json")
json.dump(out, open(path, "w"))
subprocess.run(["gh", "gist", "edit", sys.argv[1], "-f", "usage.json", path], check=True)
print(out)
