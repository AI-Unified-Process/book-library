# ADR-001: Loan overview without server push

**Status:** Accepted
**Date:** 2026-10-14
**Requirements:** NFR-008

## Context

NFR-008 requires the Active Loans screen to show every borrow and return that was saved before the librarian opened or
refreshed the screen. It does not require the screen to change while the librarian looks at it (OQ-003 assumes this
reading). The user interface is built with Vaadin Flow (C-003), which can push changes from the server to the browser.

## Decision

The overview of active loans reads the active loans when the view is opened and when the librarian refreshes it. No
view uses server push (@Push), and no service publishes loan events to open views.

## Consequences

- No long-lived connection per browser session, no broadcaster, and no push configuration.
- The tests of UC-005 open or refresh the view and check its content; they do not wait for an update.
- The librarian sees a change of another user only after a refresh.
- **Alternatives considered:** server push with a broadcaster that notifies every open overview when a loan changes;
  lost because NFR-008 does not need live updates and push adds a connection per session for nothing. Polling every
  few seconds; lost for the same reason, and it adds load with 120 concurrent users (NFR-002).
