package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

val IDLE_TIMEOUT_OUTPUT = """
The app did not become idle within 5000 ms.
Events running: [sync]
Requests:
  #0 GET /version -> 200
  #1 GET /initialGraph -> 200
  #2 GET /screens/home -> 200
  #3 GET /sync -> pending
""".trim()

val TILE_NOT_ON_SCREEN_OUTPUT =
    "Tile 'cart_badge' is not on screen 'home'. Ids on screen: [mosaic::root, home_root, bottom_bar, bottom_bar/feed, bottom_bar/search, sort]"

val ITEM_NOT_ON_SCREEN_OUTPUT =
    "Item 'profile' of 'bottom_bar' is not on screen 'home'. Ids on screen: [mosaic::root, home_root, bottom_bar, bottom_bar/feed, bottom_bar/search, sort]"

val MISSING_GOLDEN_OUTPUT = """
No golden 'cart' at <goldens>/<os>/cart.png. Run the test once with MOSAIC_RECORD=true in the environment (or the mosaic.record=true system property in the test JVM) to record it.
""".trimIndent()

val GOLDEN_MISMATCH_OUTPUT = """
Capture does not match golden 'cart': 0.9879% of the pixels differ (allowed 0.1000%). Wrote <goldens>/<os>/cart.actual.png and <goldens>/<os>/cart.diff.png
""".trimIndent()

val GOLDEN_FILES_OUTPUT = """
<os>/cart.actual.png
<os>/cart.diff.png
<os>/cart.png
""".trimIndent()

val ASSERT_IN_ORDER_OUTPUT = """
Timeline step 'start:save_like' not found in order after position 18.
Timeline:
  [42 ms] post: tile 'mosaic::root' fired OnDisplay
  [42 ms] post: GetScreen 'post::getScreen' started (from tile 'mosaic::root')
  [42 ms] post: event 'post::getScreen' fired OnStart
  [42 ms] post: tile 'mosaic::root' fired OnScreenStart
  [42 ms] post: tile 'mosaic::root' fired OnResume
  [63 ms] post: event 'post::getScreen' fired OnSuccess
  [63 ms] post: ChangeScreenState 'post::changeScreenState' started (from event 'post::getScreen')
  [63 ms] post: event 'post::changeScreenState' fired OnSuccess
  [63 ms] post: ChangeScreenState 'post::changeScreenState' finished
  [63 ms] post: GetScreen 'post::getScreen' finished
  [63 ms] post: tile 'mosaic::root' fired OnPause
  [63 ms] post: tile 'mosaic::root' fired OnScreenStop
  [63 ms] post: tile 'mosaic::root' fired OnDisplay
  [63 ms] post: tile 'mosaic::root' fired OnScreenStart
  [63 ms] post: tile 'mosaic::root' fired OnResume
  [63 ms] post: tile 'post_root' fired OnDisplay
  [63 ms] post: tile 'like' fired OnClick
  [63 ms] post: UpdateData 'save_like' started (from tile 'like')
  [63 ms] post: event 'save_like' fired OnSuccess
  [63 ms] post: Navigate 'open_liked' started (from event 'save_like')
  [63 ms] post: event 'open_liked' fired OnSuccess
  [63 ms] post: Navigate 'open_liked' finished
  [63 ms] post: UpdateData 'save_like' finished
  [63 ms] post: tile 'mosaic::root' fired OnPause
  [63 ms] liked: tile 'mosaic::root' fired OnDisplay
  [63 ms] liked: GetScreen 'liked::getScreen' started (from tile 'mosaic::root')
  [63 ms] liked: event 'liked::getScreen' fired OnStart
  [63 ms] liked: tile 'mosaic::root' fired OnScreenStart
  [63 ms] post: tile 'mosaic::root' fired OnScreenStop
  [63 ms] liked: tile 'mosaic::root' fired OnResume
  [84 ms] liked: event 'liked::getScreen' fired OnSuccess
  [84 ms] liked: ChangeScreenState 'liked::changeScreenState' started (from event 'liked::getScreen')
  [84 ms] liked: event 'liked::changeScreenState' fired OnSuccess
  [84 ms] liked: ChangeScreenState 'liked::changeScreenState' finished
  [84 ms] liked: GetScreen 'liked::getScreen' finished
  [84 ms] liked: tile 'mosaic::root' fired OnPause
  [84 ms] liked: tile 'mosaic::root' fired OnScreenStop
  [84 ms] liked: tile 'mosaic::root' fired OnDisplay
  [84 ms] liked: tile 'mosaic::root' fired OnScreenStart
  [84 ms] liked: tile 'mosaic::root' fired OnResume
""".trimIndent()

