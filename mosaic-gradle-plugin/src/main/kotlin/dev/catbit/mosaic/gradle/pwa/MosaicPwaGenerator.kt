package dev.catbit.mosaic.gradle.pwa

import org.gradle.api.GradleException
import java.awt.Color
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.security.MessageDigest
import javax.imageio.ImageIO

internal data class PwaOptions(
    val name: String,
    val shortName: String,
    val description: String?,
    val themeColor: String,
    val backgroundColor: String,
    val display: String,
    val crossOriginIsolation: Boolean,
    val edgeToEdge: Boolean = false,
)

internal object MosaicPwaGenerator {

    const val SERVICE_WORKER = "sw.js"
    const val MANIFEST = "manifest.webmanifest"
    const val ICONS_DIRECTORY = "pwa"
    const val PRECACHE_MESSAGE = "mosaic-pwa-precache"
    const val INJECTION_START = "<!--mosaic-pwa:start-->"
    const val INJECTION_END = "<!--mosaic-pwa:end-->"

    private const val MIN_ICON_SIZE = 512
    private const val MASKABLE_CONTENT_RATIO = 0.8
    private const val HASH_LENGTH = 12
    private val DISPLAY_MODES = setOf("standalone", "fullscreen", "minimal-ui", "browser")
    private val EXCLUDED_FROM_PRECACHE = setOf(SERVICE_WORKER, "coi-serviceworker.js", ".DS_Store")

    fun generate(distribution: File, icon: File, options: PwaOptions) {
        require(options.display in DISPLAY_MODES) {
            "mosaicPwa.display must be one of ${DISPLAY_MODES.joinToString()}, but was '${options.display}'."
        }

        val index = File(distribution, "index.html")
        if (!index.isFile) {
            throw GradleException("No index.html in ${distribution.path}; run the Wasm distribution task first.")
        }

        val background = parseColor(options.backgroundColor, "mosaicPwa.backgroundColor")
        parseColor(options.themeColor, "mosaicPwa.themeColor")

        writeIcons(icon, File(distribution, ICONS_DIRECTORY), background)
        File(distribution, MANIFEST).writeText(manifest(options))
        wireIndex(index, options)

        val shell = precacheList(distribution)
        File(distribution, SERVICE_WORKER).writeText(serviceWorker(shell, distribution, options.crossOriginIsolation))
    }

    private fun writeIcons(source: File, directory: File, background: Color) {
        val image = ImageIO.read(source)
            ?: throw GradleException("mosaicPwa.icon ${source.path} is not a readable image.")
        if (image.width != image.height || image.width < MIN_ICON_SIZE) {
            throw GradleException(
                "mosaicPwa.icon must be a square PNG of at least ${MIN_ICON_SIZE}x$MIN_ICON_SIZE, " +
                    "but ${source.name} is ${image.width}x${image.height}."
            )
        }

        directory.mkdirs()
        ImageIO.write(scale(image, 192), "png", File(directory, "icon-192.png"))
        ImageIO.write(scale(image, 512), "png", File(directory, "icon-512.png"))
        ImageIO.write(scale(image, 180), "png", File(directory, "apple-touch-icon.png"))
        ImageIO.write(maskable(image, background), "png", File(directory, "icon-maskable-512.png"))
    }

    private fun scale(source: BufferedImage, size: Int): BufferedImage {
        var current = source
        while (current.width / 2 >= size) current = resample(current, current.width / 2)
        return resample(current, size)
    }

    private fun resample(source: BufferedImage, size: Int): BufferedImage {
        val result = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
        result.createGraphics().apply {
            setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            drawImage(source, 0, 0, size, size, null)
            dispose()
        }
        return result
    }

    private fun maskable(source: BufferedImage, background: Color): BufferedImage {
        val canvas = 512
        val content = (canvas * MASKABLE_CONTENT_RATIO).toInt()
        val offset = (canvas - content) / 2
        val result = BufferedImage(canvas, canvas, BufferedImage.TYPE_INT_ARGB)
        result.createGraphics().apply {
            color = background
            fillRect(0, 0, canvas, canvas)
            drawImage(scale(source, content), offset, offset, null)
            dispose()
        }
        return result
    }

    private fun parseColor(value: String, property: String): Color {
        val hex = value.removePrefix("#")
        val expanded = if (hex.length == 3) hex.map { "$it$it" }.joinToString("") else hex
        if (expanded.length != 6 || expanded.any { it !in "0123456789abcdefABCDEF" }) {
            throw GradleException("$property must be '#RRGGBB' or '#RGB', but was '$value'.")
        }
        return Color.decode("#$expanded")
    }

