# FindSMTH API Server

Backend for the FindSMTH Android app: accounts, card sync, global feed, photo storage, optional Gemini proxy.

## Free deployment (Render.com)

1. Create account at [render.com](https://render.com)
2. Push this repo to GitHub
3. **New → Blueprint** → select repo → Render reads `render.yaml`
4. In dashboard set:
   - `PUBLIC_BASE_URL` = your Render URL, e.g. `https://findsmth-api.onrender.com`
   - `GEMINI_API_KEY` = (optional) your Google AI key for server-side card generation
5. Wait for deploy → open `https://your-app.onrender.com/health`

> **Note:** Render free tier sleeps after 15 min idle. First request may take ~30s to wake up. For production with more users, upgrade to paid ($7/mo) or use [Fly.io](https://fly.io) / [Railway](https://railway.app).

## Local development

```bash
cd server
cp .env.example .env
# Edit JWT_SECRET in .env
npm install
npm run dev
```

API: `http://localhost:3000/health`

## Android app setup

In project `local.properties`:

```properties
API_BASE_URL=http://10.0.2.2:3000
```

(`10.0.2.2` = host machine from Android emulator)

For a real device on the same Wi‑Fi, use your PC IP: `http://192.168.x.x:3000`

Rebuild the APK. In **Settings** → **Server account** → register → sync.

## API endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/health` | — | Health check |
| POST | `/v1/auth/register` | — | Create account |
| POST | `/v1/auth/login` | — | Login → JWT |
| GET | `/v1/auth/me` | Bearer | Current user |
| GET | `/v1/feed` | — | Global discoveries feed |
| POST | `/v1/feed` | Bearer | Publish card to feed |
| GET | `/v1/cards` | Bearer | Download user cards |
| PUT | `/v1/cards/:syncId` | Bearer | Upload/upsert card |
| DELETE | `/v1/cards/:syncId` | Bearer | Delete card |
| POST | `/v1/cards/:syncId/photo` | Bearer | Upload card photo |
| GET | `/v1/duels/opponent` | Bearer | Random real opponent |
| POST | `/v1/ai/generate-content` | Bearer | Gemini proxy (if key set) |

## Security

- Passwords hashed with bcrypt (cost 12)
- JWT tokens, 30-day expiry
- Max upload 5 MB
- AI rate limit: 30 req/user/hour (configurable)
- Set a strong `JWT_SECRET` in production

## Data

SQLite database + uploaded images stored on persistent disk (`/data` on Render).
