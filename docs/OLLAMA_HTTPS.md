# Running Local Ollama Over HTTPS (for XIAO Robot Lab)

Android blocks plain `http://` traffic by default in XIAO Robot Lab (`android:usesCleartextTraffic="false"`) to protect your API keys and audio/image streams.

To connect Spark to a self-hosted **[Ollama](https://ollama.com/)** server running on your PC, Mac, or home server, wrap port `11434` in HTTPS using any of the three options below.

---

## Option 1 — Tailscale Serve (Recommended)

Works over both home Wi-Fi and cellular data with automatic Let's Encrypt certificates and zero open router ports.

1. Install **[Tailscale](https://tailscale.com/)** on both your computer (running Ollama) and your Android phone, signed into the same tailnet.
2. Start Ollama bound to localhost (default):
   ```bash
   ollama serve
   ollama pull qwen2.5:7b      # fast text planner
   # optional vision model:
   ollama pull llama3.2-vision
   ```
3. Expose Ollama over HTTPS inside your tailnet:
   ```bash
   tailscale serve --bg http://127.0.0.1:11434
   ```
4. Tailscale prints your private HTTPS URL, e.g.:
   ```text
   https://desktop.tail1234.ts.net
   ```

> Stop sharing anytime with `tailscale serve reset`.

---

## Option 2 — Caddy Reverse Proxy (LAN Only)

Use **[Caddy](https://caddyserver.com/)** if you prefer a local-only setup without a VPN.

1. Create a `Caddyfile`:
   ```caddyfile
   192.168.1.50:8443 {
       tls internal
       reverse_proxy 127.0.0.1:11434
   }
   ```
   *(Replace `192.168.1.50` with your computer's LAN IP.)*
2. Run Caddy:
   ```bash
   caddy run
   ```
3. Trust Caddy's local root CA on your Android phone (`Settings → Security → Encryption & credentials → Install a certificate → CA certificate`). The root cert is stored in Caddy's data directory under `pki/authorities/local/root.crt`.
4. Your Base URL becomes:
   ```text
   https://192.168.1.50:8443/v1
   ```

---

## Option 3 — Cloudflare Tunnel (Quick Ephemeral URL)

Handy for temporary testing without touching router settings or installing certificates.

1. Install **`cloudflared`**:
   ```bash
   cloudflared tunnel --url http://127.0.0.1:11434
   ```
2. Copy the generated `https://*.trycloudflare.com` URL.

> **Security note:** A `trycloudflare.com` URL is reachable from the public internet while running. Shut it down when finished or put it behind Cloudflare Access for persistent use.

---

## XIAO Robot Lab App Settings

1. Open **Settings → Dialogue Engine** → select **Cloud LLM**.
2. Under **Cloud LLM API (local only)** fill in:
   - **Base URL**: `https://<your-host>/v1` *(example: `https://desktop.tail1234.ts.net/v1`)*
   - **Model**: `qwen2.5:7b` *(or any pulled Ollama model; pick a vision model like `llama3.2-vision` or `qwen2.5vl` for camera queries)*
   - **API Key**: `ollama` *(Ollama ignores the key, but the app checks that the field is non-empty)*
3. Tap **Save Settings**.

> **Tip:** Smaller local models (3B–7B) occasionally wrap JSON in markdown fences; `PlanParser.kt` strips extra text automatically, and `OpenAiGateway.kt` retries without `response_format` if the endpoint returns HTTP `400`/`422`.
