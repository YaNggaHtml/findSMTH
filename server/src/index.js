import 'dotenv/config'
import { serve } from '@hono/node-server'
import { Hono } from 'hono'
import { cors } from 'hono/cors'
import { logger } from 'hono/logger'
import fs from 'node:fs'
import path from 'node:path'
import { openDatabase, userToPublic, cardRowToJson } from './db.js'
import {
  authMiddleware,
  hashPassword,
  newUserId,
  signToken,
  validateEmail,
  validateHandle,
  verifyPassword
} from './auth.js'
import { v4 as uuidv4 } from 'uuid'

const PORT = Number(process.env.PORT || 3000)
const HOST = process.env.HOST || '0.0.0.0'
const JWT_SECRET = process.env.JWT_SECRET || 'dev-only-change-in-production'
const DATABASE_PATH = process.env.DATABASE_PATH || './data/findsmth.db'
const UPLOAD_DIR = process.env.UPLOAD_DIR || './data/uploads'
const PUBLIC_BASE_URL = (process.env.PUBLIC_BASE_URL || `http://localhost:${PORT}`).replace(/\/$/, '')
const GEMINI_API_KEY = process.env.GEMINI_API_KEY || ''
const AI_RATE_LIMIT = Number(process.env.AI_RATE_LIMIT_PER_HOUR || 30)

fs.mkdirSync(UPLOAD_DIR, { recursive: true })
const db = openDatabase(DATABASE_PATH)

const aiUsage = new Map()

const app = new Hono()
app.use('*', logger())
app.use('*', cors({
  origin: '*',
  allowMethods: ['GET', 'POST', 'PUT', 'DELETE', 'OPTIONS'],
  allowHeaders: ['Content-Type', 'Authorization']
}))

app.get('/health', (c) => c.json({
  ok: true,
  service: 'findsmth-api',
  version: '1.0.0',
  geminiProxy: Boolean(GEMINI_API_KEY)
}))

app.get('/uploads/:filename', async (c) => {
  const filename = path.basename(c.req.param('filename'))
  const filePath = path.join(UPLOAD_DIR, filename)
  if (!fs.existsSync(filePath)) return c.notFound()
  const data = fs.readFileSync(filePath)
  const ext = path.extname(filename).toLowerCase()
  const type = ext === '.png' ? 'image/png' : ext === '.webp' ? 'image/webp' : 'image/jpeg'
  return c.body(data, 200, { 'Content-Type': type, 'Cache-Control': 'public, max-age=86400' })
})

// --- Auth ---
app.post('/v1/auth/register', async (c) => {
  const body = await c.req.json().catch(() => ({}))
  const email = String(body.email || '').trim().toLowerCase()
  const password = String(body.password || '')
  const displayName = String(body.displayName || body.display_name || '').trim()
  let handle = String(body.handle || '').trim().toLowerCase()

  if (!validateEmail(email)) return c.json({ error: 'INVALID_EMAIL' }, 400)
  if (password.length < 6) return c.json({ error: 'WEAK_PASSWORD' }, 400)
  if (displayName.length < 2) return c.json({ error: 'INVALID_NAME' }, 400)
  if (!handle) handle = email.split('@')[0].replace(/[^a-z0-9_]/g, '_').slice(0, 20)
  if (!validateHandle(handle)) return c.json({ error: 'INVALID_HANDLE' }, 400)

  const existing = db.prepare('SELECT id FROM users WHERE email = ?').get(email)
  if (existing) return c.json({ error: 'EMAIL_TAKEN' }, 409)

  const handleTaken = db.prepare('SELECT id FROM users WHERE handle = ?').get(handle)
  if (handleTaken) return c.json({ error: 'HANDLE_TAKEN' }, 409)

  const id = newUserId()
  const passwordHash = await hashPassword(password)
  const now = Date.now()

  db.prepare(`
    INSERT INTO users (id, email, password_hash, display_name, handle, created_at)
    VALUES (?, ?, ?, ?, ?, ?)
  `).run(id, email, passwordHash, displayName, handle, now)

  const user = db.prepare('SELECT * FROM users WHERE id = ?').get(id)
  const token = await signToken(user, JWT_SECRET)

  return c.json({ token, user: userToPublic(user) }, 201)
})

