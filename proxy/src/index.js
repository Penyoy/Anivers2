import express from 'express';
import dotenv from 'dotenv';
dotenv.config();

const app = express();
const PORT = Number(process.env.PORT || 3000);

// Upstream hosts come from environment only. A client can never choose a host,
// which keeps this endpoint free of SSRF.
const UPSTREAM = (process.env.UPSTREAM_API_URL || 'https://apps.animekita.org/api/v1.2.5').replace(/\/$/, '');
const ALT_UPSTREAM = (process.env.ALT_UPSTREAM_API_URL || 'https://users.animekita.org/api/v1.2.5').replace(/\/$/, '');
const UPSTREAM_KEY = process.env.UPSTREAM_API_KEY || '';

const UA_DART = 'Dart/3.9 (dart:io)';
const UA_FLUTTER = 'Flutter/2.5.3';

// Explicit CORS allowlist. Native Android requests do not send an Origin header,
// so they are unaffected. Set ALLOWED_ORIGINS for any browser consumer.
const ALLOWED_ORIGINS = (process.env.ALLOWED_ORIGINS || 'http://localhost:3000,http://localhost:5173')
  .split(',').map((s) => s.trim()).filter(Boolean);
const TRUST_PROXY = process.env.TRUST_PROXY === '1';
app.set('trust proxy', TRUST_PROXY ? 1 : false);

// Simple in-process rate limiter. For multi-instance deployments replace with
// Redis/Cloudflare rate limiting (see SECURITY.md).
const WINDOW_MS = 60_000;
const RATE_MAX = Number(process.env.RATE_MAX || 120);
const SEARCH_MAX = Number(process.env.SEARCH_MAX || 30);
const hits = new Map();

function rateAllowed(req, targetPath) {
  const ip = req.ip || req.socket?.remoteAddress || 'unknown';
  const limit = targetPath === '/search.php' ? SEARCH_MAX : RATE_MAX;
  const now = Date.now();
  const recent = (hits.get(ip) || []).filter((t) => now - t < WINDOW_MS);
  if (recent.length >= limit) return false;
  recent.push(now);
  hits.set(ip, recent);
  if (hits.size > 5000) {
    for (const [key, times] of hits) {
      if (!times.length || now - times[times.length - 1] > WINDOW_MS) hits.delete(key);
    }
  }
  return true;
}

