# Directions of work

The project moves in eight directions. Each is a question to the application, divided here into smaller ones, so that a review can go through them one by one and a step can be named precisely. The number after a question is the milestone from which it is asked: 1 grows, 2 settles, 3 is proved, 4 is published, as the `README.md` of 01 describes them under "Road to publication". A question asked earlier than its milestone is not a defect.

## 1. Function: does it do what it has to?

- **Behaviour**: does the function do what was decided, from the page to the store? (1)
- **Rules**: is every rule written once, and does every interface obey it? (1)
- **Refusals**: what happens with wrong input, a taken name, a record that no longer exists? (1)
- **Simultaneous changes**: what happens when the data have changed since the user saw them? (1)
- **Sameness**: does it behave alike in all five combinations of technology and store? (1)

## 2. Convenience: does the user understand it without an explanation?

- **Path**: is the next action visible, and does no page lead nowhere? (1)
- **Messages**: do they name the data and what to do, without guessing the cause? (1)
- **Typed text**: is it never lost? (1)
- **Languages**: are all texts in English and Russian? (1)
- **Look**: is it alike on every page and usable on a phone? (2)
- **Accessibility**: does it work with a keyboard and a screen reader? (3)

## 3. Design: is every part in its place, and does it depend only on what it needs?

- **Boundaries**: what belongs to the domain, the services, the storage and the interface? (1)
- **Dependencies**: do they go one way, and does the compiler guard it? (1)
- **Data**: do the fields, the keys and the types suit every store and later moves? (1)
- **Place**: is a class found where it is looked for? (2)
- **Replaceability**: can a technology be replaced without a change of the services? (2)

## 4. Clarity: can it be said more simply, and what is superfluous?

- **Names**: does the name say what the thing is, and is one thing named alike everywhere? (1 for names that leave the code, 2 for the others)
- **Size**: does a class and a method do one thing? (2)
- **Repetition**: is one piece of knowledge written once? (2)
- **Superfluous**: what can be removed without anything failing? (2)
- **Standard means**: does a default or a library do it already? (1)
- **Style**: are the rules of [conventions.md](../conventions.md) kept? (1)

## 5. Testing: is it noticed when it breaks?

- **Storage**: is every operation tested in all five combinations? (1)
- **Rules**: are the borders of every settled rule tested? (1)
- **Found mistakes**: does each have a test that fails without the correction? (1)
- **Services and pages**: are the usual path and the refusals tested? (3)
- **Access**: is it tested that a user does not reach a note of another one? (1, with the function)
- **Value of a test**: does it fail when the line that it guards is removed? (1)

## 6. Security: what can a stranger do?

- **Sign-in**: are passwords stored, checked and changed safely? (1)
- **Access**: does the service, and not the page, decide who sees a note? (1)
- **Input**: is a text of a user shown as a text and never executed? (1)
- **Secrets**: are there no real ones in the repository, the logs and the messages? (1)
- **Abuse**: what limits the sign-ups, the attempts to sign in and the size of the data? (3)
- **Dependencies**: are there known vulnerabilities in them? (3)
- **Standard**: is level 1 of ASVS met or the gap named? (3)

## 7. Operation: what happens when it runs on a server unattended?

- **Start**: does it start with one command? (1)
- **Settings**: do they come from the environment? (3)
- **Connection**: is it HTTPS only? (3)
- **Change of the schema**: how does it change without a loss of data? (4)
- **Backups**: are they made, and has restoring been tried? (4)
- **Observation**: is a failure noticed before a user reports it? (4)
- **Update and return**: how is a new version put in place, and how is the old one brought back? (4)
- **Cost**: is it known and limited? (4)

## 8. Explanation: do others understand it, and can the author explain it?

- **State**: does "Now" say what comes next? (1)
- **Decisions**: is each recorded with its reason and the rejected options? (1)
- **Understanding**: can the author say why a line is there, what else was possible and how it was checked? (1 for new code, 2 for all of it)
- **Truth**: does the documentation say what the code does today? (1)
- **Start of a stranger**: can a new reader start the application by the `README.md` alone? (3)
- **Presentation**: is it seen in a minute what the project is and what is worth looking at? (4)

## How the list is used

A step takes one question of one direction. Before a commit the questions that the change touches are asked, and at the end of a milestone all questions up to it. An answer "no" becomes a step or an open question of the stage; it is not corrected in passing. The assistant goes through the list and brings the user only the answers "no"; the one question it cannot answer for the user is that of understanding.
