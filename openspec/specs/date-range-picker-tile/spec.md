# date-range-picker-tile Specification

## Purpose
Defines the `DateRangePicker` tile, the inline Material 3 picker for a start and an end date, so a backend can collect a date interval and react to it.

## Requirements

### Requirement: DateRangePicker shows a selectable range
`DateRangePicker` SHALL draw the Material 3 date range picker with `startDate` and `endDate` (ISO dates, both optional) selected, in the `displayMode` (picker or input, picker when left out), limited to `yearRange`, with the `title` and `headline` texts and the mode toggle shown unless `showModeToggle` is `false`. `colors` SHALL set the picker colors with the same schema `DatePicker` uses.

#### Scenario: A preselected range
- **WHEN** `startDate` and `endDate` are set
- **THEN** the picker shows that range selected

### Requirement: DateRangePicker reports the chosen range
When the user changes the selection the tile SHALL keep it in the client and fire `OnDateRangeSelected` carrying the start and end dates as a list of two ISO strings, the end being `null` while it is not chosen yet. The tile SHALL expose the same list under the key a data read asks for.

#### Scenario: Choosing both ends
- **WHEN** the user picks a start and then an end
- **THEN** `OnDateRangeSelected` fires with both dates
