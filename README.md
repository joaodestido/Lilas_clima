# Lilas Clima — widget Android

Projeto Android nativo (Kotlin) para um widget de clima com visual roxo translúcido inspirado nas referências enviadas.

## O que inclui
- Temperatura atual, sensação térmica, máxima e mínima.
- Condição do tempo, umidade, vento e precipitação atual.
- Próximas quatro horas.
- Busca de cidade por nome.
- Atualização manual pelo botão ↻ e ao adicionar o widget.
- Dados da API Open-Meteo, sem chave de API.

## Como testar no celular (sem computador)
A compilação do APK exige Android Studio/Gradle em um computador ou um ambiente Android de compilação. Este pacote contém o projeto-fonte, não um APK.

## Compilar no Windows
1. Instale o Android Studio e abra este projeto (a pasta `LilasClima`).
2. Aguarde a sincronização do Gradle. Se solicitado, instale Android SDK 35.
3. Use **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. O APK de teste ficará em `app/build/outputs/apk/debug/app-debug.apk`.
5. Transfira o APK para o Poco e instale. Autorize a instalação dessa fonte quando o Android pedir.

## Adicionar o widget
1. Abra o app Lilas Clima e informe sua cidade (ex.: Ribeirão Preto).
2. Salve e aguarde a previsão carregar.
3. Na tela inicial do Poco, mantenha pressionado um espaço vazio.
4. Abra **Widgets**, procure **Lilas Clima** e arraste para a tela.
5. Redimensione o widget para dar espaço às informações.

## Notas
- O widget foi dimensionado para ocupar uma área relativamente grande (aprox. 4 colunas por 4 linhas); o launcher pode variar o tamanho.
- O campo de chuva mostra a probabilidade de precipitação da hora atual. A atualização automática é solicitada a cada 30 minutos, respeitando as regras de economia de bateria do Android.
- Atualizações periódicas são controladas pelo Android/WorkManager; a frequência exata depende das otimizações de bateria do sistema.
