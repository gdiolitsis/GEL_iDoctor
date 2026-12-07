#!/usr/bin/env node
'use strict';
// Trusted administrator only. Never print raw email addresses or store credentials.
const {initializeApp, applicationDefault} = require('firebase-admin/app');
const {getFirestore, FieldValue} = require('firebase-admin/firestore');
const {giftKey} = require('./pro-policy');

async function main() {
  const emails = [1,2,3,4].map(n => process.env['GIFT_EMAIL_'+n]?.trim().toLowerCase());
  if (emails.some(e => !e)) throw new Error('Exactly four nonempty emails are required');
  const keys = emails.map(giftKey);
  if (new Set(keys).size !== 4) throw new Error('Duplicate recipient');
  initializeApp({credential: applicationDefault(), projectId: 'gel-idoctor'});
  const db = getFirestore();
  // One atomic batch: all four grants succeed together, or none is committed.
  const batch = db.batch();
  for (const key of keys) {
    batch.set(db.collection('pro_gift_accounts').doc(key), {
      enabled: true, expiresAt: null, updatedAt: FieldValue.serverTimestamp(),
    }, {merge: true});
  }
  await batch.commit();
  const snapshots = await db.getAll(...keys.map(k => db.collection('pro_gift_accounts').doc(k)));
  if (!snapshots.every(s => s.exists && s.data()?.enabled === true && !s.data()?.expiresAt)) {
    throw new Error('Grant verification failed; inspect Firestore manually');
  }
  console.log('Verified four permanent Gifted PRO grants. No other accounts changed.');
}
main().catch(e => {console.error(e.message); process.exitCode = 1;});
