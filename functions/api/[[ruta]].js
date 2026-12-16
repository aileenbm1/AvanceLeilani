// API de Mi Avance (Cloudflare Pages Functions + D1, binding "DB")
// POST /api/registro {email, password, nombre}
// POST /api/login    {email, password}
// POST /api/salir
// GET  /api/datos            -> {datos, actualizado}
// PUT  /api/datos {datos}    -> {actualizado}

const ITER = 100000;
const enc = new TextEncoder();

function json(body, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: { "content-type": "application/json; charset=utf-8" } });
}
const b64 = (buf) => btoa(String.fromCharCode(...new Uint8Array(buf)));

async function hashPass(password, saltB64) {
  const salt = Uint8Array.from(atob(saltB64), (c) => c.charCodeAt(0));
  const key = await crypto.subtle.importKey("raw", enc.encode(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await crypto.subtle.deriveBits({ name: "PBKDF2", hash: "SHA-256", salt, iterations: ITER }, key, 256);
  return b64(bits);
}

function sameText(a, b) {
  if (a.length !== b.length) return false;
  let r = 0;
  for (let i = 0; i < a.length; i++) r |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return r === 0;
}

async function newSession(db, userId) {
  const token = b64(crypto.getRandomValues(new Uint8Array(32))).replace(/[+/=]/g, (c) => ({ "+": "-", "/": "_", "=": "" }[c]));
  await db.prepare("INSERT INTO sesiones (token, usuario_id, expira) VALUES (?, ?, datetime('now', '+365 days'))").bind(token, userId).run();
  return token;
}

async function currentUser(db, request) {
  const auth = request.headers.get("authorization") || "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7) : "";
  if (!token) return null;
  return db.prepare(
    "SELECT u.id, u.email, u.nombre FROM sesiones s JOIN usuarios u ON u.id = s.usuario_id WHERE s.token = ? AND s.expira > datetime('now')"
  ).bind(token).first();
}

export async function onRequest({ request, env, params }) {
  const db = env.DB;
  if (!db) return json({ error: "Falta conectar la base de datos D1 con el nombre DB" }, 500);
  const ruta = (params.ruta || []).join("/");
  const m = request.method;

  try {
    if (ruta === "registro" && m === "POST") {
      const { email, password, nombre } = await request.json();
      const mail = String(email || "").trim().toLowerCase();
      if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(mail)) return json({ error: "Correo no válido" }, 400);
      if (String(password || "").length < 6) return json({ error: "La contraseña debe tener al menos 6 caracteres" }, 400);
      const existe = await db.prepare("SELECT id FROM usuarios WHERE email = ?").bind(mail).first();
      if (existe) return json({ error: "Ya existe una cuenta con ese correo" }, 409);
      const salt = b64(crypto.getRandomValues(new Uint8Array(16)));
      const hash = await hashPass(password, salt);
      const r = await db.prepare("INSERT INTO usuarios (email, nombre, pass_hash, pass_salt) VALUES (?, ?, ?, ?)")
        .bind(mail, String(nombre || "").trim(), hash, salt).run();
      const id = r.meta.last_row_id;
      return json({ token: await newSession(db, id), email: mail, nombre: String(nombre || "").trim() });
    }

    if (ruta === "login" && m === "POST") {
      const { email, password } = await request.json();
      const mail = String(email || "").trim().toLowerCase();
      const u = await db.prepare("SELECT id, email, nombre, pass_hash, pass_salt FROM usuarios WHERE email = ?").bind(mail).first();
      if (!u || !sameText(await hashPass(String(password || ""), u.pass_salt), u.pass_hash)) {
        return json({ error: "Correo o contraseña incorrectos" }, 401);
      }
      return json({ token: await newSession(db, u.id), email: u.email, nombre: u.nombre });
    }

    const user = await currentUser(db, request);
    if (!user) return json({ error: "Sesión no válida, vuelve a iniciar sesión" }, 401);

    if (ruta === "salir" && m === "POST") {
      const token = request.headers.get("authorization").slice(7);
      await db.prepare("DELETE FROM sesiones WHERE token = ?").bind(token).run();
      return json({ ok: true });
    }

    if (ruta === "datos" && m === "GET") {
      const r = await db.prepare("SELECT datos, actualizado FROM respaldos WHERE usuario_id = ?").bind(user.id).first();
      return json({ email: user.email, nombre: user.nombre, datos: r ? r.datos : null, actualizado: r ? r.actualizado : null });
    }

    if (ruta === "datos" && m === "PUT") {
      const { datos } = await request.json();
      if (typeof datos !== "string" || datos.length < 2) return json({ error: "Datos vacíos" }, 400);
      if (datos.length > 1900000) return json({ error: "Respaldo demasiado grande" }, 413);
      await db.prepare(
        "INSERT INTO respaldos (usuario_id, datos, actualizado) VALUES (?, ?, datetime('now')) " +
        "ON CONFLICT(usuario_id) DO UPDATE SET datos = excluded.datos, actualizado = excluded.actualizado"
      ).bind(user.id, datos).run();
      const r = await db.prepare("SELECT actualizado FROM respaldos WHERE usuario_id = ?").bind(user.id).first();
      return json({ actualizado: r.actualizado });
    }

    return json({ error: "Ruta no encontrada" }, 404);
  } catch (e) {
    return json({ error: "Error del servidor: " + (e && e.message ? e.message : e) }, 500);
  }
}
