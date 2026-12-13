// Quiet Creek Tarot service worker. The engine writes VERSION (a hash of every object below)
// and FILES at compile. The shell refreshes on online navigation and falls back to
// its precached copy offline. A new build installs beside the old one and waits until the
// reader taps Update; a reading in progress is never reloaded out from under them.
const VERSION = '025a4f93d577';
const PREFIX = 'quiet-creek-tarot-';
const CACHE = PREFIX + VERSION;
const FILES = ["./", "assets/fonts/Archivo-Variable.c2193589.woff2", "assets/fonts/JetBrainsMono-Variable.98f8fe00.woff2", "assets/icons/quiet-creek-180.6d3f528a.png", "assets/icons/quiet-creek-192.0e794f91.png", "assets/icons/quiet-creek-512.73240595.png", "manifest.webmanifest", "assets/icons/quiet-creek-maskable-512.19c1933e.png"];
const SHELL = new URL('./', self.location).href;

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(FILES.map((f) => new Request(f, { cache: 'reload' })))));
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k.startsWith(PREFIX) && k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('message', (e) => {
  if (e.data === 'skip') self.skipWaiting();
});

self.addEventListener('fetch', (e) => {
  const req = e.request;
  if (req.method !== 'GET' || new URL(req.url).origin !== self.location.origin) return;
  if (req.mode === 'navigate') {
    e.respondWith((async () => {
      const cache = await caches.open(CACHE);
      const controller = new AbortController();
      const timeout = setTimeout(() => controller.abort(), 3000);
      try {
        const response = await fetch(req, { cache: 'no-cache', signal: controller.signal });
        if (response.ok) {
          await cache.put(SHELL, response.clone());
          return response;
        }
        return (await cache.match(SHELL)) || response;
      } catch (error) {
        const saved = await cache.match(SHELL);
        if (saved) return saved;
        throw error;
      } finally {
        clearTimeout(timeout);
      }
    })());
    return;
  }
  e.respondWith(caches.open(CACHE).then((c) => c.match(req)).then((hit) => hit || fetch(req)));
});
