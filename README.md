# Kana diário (Android)

App Android que abre o Kana diário numa WebView, funcionando offline.

## Gerar o APK pelo GitHub (sem instalar nada)
1. Crie um repositório novo no GitHub e suba esta pasta inteira.
2. O workflow "Build APK" roda sozinho a cada push (ou rode em Actions → Build APK → Run workflow).
3. Quando terminar, baixe o artefato `kana-diario-apk` no fim da página da execução.
4. Descompacte e instale o `app-debug.apk` no celular (permita instalar de fonte desconhecida).

## Gerar pelo Android Studio
Abra a pasta no Android Studio e use Build → Build APK(s).

## Atualizar o conteúdo
A página fica em `app/src/main/assets/index.html`.