val TIMELINE_STEPS_OUTPUT = """
tile:mosaic::root:OnDisplay
start:post::getScreen
trigger:post::getScreen:OnStart
tile:mosaic::root:OnScreenStart
tile:mosaic::root:OnResume
trigger:post::getScreen:OnSuccess
start:post::changeScreenState
trigger:post::changeScreenState:OnSuccess
end:post::changeScreenState
end:post::getScreen
tile:mosaic::root:OnPause
tile:mosaic::root:OnScreenStop
tile:mosaic::root:OnDisplay
tile:mosaic::root:OnScreenStart
tile:mosaic::root:OnResume
tile:post_root:OnDisplay
tile:like:OnClick
start:save_like
trigger:save_like:OnSuccess
start:open_liked
trigger:open_liked:OnSuccess
end:open_liked
end:save_like
tile:mosaic::root:OnPause
tile:mosaic::root:OnDisplay
start:liked::getScreen
trigger:liked::getScreen:OnStart
tile:mosaic::root:OnScreenStart
tile:mosaic::root:OnScreenStop
tile:mosaic::root:OnResume
trigger:liked::getScreen:OnSuccess
start:liked::changeScreenState
trigger:liked::changeScreenState:OnSuccess
end:liked::changeScreenState
end:liked::getScreen
tile:mosaic::root:OnPause
tile:mosaic::root:OnScreenStop
tile:mosaic::root:OnDisplay
tile:mosaic::root:OnScreenStart
tile:mosaic::root:OnResume
""".trimIndent()

val TIMELINE_DESCRIBE_OUTPUT = """
  [42 ms] post: tile 'mosaic::root' fired OnDisplay
  [42 ms] post: GetScreen 'post::getScreen' started (from tile 'mosaic::root')
  [42 ms] post: event 'post::getScreen' fired OnStart
  [42 ms] post: tile 'mosaic::root' fired OnScreenStart
  [42 ms] post: tile 'mosaic::root' fired OnResume
  [63 ms] post: event 'post::getScreen' fired OnSuccess
  [63 ms] post: ChangeScreenState 'post::changeScreenState' started (from event 'post::getScreen')
  [63 ms] post: event 'post::changeScreenState' fired OnSuccess
  [63 ms] post: ChangeScreenState 'post::changeScreenState' finished
  [63 ms] post: GetScreen 'post::getScreen' finished
  [63 ms] post: tile 'mosaic::root' fired OnPause
  [63 ms] post: tile 'mosaic::root' fired OnScreenStop
  [63 ms] post: tile 'mosaic::root' fired OnDisplay
  [63 ms] post: tile 'mosaic::root' fired OnScreenStart
  [63 ms] post: tile 'mosaic::root' fired OnResume
  [63 ms] post: tile 'post_root' fired OnDisplay
  [63 ms] post: tile 'like' fired OnClick
  [63 ms] post: UpdateData 'save_like' started (from tile 'like')
  [63 ms] post: event 'save_like' fired OnSuccess
  [63 ms] post: Navigate 'open_liked' started (from event 'save_like')
  [63 ms] post: event 'open_liked' fired OnSuccess
  [63 ms] post: Navigate 'open_liked' finished
  [63 ms] post: UpdateData 'save_like' finished
  [63 ms] post: tile 'mosaic::root' fired OnPause
  [63 ms] liked: tile 'mosaic::root' fired OnDisplay
  [63 ms] liked: GetScreen 'liked::getScreen' started (from tile 'mosaic::root')
  [63 ms] liked: event 'liked::getScreen' fired OnStart
  [63 ms] liked: tile 'mosaic::root' fired OnScreenStart
  [63 ms] post: tile 'mosaic::root' fired OnScreenStop
  [63 ms] liked: tile 'mosaic::root' fired OnResume
  [84 ms] liked: event 'liked::getScreen' fired OnSuccess
  [84 ms] liked: ChangeScreenState 'liked::changeScreenState' started (from event 'liked::getScreen')
  [84 ms] liked: event 'liked::changeScreenState' fired OnSuccess
  [84 ms] liked: ChangeScreenState 'liked::changeScreenState' finished
  [84 ms] liked: GetScreen 'liked::getScreen' finished
  [84 ms] liked: tile 'mosaic::root' fired OnPause
  [84 ms] liked: tile 'mosaic::root' fired OnScreenStop
  [84 ms] liked: tile 'mosaic::root' fired OnDisplay
  [84 ms] liked: tile 'mosaic::root' fired OnScreenStart
  [84 ms] liked: tile 'mosaic::root' fired OnResume
""".trimIndent()

val REQUESTS_DESCRIBE_OUTPUT = """
  #0 GET /version -> 200
  #1 GET /initialGraph -> 200
  #2 GET /screens/cart -> 200
  #3 POST /orders -> 200
  #4 GET /screens/done?orderId=42 -> 200
""".trimIndent()

val DUPLICATE_IDS_OUTPUT = """
Screen 'profile' has duplicate ids:
  tile 'name' at:
    screen 'profile' > Column 'profile_root' > SimpleText 'name'
    screen 'profile' > Column 'profile_root' > SimpleText 'name'
""".trim()

val EVENT_CHAINS_OUTPUT = """
Screen 'cart' has events that never run:
  SendNetworkRequest 'track' waits for OnLongPress, which Button 'checkout' never fires (it fires [OnClick])
    at screen 'cart' > Column 'cart_root' > Button 'checkout' > SendNetworkRequest 'track'
""".trim()