app.post('/v1/auth/login', async (c) => {
  const body = await c.req.json().catch(() => ({}))
  const email = String(body.email || '').trim().toLowerCase()
  const password = String(body.password || '')

  const user = db.prepare('SELECT * FROM users WHERE email = ?').get(email)
  if (!user) return c.json({ error: 'INVALID_CREDENTIALS' }, 401)

  const ok = await verifyPassword(password, user.password_hash)
  if (!ok) return c.json({ error: 'INVALID_CREDENTIALS' }, 401)

  const token = await signToken(user, JWT_SECRET)
  return c.json({ token, user: userToPublic(user) })
})

app.get('/v1/auth/me', authMiddleware(JWT_SECRET), (c) => {
  const auth = c.get('user')
  const user = db.prepare('SELECT * FROM users WHERE id = ?').get(auth.uid)
  if (!user) return c.json({ error: 'NOT_FOUND' }, 404)
  return c.json({ user: userToPublic(user) })
})

// --- Feed ---
app.get('/v1/feed', (c) => {
  const limit = Math.min(Number(c.req.query('limit') || 20), 50)
  const cursor = Number(c.req.query('cursor') || 0) || Number.MAX_SAFE_INTEGER

  const rows = db.prepare(`
    SELECT d.id AS discovery_id, d.discovered_at,
           u.display_name, u.handle,
           c.*
    FROM discoveries d
    JOIN users u ON u.id = d.user_id
    JOIN cards c ON c.sync_id = d.card_sync_id
    WHERE d.discovered_at < ? AND c.deleted_at IS NULL
    ORDER BY d.discovered_at DESC
    LIMIT ?
  `).all(cursor, limit)

  const items = rows.map((row) => ({
    id: row.discovery_id,
    userName: row.display_name,
    userHandle: row.handle,
    discoveredAt: row.discovered_at,
    card: cardRowToJson(row, PUBLIC_BASE_URL)
  }))

  const nextCursor = items.length === limit ? items[items.length - 1].discoveredAt : null
  return c.json({ items, nextCursor })
})

app.post('/v1/feed', authMiddleware(JWT_SECRET), async (c) => {
  const auth = c.get('user')
  const body = await c.req.json().catch(() => ({}))
  const syncId = String(body.syncId || body.cardSyncId || '').trim()
  if (!syncId) return c.json({ error: 'SYNC_ID_REQUIRED' }, 400)

  const card = db.prepare(`
    SELECT * FROM cards WHERE sync_id = ? AND user_id = ? AND deleted_at IS NULL
  `).get(syncId, auth.uid)
  if (!card) return c.json({ error: 'CARD_NOT_FOUND' }, 404)

  const existing = db.prepare('SELECT id FROM discoveries WHERE card_sync_id = ?').get(syncId)
  if (existing) {
    return c.json({ id: existing.id, alreadyPublished: true })
  }

  const id = uuidv4()
  const now = Date.now()
  db.prepare(`
    INSERT INTO discoveries (id, user_id, card_sync_id, discovered_at)
    VALUES (?, ?, ?, ?)
  `).run(id, auth.uid, syncId, now)

  const user = db.prepare('SELECT * FROM users WHERE id = ?').get(auth.uid)
  return c.json({
    id,
    userName: user.display_name,
    userHandle: user.handle,
    discoveredAt: now,
    card: cardRowToJson(card, PUBLIC_BASE_URL)
  }, 201)
})

