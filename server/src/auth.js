import bcrypt from 'bcryptjs'
import { SignJWT, jwtVerify } from 'jose'
import { v4 as uuidv4 } from 'uuid'

const HANDLE_RE = /^[a-zA-Z0-9_]{3,20}$/
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export function validateEmail(email) {
  return EMAIL_RE.test(email)
}

export function validateHandle(handle) {
  return HANDLE_RE.test(handle)
}

export async function hashPassword(password) {
  return bcrypt.hash(password, 12)
}

export async function verifyPassword(password, hash) {
  return bcrypt.compare(password, hash)
}

export function newUserId() {
  return uuidv4()
}

export async function signToken(user, secret) {
  const key = new TextEncoder().encode(secret)
  return new SignJWT({
    email: user.email,
    handle: user.handle,
    displayName: user.display_name
  })
    .setProtectedHeader({ alg: 'HS256' })
    .setSubject(user.id)
    .setIssuedAt()
    .setExpirationTime('30d')
    .sign(key)
}

export async function verifyToken(token, secret) {
  const key = new TextEncoder().encode(secret)
  const { payload } = await jwtVerify(token, key)
  return {
    uid: payload.sub,
    email: payload.email,
    handle: payload.handle,
    displayName: payload.displayName
  }
}

export function authMiddleware(secret) {
  return async (c, next) => {
    const header = c.req.header('Authorization') || ''
    const token = header.startsWith('Bearer ') ? header.slice(7).trim() : ''
    if (!token) {
      return c.json({ error: 'UNAUTHORIZED' }, 401)
    }
    try {
      const user = await verifyToken(token, secret)
      c.set('user', user)
      await next()
    } catch {
      return c.json({ error: 'INVALID_TOKEN' }, 401)
    }
  }
}

export function optionalAuth(secret) {
  return async (c, next) => {
    const header = c.req.header('Authorization') || ''
    const token = header.startsWith('Bearer ') ? header.slice(7).trim() : ''
    if (token) {
      try {
        c.set('user', await verifyToken(token, secret))
      } catch {
        // ignore invalid token for public routes
      }
    }
    await next()
  }
}
