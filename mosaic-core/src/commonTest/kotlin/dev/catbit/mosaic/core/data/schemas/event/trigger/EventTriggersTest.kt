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
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class EventTriggersTest {

    private val json = MosaicSerializer().json

    private val triggerSerializer = PolymorphicSerializer(EventTrigger::class)

    /** The text of [trigger] on the wire, and what comes back from it. */
    private fun send(trigger: EventTrigger): Pair<String, EventTrigger> {
        val text = json.encodeToString(triggerSerializer, trigger)
        return text to json.decodeFromString(triggerSerializer, text)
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
    fun everyTriggerWithoutArgumentsTravelsAsItsWireName() = testCase {
        forEachCase(triggersWithoutArguments) { (wireName, trigger) ->
            val sent = whenever { send(trigger) }

            then { assertEquals("""{"type":"$wireName"}""" to trigger, sent) }
        }
    }

    @Test
    fun noTwoFactoriesShareAWireName() = testCase {
        val result = whenever { triggersWithoutArguments.map { it.first }.toSet().size }

        then { assertEquals(triggersWithoutArguments.size, result) }
    }

    @Test
    fun onDropdownListItemSelectedCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onDropdownListItemSelected("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnDropdownListItemSelected","id":"item"}""" to OnDropdownListItemSelectedEventTrigger("item"), sent)
            assertEquals("item", trigger.id)
        }
    }

    @Test
    fun onMenuItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onMenuItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnMenuItemClick","itemId":"item"}""" to OnMenuItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onNavigationBarItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onNavigationBarItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnNavigationBarItemClick","itemId":"item"}""" to OnNavigationBarItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onNavigationEntrySetCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onNavigationEntrySet("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnNavigationEntrySet","screenId":"item"}""" to OnNavigationEntrySetEventTrigger("item"), sent)
            assertEquals("item", trigger.screenId)
        }
    }

    @Test
    fun onNavigationRailItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onNavigationRailItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnNavigationRailItemClick","itemId":"item"}""" to OnNavigationRailItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onNetworkFailureCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onNetworkFailure(404) }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnNetworkFailure","httpCode":404}""" to OnNetworkFailureEventTrigger(404), sent)
            assertEquals(404, trigger.httpCode)
        }
    }

    @Test
    fun onNetworkResponseCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onNetworkResponse(404) }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnNetworkResponse","httpCode":404}""" to OnNetworkResponseEventTrigger(404), sent)
            assertEquals(404, trigger.httpCode)
        }
    }

    @Test
    fun onSystemBroadcastCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onSystemBroadcast("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnSystemBroadcast","broadcastId":"item"}""" to OnSystemBroadcastEventTrigger("item"), sent)
            assertEquals("item", trigger.broadcastId)
        }
    }

    @Test
    fun onTabItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onTabItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnTabItemClick","itemId":"item"}""" to OnTabItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onTextLinkClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onTextLinkClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnTextLinkClick","tag":"item"}""" to OnTextLinkClickEventTrigger("item"), sent)
            assertEquals("item", trigger.tag)
        }
    }

    @Test
    fun onButtonGroupItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onButtonGroupItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnButtonGroupItemClick","itemId":"item"}""" to OnButtonGroupItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onSegmentedButtonItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onSegmentedButtonItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnSegmentedButtonItemClick","itemId":"item"}""" to OnSegmentedButtonItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onSplitButtonItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onSplitButtonItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnSplitButtonItemClick","itemId":"item"}""" to OnSplitButtonItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onFabMenuItemClickCarriesItsArgumentOnTheWire() = testCase {
        val trigger = given { EventTriggers.onFabMenuItemClick("item") }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnFabMenuItemClick","itemId":"item"}""" to OnFabMenuItemClickEventTrigger("item"), sent)
            assertEquals("item", trigger.itemId)
        }
    }

    @Test
    fun onPageChangedCarriesItsDirection() = testCase {
        val trigger = given { EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Index(3)) }

        val sent = whenever { send(trigger) }

        then {
            assertEquals(
                """{"type":"OnPageChanged","direction":{"type":"Index","index":3}}""" to OnPageChangedEventTrigger(OnPageChangedEventTrigger.Direction.Index(3)),
                sent
            )
        }
    }

    @Test
    fun onScrolledCarriesItsDirection() = testCase {
        val trigger = given { EventTriggers.onScrolled(OnScrolledEventTrigger.ScrollDirection.Bottom) }

        val sent = whenever { send(trigger) }

        then {
            assertEquals("""{"type":"OnScrolled","direction":"Bottom"}""" to OnScrolledEventTrigger(OnScrolledEventTrigger.ScrollDirection.Bottom), sent)
            assertEquals(OnScrolledEventTrigger.ScrollDirection.Bottom, trigger.direction)
        }
    }
}
