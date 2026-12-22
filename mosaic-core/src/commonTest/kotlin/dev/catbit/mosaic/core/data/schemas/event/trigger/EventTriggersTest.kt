package dev.catbit.mosaic.core.data.schemas.event.trigger

import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnButtonGroupItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDropdownListItemSelectedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFabMenuItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnMenuItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationBarItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationEntrySetEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationRailItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNetworkFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNetworkResponseEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSegmentedButtonItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSplitButtonItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSystemBroadcastEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTabItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTextLinkClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class EventTriggersTest {

    private val json = MosaicSerializer().json

    private val triggerSerializer = PolymorphicSerializer(EventTrigger::class)

    private fun assertWire(expected: String, trigger: EventTrigger) {
        assertEquals(expected, json.encodeToString(triggerSerializer, trigger))
        assertEquals(trigger, json.decodeFromString(triggerSerializer, expected))
    }

    private val triggersWithoutArguments = listOf<Pair<String, EventTrigger>>(
        "Inline" to EventTriggers.inline(),
        "OnAsyncImageLoadStart" to EventTriggers.onAsyncImageLoadStart(),
        "OnAnimationStart" to EventTriggers.onAnimationStart(),
        "OnAnimationEnd" to EventTriggers.onAnimationEnd(),
        "OnAnimationRepeat" to EventTriggers.onAnimationRepeat(),
        "OnAnimationCancel" to EventTriggers.onAnimationCancel(),
        "OnAsyncImageLoadFailure" to EventTriggers.onAsyncImageLoadFailure(),
        "OnAsyncImageLoadSuccess" to EventTriggers.onAsyncImageLoadSuccess(),
        "OnClick" to EventTriggers.onClick(),
        "OnCheckChanged" to EventTriggers.onCheckChanged(),
        "OnCheck" to EventTriggers.onCheck(),
        "OnTimeTick" to EventTriggers.onTimeTick(),
        "OnTimeFinish" to EventTriggers.onTimeFinish(),
        "OnDismiss" to EventTriggers.onDismiss(),
        "OnDisplay" to EventTriggers.onDisplay(),
        "OnDownloadFailure" to EventTriggers.onDownloadFailure(),
        "OnDownloadFinish" to EventTriggers.onDownloadFinish(),
        "OnDownloadProgress" to EventTriggers.onDownloadProgress(),
        "OnEmptyDir" to EventTriggers.onEmptyDir(),
        "OnInsufficientDiskSpace" to EventTriggers.onInsufficientDiskSpace(),
        "OnDataReceived" to EventTriggers.onDataReceived(),
        "OnDatePickerOpen" to EventTriggers.onDatePickerOpen(),
        "OnDatePickerClose" to EventTriggers.onDatePickerClose(),
        "OnDateSelected" to EventTriggers.onDateSelected(),
        "OnDropdownListClose" to EventTriggers.onDropdownListClose(),
        "OnDropdownListOpen" to EventTriggers.onDropdownListOpen(),
        "OnFailure" to EventTriggers.onFailure(),
        "OnHeightBreakpointSatisfied" to EventTriggers.onHeightBreakpointSatisfied(),
        "OnHeightBreakpointNotSatisfied" to EventTriggers.onHeightBreakpointNotSatisfied(),
        "OnKeyboardDone" to EventTriggers.onKeyboardDone(),
        "OnKeyboardGo" to EventTriggers.onKeyboardGo(),
        "OnKeyboardNext" to EventTriggers.onKeyboardNext(),
        "OnKeyboardPrevious" to EventTriggers.onKeyboardPrevious(),
        "OnKeyboardSearch" to EventTriggers.onKeyboardSearch(),
        "OnKeyboardSend" to EventTriggers.onKeyboardSend(),
        "OnLoadTilesFailure" to EventTriggers.onLoadTilesFailure(),
        "OnLoadTilesStart" to EventTriggers.onLoadTilesStart(),
        "OnLoadTilesSuccess" to EventTriggers.onLoadTilesSuccess(),
        "OnLeadingIconClick" to EventTriggers.onLeadingIconClick(),
        "OnTrailingIconClick" to EventTriggers.onTrailingIconClick(),
        "OnLongPress" to EventTriggers.onLongPress(),
        "OnPermissionsAcquired" to EventTriggers.onPermissionsAcquired(),
        "OnPermissionsDenied" to EventTriggers.onPermissionsDenied(),
        "OnPermissionRationale" to EventTriggers.onPermissionRationale(),
        "OnPause" to EventTriggers.onPause(),
        "OnPull" to EventTriggers.onPull(),
        "OnQueryChanged" to EventTriggers.onQueryChanged(),
        "OnQueryCleared" to EventTriggers.onQueryCleared(),
        "OnResume" to EventTriggers.onResume(),
        "OnScreenStart" to EventTriggers.onScreenStart(),
        "OnScreenStop" to EventTriggers.onScreenStop(),
        "OnSearch" to EventTriggers.onSearch(),
        "OnSearchBarCollapse" to EventTriggers.onSearchBarCollapse(),
        "OnSearchBarExpand" to EventTriggers.onSearchBarExpand(),
        "OnSnackbarAction" to EventTriggers.onSnackbarAction(),
        "OnSnackbarDismissed" to EventTriggers.onSnackbarDismissed(),
        "OnScrollThresholdReached" to EventTriggers.onScrollThresholdReached(),
        "OnSelect" to EventTriggers.onSelect(),
        "OnStart" to EventTriggers.onStart(),
        "OnSuccess" to EventTriggers.onSuccess(),
        "OnCancelled" to EventTriggers.onCancelled(),
        "OnTextChanged" to EventTriggers.onTextChanged(),
        "OnTimeLoop" to EventTriggers.onTimeLoop(),
        "OnTimePickerOpen" to EventTriggers.onTimePickerOpen(),
        "OnTimePickerClose" to EventTriggers.onTimePickerClose(),
        "OnTimeSelected" to EventTriggers.onTimeSelected(),
        "OnTooltipDismiss" to EventTriggers.onTooltipDismiss(),
        "OnUncheck" to EventTriggers.onUncheck(),
        "OnUploadProgress" to EventTriggers.onUploadProgress(),
        "OnDateRangeSelected" to EventTriggers.onDateRangeSelected(),
        "OnDrawerOpen" to EventTriggers.onDrawerOpen(),
        "OnDrawerClose" to EventTriggers.onDrawerClose(),
        "OnValueChanged" to EventTriggers.onValueChanged(),
        "OnValueChangeFinished" to EventTriggers.onValueChangeFinished(),
        "OnWidthBreakpointSatisfied" to EventTriggers.onWidthBreakpointSatisfied(),
        "OnWidthBreakpointNotSatisfied" to EventTriggers.onWidthBreakpointNotSatisfied(),
    )

    @Test
    fun everyTriggerWithoutArgumentsTravelsAsItsWireName() {
        triggersWithoutArguments.forEach { (wireName, trigger) ->
            assertWire("""{"type":"$wireName"}""", trigger)
        }
    }

    @Test
    fun noTwoFactoriesShareAWireName() {
        assertEquals(triggersWithoutArguments.size, triggersWithoutArguments.map { it.first }.toSet().size)
    }

    @Test
    fun onDropdownListItemSelectedCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onDropdownListItemSelected("item")

        assertEquals(OnDropdownListItemSelectedEventTrigger("item"), trigger)
        assertWire("""{"type":"OnDropdownListItemSelected","id":"item"}""", trigger)
        assertEquals("item", trigger.id)
    }

    @Test
    fun onMenuItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onMenuItemClick("item")

        assertEquals(OnMenuItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnMenuItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onNavigationBarItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onNavigationBarItemClick("item")

        assertEquals(OnNavigationBarItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnNavigationBarItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onNavigationEntrySetCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onNavigationEntrySet("item")

        assertEquals(OnNavigationEntrySetEventTrigger("item"), trigger)
        assertWire("""{"type":"OnNavigationEntrySet","screenId":"item"}""", trigger)
        assertEquals("item", trigger.screenId)
    }

    @Test
    fun onNavigationRailItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onNavigationRailItemClick("item")

        assertEquals(OnNavigationRailItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnNavigationRailItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onNetworkFailureCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onNetworkFailure(404)

        assertEquals(OnNetworkFailureEventTrigger(404), trigger)
        assertWire("""{"type":"OnNetworkFailure","httpCode":404}""", trigger)
        assertEquals(404, trigger.httpCode)
    }

    @Test
    fun onNetworkResponseCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onNetworkResponse(404)

        assertEquals(OnNetworkResponseEventTrigger(404), trigger)
        assertWire("""{"type":"OnNetworkResponse","httpCode":404}""", trigger)
        assertEquals(404, trigger.httpCode)
    }

    @Test
    fun onSystemBroadcastCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onSystemBroadcast("item")

        assertEquals(OnSystemBroadcastEventTrigger("item"), trigger)
        assertWire("""{"type":"OnSystemBroadcast","broadcastId":"item"}""", trigger)
        assertEquals("item", trigger.broadcastId)
    }

    @Test
    fun onTabItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onTabItemClick("item")

        assertEquals(OnTabItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnTabItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onTextLinkClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onTextLinkClick("item")

        assertEquals(OnTextLinkClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnTextLinkClick","tag":"item"}""", trigger)
        assertEquals("item", trigger.tag)
    }

    @Test
    fun onButtonGroupItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onButtonGroupItemClick("item")

        assertEquals(OnButtonGroupItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnButtonGroupItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onSegmentedButtonItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onSegmentedButtonItemClick("item")

        assertEquals(OnSegmentedButtonItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnSegmentedButtonItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onSplitButtonItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onSplitButtonItemClick("item")

        assertEquals(OnSplitButtonItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnSplitButtonItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onFabMenuItemClickCarriesItsArgumentOnTheWire() {
        val trigger = EventTriggers.onFabMenuItemClick("item")

        assertEquals(OnFabMenuItemClickEventTrigger("item"), trigger)
        assertWire("""{"type":"OnFabMenuItemClick","itemId":"item"}""", trigger)
        assertEquals("item", trigger.itemId)
    }

    @Test
    fun onPageChangedCarriesItsDirection() {
        val trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Index(3))

        assertEquals(OnPageChangedEventTrigger(OnPageChangedEventTrigger.Direction.Index(3)), trigger)
        assertWire("""{"type":"OnPageChanged","direction":{"type":"Index","index":3}}""", trigger)
    }

    @Test
    fun onScrolledCarriesItsDirection() {
        val trigger = EventTriggers.onScrolled(OnScrolledEventTrigger.ScrollDirection.Bottom)

        assertEquals(OnScrolledEventTrigger(OnScrolledEventTrigger.ScrollDirection.Bottom), trigger)
        assertWire("""{"type":"OnScrolled","direction":"Bottom"}""", trigger)
        assertEquals(OnScrolledEventTrigger.ScrollDirection.Bottom, trigger.direction)
    }
}