// --- Cards sync ---
app.get('/v1/cards', authMiddleware(JWT_SECRET), (c) => {
  const auth = c.get('user')
  const rows = db.prepare(`
    SELECT * FROM cards WHERE user_id = ? AND deleted_at IS NULL ORDER BY updated_at DESC
  `).all(auth.uid)

  return c.json({
    cards: rows.map((row) => cardRowToJson(row, PUBLIC_BASE_URL))
  })
})

app.put('/v1/cards/:syncId', authMiddleware(JWT_SECRET), async (c) => {
  const auth = c.get('user')
  const syncId = c.req.param('syncId')
  const body = await c.req.json().catch(() => ({}))
  const now = Date.now()

  const skills = Array.isArray(body.skills) ? body.skills.slice(0, 2) : []
  const name = String(body.name || '').trim()
  if (!name) return c.json({ error: 'NAME_REQUIRED' }, 400)

  const existing = db.prepare('SELECT * FROM cards WHERE sync_id = ?').get(syncId)
  if (existing && existing.user_id !== auth.uid) {
    return c.json({ error: 'FORBIDDEN' }, 403)
  }

  const photoUrl = String(body.photoUrl || body.photo_url || existing?.photo_url || '')
  const createdAt = Number(body.createdAt || body.created_at || existing?.created_at || now)

  if (existing) {
    db.prepare(`
      UPDATE cards SET
        name = ?, description = ?, rarity = ?, type = ?, cp = ?, attack = ?, defense = ?,
        photo_url = ?, updated_at = ?, is_ai_generated = ?, ai_note = ?, skills_json = ?, deleted_at = NULL
      WHERE sync_id = ? AND user_id = ?
    `).run(
      name,
      String(body.description || ''),
      String(body.rarity || 'COMMON').toUpperCase(),
      String(body.type || ''),
      Number(body.cp || 0),
      Number(body.attack || 0),
      Number(body.defense || 0),
      photoUrl,
      now,
      body.isAiGenerated || body.is_ai_generated ? 1 : 0,
      String(body.aiNote || body.ai_note || ''),
      JSON.stringify(skills),
      syncId,
      auth.uid
    )
  } else {
    db.prepare(`
      INSERT INTO cards (
        sync_id, user_id, name, description, rarity, type, cp, attack, defense,
        photo_url, created_at, updated_at, is_ai_generated, ai_note, skills_json
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `).run(
      syncId,
      auth.uid,
      name,
      String(body.description || ''),
      String(body.rarity || 'COMMON').toUpperCase(),
      String(body.type || ''),
      Number(body.cp || 0),
      Number(body.attack || 0),
      Number(body.defense || 0),
      photoUrl,
      createdAt,
      now,
      body.isAiGenerated || body.is_ai_generated ? 1 : 0,
      String(body.aiNote || body.ai_note || ''),
      JSON.stringify(skills)
    )
  }

  const row = db.prepare('SELECT * FROM cards WHERE sync_id = ?').get(syncId)
  return c.json({ card: cardRowToJson(row, PUBLIC_BASE_URL) })
})

app.delete('/v1/cards/:syncId', authMiddleware(JWT_SECRET), (c) => {
  const auth = c.get('user')
  const syncId = c.req.param('syncId')
  const now = Date.now()

  const result = db.prepare(`
    UPDATE cards SET deleted_at = ?, updated_at = ?
    WHERE sync_id = ? AND user_id = ?
  `).run(now, now, syncId, auth.uid)

  if (result.changes === 0) return c.json({ error: 'NOT_FOUND' }, 404)
  db.prepare('DELETE FROM discoveries WHERE card_sync_id = ?').run(syncId)
  return c.json({ ok: true })
})

