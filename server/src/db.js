import { DatabaseSync } from 'node:sqlite'
import fs from 'node:fs'
import path from 'node:path'

export function openDatabase(databasePath) {
  const dir = path.dirname(databasePath)
  fs.mkdirSync(dir, { recursive: true })

  const db = new DatabaseSync(databasePath)
  db.exec('PRAGMA foreign_keys = ON')

  db.exec(`
    CREATE TABLE IF NOT EXISTS users (
      id TEXT PRIMARY KEY,
      email TEXT NOT NULL UNIQUE COLLATE NOCASE,
      password_hash TEXT NOT NULL,
      display_name TEXT NOT NULL,
      handle TEXT NOT NULL UNIQUE COLLATE NOCASE,
      created_at INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS cards (
      sync_id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
      name TEXT NOT NULL,
      description TEXT NOT NULL DEFAULT '',
      rarity TEXT NOT NULL DEFAULT 'COMMON',
      type TEXT NOT NULL DEFAULT '',
      cp INTEGER NOT NULL DEFAULT 0,
      attack INTEGER NOT NULL DEFAULT 0,
      defense INTEGER NOT NULL DEFAULT 0,
      photo_url TEXT NOT NULL DEFAULT '',
      created_at INTEGER NOT NULL,
      updated_at INTEGER NOT NULL,
      is_ai_generated INTEGER NOT NULL DEFAULT 0,
      ai_note TEXT NOT NULL DEFAULT '',
      skills_json TEXT NOT NULL DEFAULT '[]',
      deleted_at INTEGER
    );

    CREATE INDEX IF NOT EXISTS idx_cards_user ON cards(user_id);
    CREATE INDEX IF NOT EXISTS idx_cards_updated ON cards(updated_at);

    CREATE TABLE IF NOT EXISTS discoveries (
      id TEXT PRIMARY KEY,
      user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
      card_sync_id TEXT NOT NULL REFERENCES cards(sync_id) ON DELETE CASCADE,
      discovered_at INTEGER NOT NULL
    );

    CREATE INDEX IF NOT EXISTS idx_discoveries_time ON discoveries(discovered_at DESC);
    CREATE UNIQUE INDEX IF NOT EXISTS idx_discoveries_card ON discoveries(card_sync_id);
  `)

  return db
}

export function userToPublic(row) {
  return {
    uid: row.id,
    email: row.email,
    displayName: row.display_name,
    handle: row.handle,
    createdAt: row.created_at
  }
}

export function cardRowToJson(row, publicBaseUrl) {
  let skills = []
  try {
    skills = JSON.parse(row.skills_json || '[]')
  } catch {
    skills = []
  }
  const photoUrl = row.photo_url || ''
  const photoPath = photoUrl.startsWith('http')
    ? photoUrl
    : photoUrl
      ? `${publicBaseUrl}${photoUrl}`
      : ''

  return {
    syncId: row.sync_id,
    name: row.name,
    description: row.description,
    rarity: row.rarity,
    type: row.type,
    cp: row.cp,
    attack: row.attack,
    defense: row.defense,
    photoUrl,
    photoPath,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
    isAiGenerated: Boolean(row.is_ai_generated),
    aiNote: row.ai_note,
    skills
  }
}