    private fun manifest(options: PwaOptions): String {
        val fields = buildList {
            add("\"name\": ${json(options.name)}")
            add("\"short_name\": ${json(options.shortName)}")
            options.description?.let { add("\"description\": ${json(it)}") }
            add("\"start_url\": \"./\"")
            add("\"scope\": \"./\"")
            add("\"display\": ${json(options.display)}")
            add("\"background_color\": ${json(options.backgroundColor)}")
            add("\"theme_color\": ${json(options.themeColor)}")
            add(
                "\"icons\": [\n" + listOf(
                    icon("icon-192.png", 192, "any"),
                    icon("icon-512.png", 512, "any"),
                    icon("icon-maskable-512.png", 512, "maskable"),
                ).joinToString(",\n") + "\n  ]"
            )
        }
        return "{\n  " + fields.joinToString(",\n  ") + "\n}\n"
    }

    private fun icon(file: String, size: Int, purpose: String) =
        "    {\"src\": \"$ICONS_DIRECTORY/$file\", \"sizes\": \"${size}x$size\", \"type\": \"image/png\", \"purpose\": \"$purpose\"}"

    private fun json(value: String): String {
        val escaped = buildString {
            value.forEach {
                when (it) {
                    '"' -> append("\\\"")
                    '\\' -> append("\\\\")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> if (it < ' ') append("\\u%04x".format(it.code)) else append(it)
                }
            }
        }
        return "\"$escaped\""
    }

    private fun wireIndex(index: File, options: PwaOptions) {
        val withoutPreviousRun = removePreviousInjection(index.readText())
        val withoutIsolationWorker = withViewport(withoutPreviousRun.replace(COI_REGISTRATION, ""), options.edgeToEdge)
        val headEnd = withoutIsolationWorker.indexOf("</head>", ignoreCase = true)
        if (headEnd < 0) {
            throw GradleException("${index.path} has no </head> to add the manifest and the service worker to.")
        }

        val injected = withoutIsolationWorker.substring(0, headEnd) +
            headInjection(options) +
            withoutIsolationWorker.substring(headEnd)
        index.writeText(injected)
    }

    private fun withViewport(html: String, edgeToEdge: Boolean): String {
        if (!edgeToEdge) return html
        return VIEWPORT_META.replace(html) { match ->
            val content = match.groupValues[4]
            val updated = if (content.contains("viewport-fit")) {
                content.replace(Regex("viewport-fit\\s*=\\s*[a-z-]+"), "viewport-fit=cover")
            } else {
                "$content, viewport-fit=cover"
            }
            match.groupValues[1] + updated + match.groupValues[5]
        }
    }

    private fun removePreviousInjection(html: String): String {
        val start = html.indexOf(INJECTION_START)
        val end = html.indexOf(INJECTION_END)
        if (start < 0 || end < start) return html
        return html.substring(0, start).trimEnd(' ') + html.substring(end + INJECTION_END.length).removePrefix("\n")
    }

    private fun headInjection(options: PwaOptions) = """
    $INJECTION_START
    <link rel="manifest" href="$MANIFEST">
    <meta name="theme-color" content="${htmlAttribute(options.themeColor)}">
    <meta name="mobile-web-app-capable" content="yes">
    <meta name="apple-mobile-web-app-capable" content="yes">
    <meta name="apple-mobile-web-app-title" content="${htmlAttribute(options.shortName)}">
    <link rel="apple-touch-icon" href="$ICONS_DIRECTORY/apple-touch-icon.png">
    <script>
        (function () {
            if (!('serviceWorker' in navigator) || !window.isSecureContext) return;
            var key = 'mosaicPwaReloadedAt';
            if (self.crossOriginIsolated) sessionStorage.removeItem(key);
            var pending = ${options.crossOriginIsolation} && !self.crossOriginIsolated && Date.now() - Number(sessionStorage.getItem(key) || 0) > 10000;
            function reload() {
                sessionStorage.setItem(key, String(Date.now()));
                window.location.reload();
            }
            function whenControlled(callback) {
                if (navigator.serviceWorker.controller) callback();
                else navigator.serviceWorker.addEventListener('controllerchange', callback, { once: true });
            }
            var registration = navigator.serviceWorker.register('$SERVICE_WORKER');
            if (!pending) {
                registration.then(function () {
                    return navigator.serviceWorker.ready;
                }).then(function () {
                    whenControlled(function () {
                        navigator.serviceWorker.controller.postMessage('$PRECACHE_MESSAGE');
                    });
                }).catch(function (error) {
                    console.error('Failed to register $SERVICE_WORKER', error);
                });
                return;
            }
            document.documentElement.style.background = '${options.backgroundColor}';
            window.stop();
            var timer = setTimeout(reload, 15000);
            registration.then(function (current) {
                if (navigator.serviceWorker.controller || current.active) {
                    clearTimeout(timer);
                    reload();
                } else {
                    whenControlled(function () {
                        clearTimeout(timer);
                        reload();
                    });
                }
            }).catch(function (error) {
                console.error('Failed to register $SERVICE_WORKER', error);
                reload();
            });
        })();
    </script>
    $INJECTION_END
""".trimEnd() + "\n"

