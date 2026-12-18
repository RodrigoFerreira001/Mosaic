# test-network-profile Specification

## Purpose
Lets a test simulate slow, lossy and absent networks deterministically, so loading states, timeouts, retries and offline behavior are verified without waiting real time.

## Requirements

### Requirement: Network characteristics
A network profile SHALL define latency, bandwidth, an offline switch and a failure rate, and the session SHALL apply them to every request and file transfer the client makes through the server transport.

#### Scenario: Latency delays the response
- **WHEN** a profile has 800 ms of latency and the client requests a screen
- **THEN** the screen is not available until 800 ms of virtual time has passed

#### Scenario: Bandwidth shapes transfers
- **WHEN** a download of a known size runs on a limited bandwidth
- **THEN** progress reaches 100% only after the virtual time the size and bandwidth imply

#### Scenario: Offline
- **WHEN** the profile is offline and the client requests anything
- **THEN** the request fails the way a real connectivity failure does

### Requirement: Virtual time
Waiting caused by a network profile SHALL consume virtual time only, advanced by the test or by waiting for idle, and no test SHALL sleep real time because of it.

#### Scenario: Slow network, fast test
- **WHEN** a test runs a 3G profile with several seconds of cumulative latency
- **THEN** the test finishes in far less real time than the simulated duration

#### Scenario: Time is held until advanced
- **WHEN** a request is pending on 800 ms of latency and the test advances 300 ms
- **THEN** the request is still pending

### Requirement: Request timeouts
A request whose simulated duration exceeds its timeout SHALL fail as a timeout, using the timeouts the schema declared for that request or the client default.

#### Scenario: Schema timeout
- **WHEN** a request declares a 2 s timeout and the profile's latency is 5 s
- **THEN** the request fails with a timeout after 2 s of virtual time

### Requirement: Failure rate is deterministic
A failure rate SHALL be reproducible: the same profile and seed SHALL fail the same requests in the same order.

#### Scenario: Same seed same failures
- **WHEN** a test runs twice with the same seed and a 50% failure rate
- **THEN** the same requests fail both times

### Requirement: Presets and changing conditions
The module SHALL provide `wifi`, `fourG`, `threeG`, `flaky` and `offline` presets, and a test SHALL be able to change the profile while the app runs.

#### Scenario: Going offline mid-flow
- **WHEN** a test switches to offline after the first screen loaded
- **THEN** the next request fails and earlier cached screens still show
