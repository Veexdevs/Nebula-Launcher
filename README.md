# ✦ Nebula Launcher

Launcher Android nativo, desenvolvido em Kotlin, com uma interface escura inspirada em Liquid Glass, papel de parede desfocado, biblioteca pesquisável de apps, filtros, dock, animações e uma tela de configurações acessível pelo ícone “Nebula Launcher” no menu de aplicativos. A tela inicial do launcher é uma atividade separada. Os ícones reais instalados no dispositivo são mantidos — inclusive WhatsApp, Instagram, TikTok e YouTube.

> **Sobre Liquid Glass:** um launcher Android pode aplicar uma interface translúcida à própria tela inicial, mas não pode modificar por conta própria a aparência interna de outros apps nem ativar os efeitos Liquid Glass exclusivos do iOS. Isso exigiria mudanças feitas pelos próprios apps; não há um ajuste seguro do launcher que reestilize outros aplicativos. O Nebula dá um visual de vidro à home e à biblioteca, sem modificar ou interceptar apps.

## Compilar e instalar

Requisitos: Android Studio (ou JDK 17 + Gradle 8.9) e Android SDK Platform 35.

```bash
gradle assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Depois, escolha **Nebula Launcher** como app de início padrão do Android. O workflow em `.github/workflows/android.yml` também compila o APK e publica `app-debug.apk` como artefato de execução do GitHub Actions.

- `minSdk`: Android 8.0 (API 26)
- `targetSdk`: Android 15 (API 35)
- Ícone do aplicativo: baseado na logo fornecida no projeto.

## Observações

- O Android solicita permissão de visibilidade de apps para mostrar os aplicativos instalados na biblioteca.
- O desfoque de wallpaper usa `RenderEffect` no Android 12+; versões anteriores usam o wallpaper sem desfoque nativo.
- O APK de debug é para testes; distribuição pública deve usar uma build release assinada com uma chave privada própria.
