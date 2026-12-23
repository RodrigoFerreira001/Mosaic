config.devServer = {
    ...config.devServer,
    port: 5080,
    open: process.env.MOSAIC_OPEN_BROWSER !== "false",
    headers: {
        "Cross-Origin-Opener-Policy": "same-origin",
        "Cross-Origin-Embedder-Policy": "require-corp",
    }
}