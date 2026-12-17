# HostHere

HostHere is a mobile-first AI website creation assistant.

## Features

- Portuguese chat interface
- Free-model routing through OpenRouter
- Multi-turn conversations in the current browser session
- Text/code file attachments and image input
- HTML preview and download when the assistant generates a complete HTML document
- Responsive UI with no frontend framework

## Deploy on Vercel

1. Import this GitHub repository into Vercel.
2. Set the project Root Directory to `hosthere`.
3. Add `OPENROUTER_API_KEY` in Project Settings → Environment Variables.
4. Optionally set `HOSTHERE_ALLOWED_ORIGIN=https://hosthere.usegreat.site` (this is the default) or the exact frontend origin.
5. Deploy.

The API key is used only by the serverless function and is never shipped to the browser.

## OpenRouter

Create an API key at https://openrouter.ai/keys and set it as `OPENROUTER_API_KEY`. The app uses the `openrouter/free` model router. Free model availability and provider rate limits can vary.

## GreatPages

The static frontend files are `index.html`, `styles.css`, and `app.js`. To embed/import the frontend into GreatPages, configure `window.HOSTHERE_API_URL` to the deployed Vercel endpoint, for example:

```html
<script>window.HOSTHERE_API_URL = "https://YOUR-VERCEL-DOMAIN.vercel.app/api/chat";</script>
```

The backend must remain deployed separately because a static GreatPages page cannot safely store the OpenRouter API key. The API enables CORS for the configured origin and Vercel preview/production domains.

## Supported attachments

Text/code: TXT, Markdown, JSON, CSV, HTML, CSS, JS, XML and SVG. Images: PNG, JPEG and WebP. Maximum file size: 500 KB each.

## Current deployment

A production deployment has been created on Vercel:

- https://hosthere-ai.vercel.app
- Vercel project: `hosthere-ai`

The first build completed successfully. Chat requests remain disabled until `OPENROUTER_API_KEY` is added in Vercel Project Settings → Environment Variables and a new deployment is created. The original GreatPages address has not been changed; its DNS and GreatPages publishing settings require access to that account.