app.post('/v1/cards/:syncId/photo', authMiddleware(JWT_SECRET), async (c) => {
  const auth = c.get('user')
  const syncId = c.req.param('syncId')

  const card = db.prepare(`
    SELECT * FROM cards WHERE sync_id = ? AND user_id = ? AND deleted_at IS NULL
  `).get(syncId, auth.uid)
  if (!card) return c.json({ error: 'CARD_NOT_FOUND' }, 404)

  const body = await c.req.parseBody({ all: true })
  const file = body.photo || body.file
  if (!file || typeof file === 'string') return c.json({ error: 'FILE_REQUIRED' }, 400)
  if (file.size > 5 * 1024 * 1024) return c.json({ error: 'FILE_TOO_LARGE' }, 413)

  const ext = file.type === 'image/png' ? '.png' : file.type === 'image/webp' ? '.webp' : '.jpg'
  const filename = `${syncId}${ext}`
  const buffer = Buffer.from(await file.arrayBuffer())
  fs.writeFileSync(path.join(UPLOAD_DIR, filename), buffer)

  const photoUrl = `/uploads/${filename}`
  const now = Date.now()
  db.prepare('UPDATE cards SET photo_url = ?, updated_at = ? WHERE sync_id = ?').run(photoUrl, now, syncId)

  const fullUrl = `${PUBLIC_BASE_URL}${photoUrl}`
  return c.json({ photoUrl: fullUrl, photoPath: fullUrl })
})

// --- Duel opponent from real feed ---
app.get('/v1/duels/opponent', authMiddleware(JWT_SECRET), (c) => {
  const auth = c.get('user')
  const rows = db.prepare(`
    SELECT d.id AS discovery_id, d.discovered_at,
           u.display_name, u.handle,
           c.*
    FROM discoveries d
    JOIN users u ON u.id = d.user_id
    JOIN cards c ON c.sync_id = d.card_sync_id
    WHERE d.user_id != ? AND c.deleted_at IS NULL
    ORDER BY RANDOM()
    LIMIT 12
  `).all(auth.uid)

  if (rows.length < 3) {
    return c.json({ error: 'NOT_ENOUGH_PLAYERS' }, 503)
  }

  const anchor = rows[0]
  const deck = rows.slice(0, 3).map((row) => cardRowToJson(row, PUBLIC_BASE_URL))

  return c.json({
    displayName: anchor.display_name,
    handle: anchor.handle,
    deck
  })
})

// --- Gemini proxy (optional) ---
function checkAiRateLimit(uid) {
  const now = Date.now()
  const hourAgo = now - 60 * 60 * 1000
  let times = aiUsage.get(uid) || []
  times = times.filter((t) => t > hourAgo)
  if (times.length >= AI_RATE_LIMIT) return false
  times.push(now)
  aiUsage.set(uid, times)
  return true
}

app.post('/v1/ai/generate-content', authMiddleware(JWT_SECRET), async (c) => {
  if (!GEMINI_API_KEY) return c.json({ error: 'AI_NOT_CONFIGURED' }, 503)

  const auth = c.get('user')
  if (!checkAiRateLimit(auth.uid)) return c.json({ error: 'RATE_LIMIT' }, 429)

  const body = await c.req.json().catch(() => ({}))
  const model = String(body.model || 'gemini-2.0-flash')
  const prompt = String(body.prompt || '')
  const imageBase64 = body.imageBase64 || null

  if (!prompt) return c.json({ error: 'PROMPT_REQUIRED' }, 400)

  const parts = [{ text: prompt }]
  if (imageBase64) {
    const mime = String(body.mimeType || 'image/jpeg')
    parts.push({ inline_data: { mime_type: mime, data: imageBase64 } })
  }

  const response = await fetch(
    `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${GEMINI_API_KEY}`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ contents: [{ parts }] })
    }
  )

  const data = await response.json()
  if (!response.ok) {
    return c.json({ error: 'GEMINI_ERROR', details: data }, response.status)
  }

  const text = data?.candidates?.[0]?.content?.parts?.map((p) => p.text).join('') || ''
  return c.json({ text })
})

app.notFound((c) => c.json({ error: 'NOT_FOUND' }, 404))

console.log(`FindSMTH API → ${PUBLIC_BASE_URL}`)
serve({ fetch: app.fetch, port: PORT, hostname: HOST })
