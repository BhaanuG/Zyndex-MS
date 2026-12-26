// Credentials are deliberately scoped to the current document, not Web Storage.
// Reloading or opening a new tab requires a fresh login.
let pendingAuth = null;

function discardLegacyStorage() {
  try {
    globalThis.sessionStorage?.removeItem('pending_auth');
  } catch {
    // In-memory auth continues if the browser disables Web Storage.
  }
}

discardLegacyStorage();

export function setPendingAuth(value) {
  discardLegacyStorage();
  pendingAuth = { ...value };
}

export function getPendingAuth() {
  discardLegacyStorage();
  return pendingAuth ? { ...pendingAuth } : null;
}

export function clearPendingAuth() {
  pendingAuth = null;
  discardLegacyStorage();
}
