// Compose resources (fonts, drawables) are fetched at runtime from ./composeResources, which Karma
// does not serve by default; without them every Material Symbols icon renders as its fallback text.
config.files.push({
  pattern: config.basePath + "/kotlin/composeResources/**",
  watched: false, included: false, served: true, nocache: false
});
config.proxies["/composeResources/"] = "/absolute" + config.basePath + "/kotlin/composeResources/";

// A Compose UI test runs as one async test: rendering several variants and waiting for the
// fonts takes longer than Mocha's 2 s default. Matches runComposeUiTest's own 60 s limit.
config.set({ client: { mocha: { timeout: 60000 } } });
