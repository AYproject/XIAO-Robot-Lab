# Local Ollama over HTTPS

Spark keeps cleartext traffic off for security
(`android:usesCleartextTraffic="false"` in
[`app/src/main/AndroidManifest.xml`](../app/src/main/AndroidManifest.xml)),
so Android blocks a plain LAN address such as
`http://192.168.1.10:11434/v1`. Do not work around this by turning
cleartext traffic back on. Instead, put an HTTPS endpoint in front of
Ollama and keep Ollama itself on the computer that runs it.

Ollama listens on `127.0.0.1:11434` by default. All three options below
run on that same computer and forward to that loopback address, so there
is no need to bind Ollama to `0.0.0.0` or open the Ollama port in a
firewall or router.

## Settings used with every option

1. Pull a model on the computer that runs Ollama and note its exact name:

   ```bash
   ollama pull llama3.2
   ollama list
   ```

2. Test the HTTPS address from any computer before opening Spark:

   ```bash
   curl https://YOUR_HOST/v1/chat/completions \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer ollama" \
     -d '{"model":"llama3.2","messages":[{"role":"user","content":"Say hello"}]}'
   ```

3. In Spark, open Settings, select the **Cloud LLM** mode, and fill in
   the **Cloud LLM API** card:

   - **BASE URL**: `https://YOUR_HOST/v1` (Spark appends
     `/chat/completions` itself)
   - **MODEL**: the exact name from `ollama list`, for example
     `llama3.2`
   - **API KEY**: `ollama`. Spark requires a non-empty value and sends
     it as a bearer token; Ollama ignores it. If you add a token check
     in front of Ollama (see the Caddy option), use that secret here
     instead.

## Option 1: Tailscale Serve (recommended)

[Tailscale Serve](https://tailscale.com/kb/1242/tailscale-serve)
publishes a local service on your private tailnet with a
publicly-trusted HTTPS certificate. Only devices signed in to the same
tailnet can reach it.

1. Install Tailscale on the computer running Ollama and on the phone,
   and sign both in to the same tailnet. If the serve command complains
   about certificates, enable HTTPS certificates for the tailnet in the
   Tailscale admin console (DNS settings).
2. On the computer running Ollama:

   ```bash
   tailscale serve --bg --https=443 localhost:11434
   tailscale serve status
   ```

   The status output prints your address, in the form
   `https://YOUR_MACHINE.YOUR_TAILNET.ts.net`. Use that host below.
3. Keep Tailscale connected on the phone, then set **BASE URL** to
   `https://YOUR_MACHINE.YOUR_TAILNET.ts.net/v1`.

To stop sharing later:

```bash
tailscale serve --https=443 localhost:11434 off
```

Do not use Tailscale Funnel for this: Funnel publishes the service to
the public internet, and Ollama has no login of its own.

## Option 2: Caddy with your own domain

[Caddy](https://caddyserver.com/docs/) obtains and renews a
publicly-trusted certificate automatically when a domain name points
at the computer and ports 80 and 443 reach it.

Save this as the `Caddyfile` on the computer running Ollama, replacing
the host name with yours:

```caddyfile
ollama.example.com {
	reverse_proxy 127.0.0.1:11434
}
```

Start it, then set **BASE URL** to `https://ollama.example.com/v1`:

```bash
caddy run --config Caddyfile
```

Two limits worth knowing:

- A LAN-only name such as `ollama.local` does not get a
  publicly-trusted certificate by default, so Spark will fail
  certificate validation. Use a real domain with a public
  certificate, or use Tailscale Serve above.
- The host name is public, and Ollama has no built-in login, so anyone
  who can reach the address can call your local Ollama. To require the
  bearer token that Spark already sends, replace the block above with:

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

  Then put `replace-with-a-long-secret` in Spark's **API KEY** field.

## Option 3: Cloudflare Tunnel

[Cloudflare Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/)
publishes a local service over HTTPS without opening any router ports.

For a quick test, this prints a temporary
`https://....trycloudflare.com` address that changes on every restart:

```bash
cloudflared tunnel --url http://localhost:11434
```

For a permanent address on a domain you control in Cloudflare:

```bash
cloudflared tunnel login
cloudflared tunnel create spark-ollama
cloudflared tunnel route dns spark-ollama ollama.example.com
```

Then point the tunnel ingress at Ollama in `~/.cloudflared/config.yml`
(the create step prints the tunnel id and credentials file to use):

```yaml
tunnel: YOUR_TUNNEL_ID
credentials-file: /path/to/YOUR_TUNNEL_ID.json
ingress:
  - hostname: ollama.example.com
    service: http://localhost:11434
  - service: http_status:404
```

Run `cloudflared tunnel run spark-ollama`, then set **BASE URL** to
`https://ollama.example.com/v1`.

As with a public Caddy host, anyone who knows this address can call
Ollama, because Ollama has no login of its own. Browser-based
Cloudflare Access checks will not work from Spark, which only sends a
bearer token. If you need a gate on a public address, put the Caddy
token check from Option 2 in front of Ollama and point the tunnel at
Caddy instead, or prefer Tailscale Serve.

## Troubleshooting

- Connection fails right away: check that you used `https://`, not
  `http://`, in **BASE URL**, and that the proxy or tunnel is running.
- Certificate errors: the endpoint is using a self-signed or internal
  CA certificate that Android does not trust. Use Tailscale Serve or a
  publicly-trusted certificate.
- `HTTP 404`: the base URL path is wrong, or the model name does not
  match `ollama list`. Re-run the `curl` test above from the phone's
  network path (with Tailscale connected, for Option 1).
- `401` with the Caddy token check: Spark's **API KEY** field must
  contain exactly the secret after `Bearer ` in the Caddyfile.
- Works from a computer but not from the phone: for Tailscale Serve,
  check that Tailscale is connected on the phone and the phone is
  signed in to the same tailnet. A cold model can also be slow to
  respond the first time; warm it up with `ollama run llama3.2` on the
  host computer.
