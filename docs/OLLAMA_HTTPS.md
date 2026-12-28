# Running Local Ollama Over HTTPS (for XIAO Robot Lab)

XIAO Robot Lab blocks plain `http://` traffic by default
(`android:usesCleartextTraffic="false"` in
[`app/src/main/AndroidManifest.xml`](../app/src/main/AndroidManifest.xml))
so Android refuses plain LAN URLs such as `http://192.168.1.10:11434/v1`.
Do **not** work around this by re-enabling cleartext traffic. Instead, put an
HTTPS endpoint in front of **[Ollama](https://ollama.com/)** and keep Ollama
bound to `127.0.0.1:11434` on the host computer (no `0.0.0.0` binding or
router port forwarding required).

---

## Settings Used With Every Option

1. Pull a model on the computer running Ollama and note its exact name:
   ```bash
   ollama pull qwen2.5:7b      # fast text planner (or llama3.2)
   # optional vision model for camera queries:
   ollama pull llama3.2-vision
   ollama list
   ```
2. Verify the HTTPS endpoint before opening Spark:
   ```bash
   curl https://YOUR_HOST/v1/chat/completions \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer ollama" \
     -d '{"model":"qwen2.5:7b","messages":[{"role":"user","content":"Say hello"}]}'
   ```
3. In XIAO Robot Lab, open **Settings → Dialogue Engine → Cloud LLM**, then
   fill in **Cloud LLM API (local only)**:
   - **BASE URL**: `https://YOUR_HOST/v1` *(the app appends `/chat/completions` automatically)*
   - **MODEL**: the exact name from `ollama list` *(e.g. `qwen2.5:7b` or `llama3.2-vision`)*
   - **API KEY**: `ollama` *(the app requires a non-empty value and sends it as `Authorization: Bearer <key>`; Ollama ignores it unless you add a token check like in Option 2 below)*
4. Tap **Save Settings**.

> **Tip:** Smaller local models (3B–7B) occasionally wrap JSON in markdown fences; `PlanParser.kt` strips extra text automatically, and `OpenAiGateway.kt` retries without `response_format` if the endpoint returns HTTP `400`/`422`.

---

## Option 1 — Tailscale Serve (Recommended)

**[Tailscale Serve](https://tailscale.com/kb/1242/tailscale-serve)** publishes
a local service privately inside your tailnet with an automatically provisioned,
publicly-trusted HTTPS certificate. Only devices signed into the same tailnet
can reach it.

1. Install **[Tailscale](https://tailscale.com/)** on both the Ollama host and
   your Android phone, signed into the same tailnet. If needed, enable HTTPS
   certificates in the Tailscale admin console (DNS settings).
2. Run on the Ollama host:
   ```bash
   tailscale serve --bg --https=443 localhost:11434
   tailscale serve status
   ```
3. Keep Tailscale connected on the phone and set **BASE URL** to
   `https://YOUR_MACHINE.YOUR_TAILNET.ts.net/v1`.

To stop sharing later:
```bash
tailscale serve --https=443 localhost:11434 off
```

> **Security note:** Do **not** use `tailscale funnel` for this — Funnel exposes
> the service to the public internet, and Ollama has no built-in authentication.

---

## Option 2 — Caddy With Your Own Domain

**[Caddy](https://caddyserver.com/docs/)** automatically obtains and renews a
publicly-trusted TLS certificate when a real domain points at your host (ports
`80`/`443` reachable).

```caddyfile
ollama.example.com {
	reverse_proxy 127.0.0.1:11434
}
```

Start Caddy and set **BASE URL** to `https://ollama.example.com/v1`:
```bash
caddy run --config Caddyfile
```

Two important caveats on Android:

- **Self-signed / `.local` certificates will fail**: Android (`targetSdk 34`)
  does not trust user-installed CA certificates by default for app traffic.
  Use a real domain with a publicly-trusted certificate, or use Tailscale Serve
  (Option 1).
- **Add a bearer-token gate on public hosts**: Since Ollama has no built-in
  login, require the bearer token Spark already sends:
  ```caddyfile
  ollama.example.com {
  	@spark {
  		header Authorization "Bearer replace-with-a-long-secret"
  	}
  	handle @spark {
  		reverse_proxy 127.0.0.1:11434
  	}
  	respond "unauthorized" 401
  }
  ```
  Then enter `replace-with-a-long-secret` in Spark's **API KEY** field.

---

## Option 3 — Cloudflare Tunnel

**[Cloudflare Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/)**
exposes your local service over HTTPS without opening router ports.

For a quick temporary test (`https://*.trycloudflare.com`, changes on restart):
```bash
cloudflared tunnel --url http://localhost:11434
```

For a permanent URL on a domain managed in Cloudflare:
```bash
cloudflared tunnel login
cloudflared tunnel create spark-ollama
cloudflared tunnel route dns spark-ollama ollama.example.com
```

Point `~/.cloudflared/config.yml` at Ollama (using the tunnel ID and
credentials JSON printed by `tunnel create`):
```yaml
tunnel: YOUR_TUNNEL_ID
credentials-file: /path/to/YOUR_TUNNEL_ID.json
ingress:
  - hostname: ollama.example.com
    service: http://localhost:11434
  - service: http_status:404
```

Run `cloudflared tunnel run spark-ollama` and set **BASE URL** to
`https://ollama.example.com/v1`.

> **Security note:** Browser-based Cloudflare Access login flows will not work
> from Spark (it only sends a bearer token). To protect a public tunnel, place
> the Caddy bearer-token gate from Option 2 in front of Ollama and point the
> tunnel at Caddy — or prefer Tailscale Serve.

---

## Troubleshooting

- **Connection fails immediately**: Confirm **BASE URL** starts with `https://`
  (not `http://`) and that your proxy or tunnel is running.
- **Certificate / TLS error**: The host is serving a self-signed or internal CA
  certificate that Android does not trust. Switch to Tailscale Serve or a
  publicly-trusted certificate.
- **`HTTP 404`**: Double-check the `/v1` suffix on **BASE URL** and verify the
  exact model name matches `ollama list`. Re-run the `curl` test above over the
  same network path (with Tailscale connected for Option 1).
- **`HTTP 401` with Caddy token gate**: Spark's **API KEY** must exactly match
  the secret after `Bearer ` in your `Caddyfile`.
- **Works on desktop but times out on phone**: Confirm Tailscale is connected on
  the phone under the same tailnet. Cold models can also take extra time on the
  first prompt — warm it up with `ollama run qwen2.5:7b` on the host first.

---

*Thanks to [@flaviomartil](https://github.com/flaviomartil) (PR #6) for the Android CA certificate caveat, Tailscale Funnel warning, Caddy bearer-token gate, permanent Cloudflare Tunnel config, `curl` check, and troubleshooting notes.*