const ALLOWED = new Set([
  '/baruupload.php', '/movie.php', '/rekomendasi.php', '/jadwal.php',
  '/search.php', '/series.php', '/genreseries.php',
]);
const QUERY_KEYS = {
  '/baruupload.php': ['page'],
  '/movie.php': [],
  '/rekomendasi.php': [],
  '/jadwal.php': [],
  '/search.php': ['keyword'],
  '/series.php': ['url'],
  '/series/episode/data.php': ['url'],
  '/genreseries.php': ['page', 'url'],
};
const SAFE_SLUG = /^[A-Za-z0-9_\-/.():%]{1,200}$/;
const SAFE_TEXT = /^[^\u0000-\u001F<>"'\\]{1,120}$/;
const BODY_FIELDS = {
  '/series.php': ['get', 'post_type', 'post_id', 'token'],
  '/series/episode/data.php': ['post_type', 'post_id', 'series_id', 'series_url', 'episode', 'token'],
};

function isAllowed(p) {
  if (ALLOWED.has(p)) return true;
  if (p.startsWith('/home/ongoing.php')) return true;
  if (p.startsWith('/series/episode/data.php')) return true;
  return false;
}

function queryKeyFor(p) {
  if (p.startsWith('/home/ongoing.php')) return ['page', 'type'];
  if (p.startsWith('/series/episode/data.php')) return QUERY_KEYS['/series/episode/data.php'];
  return QUERY_KEYS[p] || [];
}

function badRequest(res, message = 'Request tidak valid') {
  return res.status(400).json({ error: message });
}

function validateQuery(req, targetPath, res) {
  const allowedKeys = queryKeyFor(targetPath);
  for (const [key, value] of Object.entries(req.query)) {
    if (!allowedKeys.includes(key) || typeof value !== 'string') return badRequest(res);
    if (value.length > 200) return badRequest(res);
  }
  if ('page' in req.query) {
    const page = Number(req.query.page);
    if (!Number.isInteger(page) || page < 1 || page > 1000) return badRequest(res);
  }
  if ('type' in req.query) {
    if (!['all', 'movie', 'series', 'ongoing', 'completed'].includes(req.query.type)) return badRequest(res);
  }
  if ('keyword' in req.query) {
    const keyword = req.query.keyword.trim();
    if (keyword.length < 2 || keyword.length > 80 || !SAFE_TEXT.test(keyword)) return badRequest(res);
  }
  if ('url' in req.query && !SAFE_SLUG.test(req.query.url)) return badRequest(res);
  return null;
}

function parseBody(req) {
  const raw = req.body;
  if (raw == null || raw === '') return null;
  if (typeof raw === 'string') {
    if (raw.trim() === '') return null;
    try { return JSON.parse(raw); } catch { return undefined; }
  }
  if (typeof raw === 'object' && !Buffer.isBuffer(raw)) return raw;
  return undefined;
}

function validateBody(req, targetPath, res) {
  const expected = BODY_FIELDS[targetPath];
  if (!expected) {
    // jadwal.php and GET-only endpoints must not carry a body.
    const raw = req.body;
    const hasBody = raw !== undefined && raw !== null && raw !== '' &&
      !(typeof raw === 'object' && !Buffer.isBuffer(raw) && Object.keys(raw).length === 0);
    if (req.method === 'POST' && hasBody) { badRequest(res); return false; }
    return null;
  }
  const body = parseBody(req);
  if (body === undefined || body === null || typeof body !== 'object' || Array.isArray(body)) { badRequest(res); return false; }
  const keys = Object.keys(body);
  if (keys.some((k) => !expected.includes(k))) { badRequest(res, 'Field tidak dikenal'); return false; }
  for (const value of Object.values(body)) {
    if (typeof value !== 'string' || value.length > 512) { badRequest(res); return false; }
  }
  const id = body.post_id || body.series_id || '';
  if (id && !SAFE_SLUG.test(id)) { badRequest(res); return false; }
  return body;
}

app.use((req, res, next) => {
  const origin = req.headers.origin;
  if (origin && ALLOWED_ORIGINS.includes(origin)) {
    res.setHeader('Access-Control-Allow-Origin', origin);
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Accept, Authorization');
    res.setHeader('Vary', 'Origin');
  }
  res.setHeader('X-Content-Type-Options', 'nosniff');
  res.setHeader('X-Frame-Options', 'DENY');
  res.setHeader('Referrer-Policy', 'no-referrer');
  res.setHeader('Content-Security-Policy', "default-src 'none'; frame-ancestors 'none'; base-uri 'none'");
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});

app.use(express.text({ type: '*/*', limit: '64kb' }));
app.use(express.json({ limit: '64kb' }));

app.get('/health', (_req, res) => res.json({ status: 'ok', time: new Date().toISOString() }));
app.get('/api/health', (_req, res) => res.json({ status: 'ok', time: new Date().toISOString() }));

app.all('/api/*', async (req, res) => {
  const targetPath = req.path.replace(/^\/api/, '') || '/';
  if (!isAllowed(targetPath)) return res.status(404).json({ error: 'Endpoint tidak dikenal' });
  if (!rateAllowed(req, targetPath)) return res.status(429).json({ error: 'Terlalu banyak permintaan, coba lagi nanti' });
  if (validateQuery(req, targetPath, res)) return;
  const body = validateBody(req, targetPath, res);
  if (body === false) return;

  const query = new URLSearchParams(req.query).toString();
  const queryStr = query ? `?${query}` : '';
  const bases = targetPath.startsWith('/genreseries.php') ? [UPSTREAM, ALT_UPSTREAM] : [UPSTREAM];
  const headers = {
    accept: 'application/json',
    'user-agent': targetPath.startsWith('/series/episode/data.php') ? UA_FLUTTER : UA_DART,
  };
  if (UPSTREAM_KEY) headers['x-api-key'] = UPSTREAM_KEY;

  let payload;
  if (req.method === 'POST') {
    if (body && typeof body === 'object') {
      payload = JSON.stringify(body);
      headers['content-type'] = 'text/plain; charset=utf-8';
    }
  }

  for (const base of bases) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15000);
    try {
      const url = `${base}${targetPath}${queryStr}`;
      const response = await fetch(url, {
        method: req.method,
        headers,
        body: req.method === 'POST' ? payload : undefined,
        signal: controller.signal,
      });
      const text = await response.text();
      const head = text.slice(0, 500).toLowerCase();
      const isChallenge = head.includes('just a moment') || head.includes('cf-chl') ||
        (head.includes('<!doctype') && head.includes('cloudflare'));
      if (isChallenge) continue;

      res.status(response.status);
      const contentType = response.headers.get('content-type') || '';
      if (contentType.includes('application/json') || text.trim().startsWith('{') || text.trim().startsWith('[')) {
        res.setHeader('content-type', 'application/json; charset=utf-8');
      } else if (contentType) {
        res.setHeader('content-type', contentType);
      }
      const cfRay = response.headers.get('cf-ray');
      if (cfRay) res.setHeader('x-cf-ray', cfRay);
      return res.send(text);
    } catch (error) {
      console.warn('[proxy] upstream error:', targetPath, error?.message || 'unknown');
    } finally {
      clearTimeout(timer);
    }
  }
  return res.status(502).json({ error: 'Upstream tidak tersedia' });
});

app.use((_req, res) => res.status(404).json({ error: 'Gunakan /api/<path>.php' }));

app.listen(PORT, () => console.log(`[proxy] listening on :${PORT}`));
