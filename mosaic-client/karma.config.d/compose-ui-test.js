// Compose resources (fonts, drawables) are fetched at runtime from ./composeResources, which Karma
// does not serve by default; without them every Material Symbols icon renders as its fallback text.
config.files.push({
  pattern: config.basePath + "/kotlin/composeResources/**",
  watched: false, included: false, served: true, nocache: false
});
config.proxies["/composeResources/"] = "/absolute" + config.basePath + "/kotlin/composeResources/";

// A Compose UI test runs as one async test: rendering several variants and waiting for the
// fonts takes longer than Mocha's 2 s default. Matches runComposeUiTest's own 60 s limit.
// Karma hears from the browser only when a test ends, so its own limit (30 s) has to be the longer one.
config.set({ client: { mocha: { timeout: 60000 } }, browserNoActivityTimeout: 90000 });

// The local database runs SQLite over the origin's private file system, which needs a
// cross-origin isolated page, the same headers the PWA's service worker adds in production.
config.set({
  customHeaders: [
    { match: ".*", name: "Cross-Origin-Opener-Policy", value: "same-origin" },
    { match: ".*", name: "Cross-Origin-Embedder-Policy", value: "require-corp" }
  ]
});
