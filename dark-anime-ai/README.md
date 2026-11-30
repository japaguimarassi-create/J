# DARK ANIME AI

Mobile-first web studio for planning dark anime videos from a natural-language prompt.

## Current baseline

- Prompt composer with a 3,000-character limit
- Defaults: 10 minutes, 4K, adaptive visual style, 16:9
- Configurable aspect ratio, voice, music and captions
- Local narrative outline with five production beats
- Project overview and responsive mobile layout

## Important status

This baseline creates a **production plan**, not a rendered MP4. Actual video generation requires server-side provider integrations, credentials stored as environment variables, asynchronous job handling, asset storage, voice generation and FFmpeg rendering. The interface intentionally does not claim a video was generated when those services are not connected.

## Development

```bash
npm install
npm run dev
npm run build
```

## Planned production architecture

1. Prompt analysis and fact-checking with a language model.
2. Script generation with citations and a distinction between canon, interpretation and fan theory.
3. Scene breakdown and visual continuity bible.
4. Image/video generation through a configurable provider adapter.
5. Narration through a TTS provider.
6. Subtitle alignment and sound design.
7. FFmpeg render workers, progress tracking and MP4 export.
8. Persistent project history and private asset storage.

Provider keys must be configured server-side. Never expose them in browser code.

Anime footage, music, character art and generated voices must be used with appropriate rights and permissions.