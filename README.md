# Lilac Widgets — Lilac Weather

Projeto Android nativo independente para o primeiro módulo do Lilac Widgets. Kotlin, App Widget do Android, interface roxa com aparência de vidro e dados meteorológicos reais da Open-Meteo.

## Requisitos
- Android Studio recente
- JDK 17
- Android SDK 35
- Gradle 8.9

## Abrir no Android Studio
1. Extraia o ZIP.
2. Abra a pasta `LilacWidgets` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute em um aparelho ou emulador Android com internet.

## Gerar APK
No Android Studio: **Build > Build Bundle(s) / APK(s) > Build APK(s)**. O workflow em `.github/workflows/android.yml` compila o APK no GitHub Actions e publica o artefato `Lilac-Widgets-APK`.

## Adicionar o widget
Na tela inicial, mantenha pressionada uma área vazia, abra **Widgets**, procure **Lilac Widgets** e arraste **Lilac Weather** para a tela. O widget pode ser redimensionado pelo launcher.

## Dados meteorológicos
A aplicação consulta diretamente a Open-Meteo (geocoding e previsão). Não há integração com Google Weather nesta versão e não é necessária chave de API. Consulte os termos: https://open-meteo.com/en/terms

## Implementado nesta base
- Aplicativo Android em Kotlin;
- Widget nativo redimensionável;
- Busca manual de cidade;
- Temperatura, sensação térmica, mínima/máxima e condição;
- Previsão resumida para seis horários;
- Persistência da cidade e dos últimos dados;
- Atualização ao adicionar o widget e em segundo plano via WorkManager.

## Ainda não implementado
Cidade independente por instância, rolagem horizontal real da previsão, GPS, favoritos, editor de transparência/paleta/efeitos e animações meteorológicas contínuas. O Android limita a frequência de atualização de widgets para poupar bateria.

O projeto não inclui APK pré-compilado nem testes em aparelho físico. O workflow gera o APK no GitHub Actions.

## Privacidade
A cidade é informada manualmente. A localização do aparelho não é utilizada. Nenhuma chave de API é necessária.
