# Working together with the assistant

This note describes how the author and the assistant divide the work, so that the author gives short commands and corrects little. The binding rules are in `CLAUDE.md`, "Working with the assistant"; here are the arrangement as a whole, its reasons and the lessons behind it.

## What the author gives

| | What | Example |
|---|---|---|
| Goal | one sentence about what is to be reached, not how | "пользователь создаёт заметку" |
| Decision | one answer to one question, or leave to choose | "берём", "нет", "на твоё усмотрение" |
| Understanding | the author's own explanation of a finished part | "миллисекунды нужны, потому что…" |
| Word of command | one of the words below | "делай" |

Nothing else has to be described. When something is missing, the assistant asks for exactly that, one question at a time, with a recommendation.

| Word | What the assistant does |
|---|---|
| "что дальше" | names one action, says in a few sentences what will change, and changes nothing |
| "делай", after that answer or with a step named | the whole step: code, test, trial, build, documentation, memory, report |
| "на твоё усмотрение", "додумай сам" | chooses, does it and records the choice as one that may be reconsidered |
| "фиксируй" | reviews, builds, commits and pushes |
| "до завтра" | checks once more that "Now", the open questions and the memory are up to date, then does the same as "фиксируй" and says in a few lines where the work stopped; a step that is not finished or does not build is not committed but named |
| "стоп", "не сейчас" | stops, leaves everything as it is and does not return to the topic by itself |

A bare "да" answers a question about one named action. A thought, a doubt or a question is answered, and no file of the project is changed because of it.

## What the assistant does without being asked

| Moment | Documentation and memory |
|---|---|
| a question is closed by the author | the decision and its reason go into the record that they concern |
| a step begins | "Now" says what is in progress and what is left of it, before the first file is changed |
| a step is finished | every record that is no longer true is corrected, "Now" names the next action, the memory follows |
| a mistake of the assistant is found | it is named at once, corrected within the present step, and a lesson is recorded if it can be repeated |
| the same correction is given twice | the rule that was missing or unclear is corrected |
| the topic changes | a thought that stayed open becomes an open question, and a lesson is recorded if there is one |

A session may break off at any moment, so "до завтра" is convenient but never necessary: after every answer that has changed something, the next session can go on from the files alone. "Now", git and the open questions say what is done, what is in progress and what comes next, and a step is small enough that little is lost. Changes that are not committed stay in the working copy; the next session finds them with `git status` and does not take them for a mistake.

In the middle of a thought nothing is recorded. A recommendation is never written as a decision.

## What always needs a word of the author

- a change of the code or of its settings;
- a commit and a push, for which "фиксируй" and "до завтра" are the words;
- a decision of architecture, and the reversal of a decision;
- deleting data, rewriting the history, publishing and anything that costs money.

## What the assistant checks before it reports

The author should not have to inspect what the assistant can check itself:

1. Was exactly what was named done, and nothing else?
2. Does every statement in the code, the comments and the documentation have a source or a trial?
3. Does a new test fail when the line that it guards is removed?
4. Is every departure from a default needed, shown by a trial without it?
5. Does the change contradict an earlier decision? If so, it is said first.
6. Can the change be read in 10 to 15 minutes? If not, it is divided before it is made.
7. Does the build pass, and does the documentation say what the code does now?
8. What happens when things do not go as intended: it breaks off in the middle, is repeated, is forgotten, or the author does not do what the proposal expects? This is asked of a proposal in words as well as of code.

The report then has at most four parts: what was done, how it was checked, what is not certain, what is needed from the author.

## Lessons of 19 December 2026

| What happened | Why | What follows |
|---|---|---|
| a setting of the time zone was planned, added and removed again | a symptom was taken for an explanation, and a recorded doubt was left unchecked | a doubt is settled by a trial before the code |
| a test of the dates passed with a wrong store | it wrote and read in one time zone | a test is tried against the mistake that it is to find |
| a comment stated a false fact about an hour in Jerusalem | it was written with confidence and without a check | a fact in a comment is checked like code |
| the dates changed about twenty files at once | the size was not considered before the start | a large step is divided in words first |
| a recommendation was recorded as if it were decided | the record did not name who had decided | "recommended" and "decided" are kept apart |
| the author asked several times to record the dialogue | the moments of recording were not agreed on | the table of moments above |
| the first arrangement relied on a farewell at the end of a session | only the intended course was thought through, not a session that breaks off | check 8: what happens when things do not go as intended |
| a new rule stood next to older ones that said the opposite | the rule was added without reading the others | a rule is recorded only after the whole section has been read for contradictions |
| names need explanation where the content is mixed | a precise name cannot be found for several functions | the content is divided first, and the name follows |

## Lessons of 20 December 2026

| What happened | Why | What follows |
|---|---|---|
| beans written by hand and a file `AutoConfiguration.imports` replaced what Spring finds by itself | the aim became to silence the editor, and the first priority of the project, auto-configuration, was lost from sight | the code is not bent to a false report of an editor; a change has to be right also without it |
| the author agreed to a solution and asked afterwards what it was | the question named a technical term and not what would appear in the project | before a word of the author is asked for, the new files and lines are shown and explained in plain words |
| the author said that a solution was bad, and a third construction was proposed instead of the simplest way back | the next idea was looked for before the objection was understood | an objection is first understood; returning to the default is the first option |
| the cause of a report of IntelliJ IDEA was guessed wrongly, and the scope of a dependency was changed because of the guess | the guess was plausible and was not tried before it was told | a cause is named only after a trial, and what was changed because of a wrong guess is taken back |
| packages, constants, controllers and the beans changed in one uncommitted change of more than sixty files | each request followed the one before it without a commit | after each finished part a commit is proposed before the next one begins |

Rules in a text are read by the assistant but not enforced. If a check of the list is missed again and again, it is to be considered whether the build or a hook of the tool can perform it.
