# 13 · Ownership Transfer

Level: junior. Status: not started.

## Change

The owner of a note offers it to another registered user, who becomes the owner after accepting the offer. The previous owner keeps the role of an editor, which the new owner can revoke; the access of the other users stays.

A note keeps its creator after the handover. How the creator and the owner are introduced is an open question of [ADR 0001](../docs/adr/0001-evolution-in-stages.md).

## Why

In 12 a note belongs to its creator forever, so it cannot be handed over to the person who is now responsible for it.

## Tools

An offer kept in a table of its own and shown to the recipient as a notification of 12; one transaction that changes the owner of the note and the role of the previous owner. `updatable = false` leaves the mapping of the owner.

## Proof

- The page tests pass.
- A note has exactly one owner before, during and after the transfer.
- Without the consent of the recipient nothing changes, and only the owner can make an offer.
