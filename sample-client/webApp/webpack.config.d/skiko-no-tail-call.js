const path = require('path');

const TAIL_CALL_WRAPPER = /\(\.\.\.(\w+)\)\s*=>\s*\(\s*\w+\s*=\s*\w+\._\[[^\]]+\]\s*\)\(\.\.\.\1\)/;

config.module.rules.push({
    test: /skiko[^/\\]*\.mjs$/,
    use: [{ loader: path.resolve(__dirname, "../../../../sample-client/webApp/webpack/skiko-no-tail-call.cjs") }]
});

config.plugins.push({
    apply(compiler) {
        compiler.hooks.thisCompilation.tap("SkikoNoTailCallGuard", (compilation) => {
            compilation.hooks.processAssets.tap(
                { name: "SkikoNoTailCallGuard", stage: compiler.webpack.Compilation.PROCESS_ASSETS_STAGE_ANALYSE },
                (assets) => {
                    const survivors = [];
                    for (const name of Object.keys(assets)) {
                        if (!/\.m?js$/.test(name)) continue;
                        if (TAIL_CALL_WRAPPER.test(assets[name].source().toString())) survivors.push(name);
                    }
                    if (survivors.length > 0) {
                        compilation.errors.push(new compiler.webpack.WebpackError(
                            "Skiko tail-call wrappers survived in: " + survivors.join(", ") + ". Safari 27.2 renders a blank page with them."
                        ));
                    }
                    if (!global.__skikoNoTailCallRewritten) {
                        compilation.errors.push(new compiler.webpack.WebpackError(
                            "skiko-no-tail-call matched no Skiko wrapper; the wrapper shape probably changed."
                        ));
                    }
                }
            );
        });
    }
});
