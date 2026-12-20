# JAXX ONLINE TRACKER — Projeto Android Nativo

Aplicação Android nativa escrita em **Kotlin**, **Jetpack Compose**, **Material Design 3** e **Room Database**, com suporte a partir de **Android 6.0 (API 23)** até **Android 15 (API 35)**.

## Privacidade, Ética e Limitações do WhatsApp

- **Sem permissão `INTERNET`**: nenhum contacto, evento ou histórico é enviado para servidores externos.
- **Sem simulação**: a aplicação nunca inventa estados "online" nem gera eventos artificiais. Quando não existe uma fonte autorizada que tenha registado atividade para um contacto, o estado é apresentado claramente como **Desconhecido**.
- **Limitações oficiais do WhatsApp**: o WhatsApp não disponibiliza uma API pública para consultar o estado "online" ou "visto por último" de outros utilizadores. Tentar contornar as definições de privacidade do WhatsApp ou usar métodos não oficiais viola os termos de serviço e as proteções de sandbox do Android.
- **Fontes legitimamente observáveis suportadas**:
  1. **Notificações autorizadas (`NotificationListenerService`)**: apenas se o utilizador ativar explicitamente o acesso às notificações nas definições do Android. A aplicação **não lê nem guarda o texto privado das mensagens** — apenas regista data, hora e pacote autorizado quando o título público da notificação coincide com o nome ou alias de um contacto acompanhado.
  2. **Registo manual verificado**: o utilizador pode registar eventos observados legitimamente com nota opcional e carimbo temporal exato.

## Como compilar o APK instalável

### Opção 1: Android Studio (Recomendado)
1. Extraia o arquivo `.zip` do projeto.
2. Abra a pasta `android-project` no **Android Studio Ladybug (2024.2)** ou superior.
3. Aguarde a sincronização automática do **Gradle** (JDK 17).
4. Para gerar um APK de depuração instalável: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. O ficheiro será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

### Opção 2: Linha de comandos (Gradle Wrapper)
Se tiver o Android SDK e o JDK 17 configurados no sistema:

```bash
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug
```

### Opção 3: Compilar na nuvem com GitHub Actions (sem Android Studio)
O projeto inclui `.github/workflows/build-apk.yml`:
1. Envie o conteúdo extraído do ZIP para um repositório no GitHub.
2. Abra o separador **Actions** → **Build Android Debug APK** → **Run workflow**.
3. No final da execução, descarregue o artifact `jaxx-online-tracker-debug-apk` (`app-debug.apk`).

Para instalar diretamente num dispositivo ligado por USB com depuração ativa:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Arquitetura do Projeto

- `app/src/main/java/com/jaxx/onlinetracker/data/model/`: Entidades Room (`ContactEntity`, `ActivityEventEntity`, `AppPreferencesEntity`) e enums (`ContactStatus`, `EventSource`).
- `app/src/main/java/com/jaxx/onlinetracker/data/local/`: `JaxxDatabase`, `Converters`, `ContactDao`, `ActivityEventDao`, `PreferencesDao`.
- `app/src/main/java/com/jaxx/onlinetracker/data/repository/`: `TrackerRepository` com fluxos reativos `Flow` e agregações reais.
- `app/src/main/java/com/jaxx/onlinetracker/service/`: `JaxxNotificationListenerService` (opt-in, sem armazenamento de texto de mensagens).
- `app/src/main/java/com/jaxx/onlinetracker/util/`: `ContactsImporter`, `NotificationHelper`, `DateTimeUtils`.
- `app/src/main/java/com/jaxx/onlinetracker/ui/theme/`: Tema escuro preto, roxo neon e branco em Material Design 3.
- `app/src/main/java/com/jaxx/onlinetracker/ui/viewmodel/`: ViewModels para Dashboard, Contactos, Monitorização, Histórico, Estatísticas e Definições.
- `app/src/main/java/com/jaxx/onlinetracker/ui/screens/`: Os 6 ecrãs nativos Jetpack Compose.
