# Gerar o APK

O repositório compila automaticamente um APK de depuração pelo GitHub Actions sempre que há um push na branch `main`.

O workflow fica em `.github/workflows/android.yml` e publica o arquivo `app-debug.apk` como artefato chamado `Lilas-Clima-APK`.

Também é possível iniciar a compilação manualmente em GitHub → Actions → Build Lilas Clima APK → Run workflow.

O APK gerado é uma versão de teste (`debug`), não uma versão assinada para distribuição na Play Store.