    private fun htmlAttribute(value: String) = value
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    private fun precacheList(distribution: File): List<String> {
        val files = distribution.walkTopDown()
            .filter { it.isFile }
            .map { it.relativeTo(distribution).invariantSeparatorsPath }
            .filter { path -> path.substringAfterLast('/') !in EXCLUDED_FROM_PRECACHE && !path.endsWith(".map") }
            .sorted()
            .toList()
        return listOf("./") + files
    }

    private fun serviceWorker(shell: List<String>, distribution: File, isolate: Boolean): String {
        val digest = MessageDigest.getInstance("SHA-256")
        shell.filter { it != "./" }.forEach { path ->
            digest.update(path.toByteArray())
            digest.update(File(distribution, path).readBytes())
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }.take(HASH_LENGTH)

        return SERVICE_WORKER_TEMPLATE
            .replace("__HASH__", hash)
            .replace("__PRECACHE_MESSAGE__", PRECACHE_MESSAGE)
            .replace("__ISOLATE__", isolate.toString())
            .replace("__SHELL__", shell.joinToString(",\n    ", prefix = "[\n    ", postfix = "\n]") { json(it) })
    }

    private val VIEWPORT_META = Regex(
        "(<meta\\s+name=([\"'])viewport\\2\\s+content=([\"']))([^\"']*)([\"'][^>]*>)",
        RegexOption.IGNORE_CASE
    )

    private val COI_REGISTRATION = Regex(
        "<script(?![^>]*\\bsrc=)[^>]*>(?:(?!</script>).)*coi-serviceworker\\.js(?:(?!</script>).)*</script>\\s*",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
    )

    private val SERVICE_WORKER_TEMPLATE = """
const CACHE_PREFIX = 'mosaic-pwa-';
const CACHE = CACHE_PREFIX + '__HASH__';
const ISOLATE = __ISOLATE__;
const SHELL = __SHELL__;
const shellUrls = SHELL.map((path) => new URL(path, self.registration.scope).href);
const indexUrl = new URL('index.html', self.registration.scope).href;

function isolated(response) {
    if (!ISOLATE || response.status === 0) return response;
    const headers = new Headers(response.headers);
    headers.set('Cross-Origin-Opener-Policy', 'same-origin');
    headers.set('Cross-Origin-Embedder-Policy', 'require-corp');
    return new Response(response.body, {
        status: response.status,
        statusText: response.statusText,
        headers,
    });
}

async function precache() {
    const cache = await caches.open(CACHE);
    if (await cache.match(indexUrl)) return;
    await cache.addAll(shellUrls.map((url) => new Request(url, { cache: 'reload' })));
}

async function fromShell(request) {
    const cached = await caches.match(request, { ignoreSearch: true, cacheName: CACHE });
    if (cached) return isolated(cached);
    try {
        return isolated(await fetch(request));
    } catch (error) {
        if (request.mode === 'navigate') {
            const fallback = await caches.match(indexUrl, { cacheName: CACHE });
            if (fallback) return isolated(fallback);
        }
        throw error;
    }
}

self.addEventListener('install', (event) => {
    event.waitUntil(self.registration.active ? precache() : self.skipWaiting());
});

self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys()
            .then((keys) => Promise.all(
                keys.filter((key) => key.startsWith(CACHE_PREFIX) && key !== CACHE).map((key) => caches.delete(key))
            ))
            .then(() => self.clients.claim())
    );
});

self.addEventListener('message', (event) => {
    if (event.data === '__PRECACHE_MESSAGE__') event.waitUntil(precache().catch(() => {}));
});

self.addEventListener('fetch', (event) => {
    const request = event.request;
    if (request.cache === 'only-if-cached' && request.mode !== 'same-origin') return;

    const sameOrigin = new URL(request.url).origin === self.location.origin;
    if (request.method === 'GET' && sameOrigin) {
        event.respondWith(fromShell(request));
    } else {
        event.respondWith(fetch(request).then(isolated));
    }
});
""".trimStart()
}
