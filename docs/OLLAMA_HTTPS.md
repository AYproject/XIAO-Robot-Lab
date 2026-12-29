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

> **Privacy in v1.1.1** — Using Ollama keeps model inference on your chosen host. Text-only requests can still trigger public weather or search services. Android system speech can also use the network. In builds from main, web lookup is off by default. The switch only controls lookup requests. See [what leaves the phone](./PRIVACY.md).

## Settings Used With Every Option

1. Pull a model on the computer running Ollama and note its exact name:
   ```bash
   ollama pull qwen2.5:7b      # fast text planner (or llama3.2)
   # optional vision model for camera queries:
   ollama pull llama3.2-vision
   ollama list
   ```
2. Set up one of the HTTPS options below. For a private Tailscale endpoint, set `SPARK_TOKEN=ollama` in your test shell. For the authenticated proxy options, use the same private token as the proxy. Verify the endpoint before opening Spark.
   ```bash
   curl https://YOUR_HOST/v1/chat/completions \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer $SPARK_TOKEN" \
     -d '{"model":"qwen2.5:7b","messages":[{"role":"user","content":"Say hello"}]}'
   ```
3. In XIAO Robot Lab, open **Settings → Dialogue Engine → Cloud LLM**, then
   fill in the **Cloud LLM API** fields:
   - **BASE URL**: `https://YOUR_HOST/v1` *(the app appends `/chat/completions` automatically)*
   - **MODEL**: the exact name from `ollama list` *(e.g. `qwen2.5:7b` or `llama3.2-vision`)*
   - **API KEY** — Use `ollama` only for the private Tailscale option. For Options 2 and 3, paste the actual proxy token without the `Bearer` prefix.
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

## Option 2 — Caddy with your own domain

The [local Ollama API](https://docs.ollama.com/api/authentication) accepts unauthenticated requests. Keep it on loopback. Use a real domain with trusted HTTPS and require authentication **before** making a proxy reachable. Prefer Option 1 if you do not need a public endpoint.

Create a long random token and load it into the Caddy process environment as `SPARK_TOKEN`. Use at least 32 random bytes encoded as hex. Keep it out of source control, screenshots and logs. Replace the example hostname in this [Caddyfile](https://caddyserver.com/docs/caddyfile/matchers).

```caddyfile
ollama.example.com {
	@spark {
		method POST
		path /v1/chat/completions
		header Authorization "Bearer {$SPARK_TOKEN}"
	}
	handle @spark {
		reverse_proxy 127.0.0.1:11434 {
			header_up -Authorization
		}
	}
	handle {
		respond "unauthorized" 401
	}
}
```

Confirm the variable is set in the same shell. Validate the configuration before starting Caddy.

```bash
: "${SPARK_TOKEN:?Set a private token first}"
caddy validate --config Caddyfile && caddy run --config Caddyfile
```

From a separate shell, verify that a request without a token gets HTTP 401 before testing with the token in the setup section. If a request without credentials succeeds, stop sharing the endpoint.

```bash
curl -i -X POST https://ollama.example.com/v1/chat/completions
```

Spark's default Android configuration does not trust user-installed certificate authorities. Use a publicly trusted certificate or Tailscale Serve.

---

## Option 3 — Cloudflare Tunnel

[Cloudflare Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/) can publish an HTTPS hostname without opening inbound router ports. Browser-based Access login flows cannot be completed by Spark's bearer-token client.

On the same host, use the authenticated Caddy configuration in Option 2 with the site address changed from `ollama.example.com` to `http://127.0.0.1:8181`. Add `bind 127.0.0.1` inside the site block. Keep the token check and verify that an unauthenticated POST to `http://127.0.0.1:8181/v1/chat/completions` returns 401 **before** connecting the tunnel. Never point a public tunnel directly at port 11434.

For a permanent URL on a domain managed in Cloudflare:
```bash
cloudflared tunnel login
cloudflared tunnel create spark-ollama
cloudflared tunnel route dns spark-ollama ollama.example.com
```

Point `~/.cloudflared/config.yml` at the authenticated proxy (using the tunnel ID and
credentials JSON printed by `tunnel create`):
```yaml
tunnel: YOUR_TUNNEL_ID
credentials-file: /path/to/YOUR_TUNNEL_ID.json
ingress:
  - hostname: ollama.example.com
    service: http://127.0.0.1:8181
  - service: http_status:404
```

Run `cloudflared tunnel run spark-ollama`. Repeat the unauthenticated 401 check against your public HTTPS hostname, then use the authenticated test above. Set **BASE URL** to `https://ollama.example.com/v1` and use your proxy token in Spark.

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
  the value of `SPARK_TOKEN` loaded by Caddy.
- **Works on desktop but times out on phone**: Confirm Tailscale is connected on
  the phone under the same tailnet. Cold models can also take extra time on the
  first prompt — warm it up with `ollama run qwen2.5:7b` on the host first.

---

*Thanks to [@flaviomartil](https://github.com/flaviomartil) (PR #6) for the Android CA certificate caveat, Tailscale Funnel warning, Caddy bearer-token gate, permanent Cloudflare Tunnel config, `curl` check, and troubleshooting notes.*
