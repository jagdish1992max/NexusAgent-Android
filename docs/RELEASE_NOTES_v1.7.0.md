# NexusAgent v1.7.0

## Voice and custom wake phrase

- Background voice retries are managed as one cancellable job, so stopping or restarting Jarvis cannot leave an old retry active.
- Stopping a task no longer adds a cancellation exception to the chat.
- The foreground notification reports when Jarvis is listening for a command, waiting for its wake phrase, processing a command, or speaking.
- Import a custom Porcupine `.ppn` model from Settings. The model is copied to the app's private storage and wake matching stays on-device. Built-in Jarvis remains the default.

## WhatsApp and SMS drafts

- Use a saved contact name or a full phone number as the recipient.
- NexusAgent asks for approval before opening a prefilled SMS or WhatsApp draft. It does not send the message; review it and tap Send in the destination app.
- Removed unused direct-SMS and battery-optimization-exemption permissions.

## Play Store preparation

See [PLAY_STORE_READINESS.md](PLAY_STORE_READINESS.md). The current general-purpose Accessibility automation is not ready for Google Play. A Play-specific build needs a policy-compliant redesign, current target API, privacy and Data safety materials, declarations, and an Android App Bundle signing setup.
