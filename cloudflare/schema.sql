-- Base de datos D1 para Mi Avance
CREATE TABLE IF NOT EXISTS usuarios (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  email      TEXT NOT NULL UNIQUE,
  nombre     TEXT NOT NULL DEFAULT '',
  pass_hash  TEXT NOT NULL,
  pass_salt  TEXT NOT NULL,
  creado     TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS sesiones (
  token      TEXT PRIMARY KEY,
  usuario_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  creada     TEXT NOT NULL DEFAULT (datetime('now')),
  expira     TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_sesiones_usuario ON sesiones(usuario_id);

CREATE TABLE IF NOT EXISTS respaldos (
  usuario_id   INTEGER PRIMARY KEY REFERENCES usuarios(id) ON DELETE CASCADE,
  datos        TEXT NOT NULL,
  actualizado  TEXT NOT NULL DEFAULT (datetime('now'))
);
