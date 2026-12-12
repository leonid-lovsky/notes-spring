# 07 · Access Delegation

Level: junior. Status: not started.

## Change

The owner of a note lets a user give other users access to it and chooses which access that user may give: nothing, which is the default, reading, or reading and editing.

## Why

In 06 only the owner can share a note, so everyone who works on it has to ask the owner for every new reader.

## Tools

The access of a user to a note gets two more values: the highest role that the user may give to others, on the same scale as the role of the user, and who gave the access. A Flyway migration adds the columns, and the service checks the rules:

- nobody gives more than they have, so a viewer may be allowed to give reading only, and an editor reading or reading and editing;

    | Own access | May give nothing | May give reading | May give reading and editing |
    |---|---|---|---|
    | reading | yes | yes | no |
    | reading and editing | yes | yes | yes |

- only the owner allows a user to give access, so this right does not spread along a chain;
- an editor who becomes a viewer can no longer give editing;
- a user changes and revokes only the access that they gave themselves, and the owner any access;
- the access that a user gave stays when that user loses the right to give it or their own access, until the owner revokes it.

## Proof

- The page tests pass.
- Each of the five combinations gives exactly what it allows.
- A user who was given access by another user cannot give it further.
