import { test } from 'node:test';
import assert from 'node:assert/strict';

test('pending credentials are memory-only and legacy storage is cleared', async () => {
  const storage = new Map([['pending_auth', 'old credential']]);
  globalThis.sessionStorage = { removeItem: key => storage.delete(key) };
  const auth = await import('../src/utils/pendingAuth.js');
  assert.equal(storage.has('pending_auth'), false);
  auth.setPendingAuth({ email: 'sample@example.test', password: 'example password', role: 'user' });
  assert.equal(auth.getPendingAuth().password, 'example password');
  assert.equal(storage.has('pending_auth'), false);
  const copy = auth.getPendingAuth();
  copy.password = 'changed';
  assert.equal(auth.getPendingAuth().password, 'example password');
  auth.clearPendingAuth();
  assert.equal(auth.getPendingAuth(), null);
  delete globalThis.sessionStorage;
});
