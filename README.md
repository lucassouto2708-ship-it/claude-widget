# Claude Limite (widget Android)
Dois aneis: laranja = janela de 5h, azul = semanal. Toque no widget para atualizar.

1. Suba esta pasta num repo GitHub -> aba Actions -> baixe o artefato `claude-widget-apk` -> instale o APK no S21.
2. No PC: `gh gist create --secret -f usage.json` (qualquer conteudo `{}`) e guarde o ID.
3. `python3 pc/push_usage.py <GIST_ID>` (agende a cada 10 min).
4. No app, cole a URL raw do gist (`https://gist.githubusercontent.com/<user>/<id>/raw/usage.json`), salve, e adicione o widget.

Aviso: o endpoint /api/oauth/usage nao e documentado publicamente; pode mudar ou falhar.
