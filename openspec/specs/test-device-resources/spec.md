# test-device-resources Specification

## Purpose
Lets a test simulate a constrained device (full disk, denied permissions, missing connectivity) so the error and recovery paths of file, storage and permission events are verified.

## Requirements

### Requirement: Disk quota
A session SHALL accept a disk quota, and any write the client makes (saved files, downloads, the local database) that would exceed it SHALL fail the way a full disk does, firing the event's failure trigger.

#### Scenario: Save file over quota
- **WHEN** the quota leaves 1 KB and an event saves a 5 KB file
- **THEN** the event fires its failure trigger and the file does not exist

#### Scenario: Within quota
- **WHEN** the same event saves 500 bytes
- **THEN** it fires its success trigger and the file exists

#### Scenario: Freed space is reusable
- **WHEN** a file is deleted and the same save is retried
- **THEN** the save succeeds

### Requirement: Permissions
A session SHALL let a test grant, deny and revoke the permissions the client asks for, including while the app runs.

#### Scenario: Denied permission
- **WHEN** an event needs a denied permission
- **THEN** it fires its failure trigger

### Requirement: Camera and connectivity
A session SHALL let a test set whether a camera is available and whether the device has connectivity, independently of the network profile.

#### Scenario: No camera
- **WHEN** a session has no camera and an event needs one
- **THEN** the event fires its failure trigger

### Requirement: Memory pressure only when the client reacts to it
The module SHALL offer memory pressure simulation only if the client has behavior that reacts to memory availability; otherwise the limitation SHALL be documented and no such API SHALL exist.

#### Scenario: No client reaction
- **WHEN** the client has no code that reads available memory
- **THEN** the module exposes no memory setting and its documentation says why
