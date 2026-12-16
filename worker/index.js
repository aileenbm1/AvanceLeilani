import { handleApi } from "./api.js";

const REPO = "aileenbm1/AvanceLeilani";
const APK_URL = `https://github.com/${REPO}/releases/download/ultima-version/MiAvance.apk`;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname.startsWith("/api/")) {
      return handleApi(request, env, url.pathname.slice(5).replace(/\/+$/, ""));
    }

    // Siempre la versión más reciente que construyó GitHub
    if (url.pathname === "/MiAvance.apk") {
      return Response.redirect(APK_URL, 302);
    }

    if (url.pathname === "/version.txt") {
      try {
        const r = await fetch(`https://api.github.com/repos/${REPO}/releases/tags/ultima-version`, {
          headers: { "user-agent": "mi-avance-worker", accept: "application/vnd.github+json" },
          cf: { cacheTtl: 300, cacheEverything: true },
        });
        const j = await r.json();
        const fecha = new Date(j.published_at).toLocaleString("es-MX", { timeZone: "America/Mexico_City", dateStyle: "short", timeStyle: "short" });
        const num = (j.name || "").match(/#(\d+)/);
        return new Response(`Versión 1.0.${num ? num[1] : "?"} · ${fecha}`, { headers: { "content-type": "text/plain; charset=utf-8" } });
      } catch (e) {
        return new Response("Última versión", { headers: { "content-type": "text/plain; charset=utf-8" } });
      }
    }

    return env.ASSETS.fetch(request);
  },
};
