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
| "что дальше", "давай по шагам", "по шагам", "давай по порядку", "по порядку" | one and the same: names one concrete task that is being solved and the options for it, with a recommendation, and nothing else: no plan, no list of what comes later, no second task; the next one comes only after the author has closed the present one; changes nothing. The task is the one under discussion, or else the first one of "Now" |
| "делай", after that answer or with a step named | the whole step: code, test, trial, build, documentation, memory, report |
| "на твоё усмотрение", "додумай сам", "думай сам", "делай как хочешь" | chooses in the question that is being discussed, does it and records the choice as one that may be reconsidered |
| "проверь", "проверь проект", "проверь структуру" and the like | the code, the structure, the names, the architecture and the rest of the project by [the lists below](#the-check-of-the-structure), or only the thing that is named; corrects breaches of recorded rules that change no behaviour, asks about the others, and says in a few lines what was found |
| "подумай", "выводы", "сделай выводы", "документация", "фиксируй", "зафиксируй", both also with "изменения", "сделай коммит и пуш", "обнови документацию", "обнови память", "обнови заметки", "до завтра", "до следующей сессии" | one and the same, and any one of them means the whole, always in this order: thinks the questions that are open in the dialogue through to the end, with the sources and the code, one common cause, what is ready in the JDK, in Spring and in the project before anything of its own, a trial where there is a doubt, and one recommendation, recorded as such, and withdraws an earlier advice that does not stand; reviews the repository, the structure included, by [the lists below](#the-check-of-the-structure); brings the documentation in line with the dialogue since the last commit, "Now" and the open questions included; draws the conclusions and writes them down, those about the project in the records that they concern and the lessons of the common work in this file, or nothing if there is nothing new; brings the memory in line; builds, commits and pushes; and says in a few lines what was committed, where the work stands and what is to be considered. A step that is not finished or does not build is not committed but named. The code is not changed, apart from a breach of a recorded rule that changes no behaviour. The word only says where the weight lies: "подумай" on the thinking, "до завтра" on where the work stands |
| "стоп", "остановись", "не сейчас" | stops, leaves everything as it is and does not return to the topic by itself |

The words stand for their meaning: another word or phrase that says the same is the same command, as the author said on 25 December 2026.

A bare "да" answers a question about one named action. A thought, a doubt or a question is answered, and no file of the project is changed because of it.

## What the assistant does without being asked

| Moment | Documentation and memory |
|---|---|
| a question is closed by the author | the decision and its reason go into the record that they concern |
| a step begins | "Now" says what is in progress and what is left of it, before the first file is changed |
| a step is finished | every record that is no longer true is corrected, "Now" names the next action, the memory follows |
| a mistake of the assistant is found | it is named at once, corrected within the present step, and a lesson is recorded if it can be repeated |
| the same correction is given twice | the rule that was missing or unclear is corrected |
| a topic has given an outcome | the whole sequence, without a request: the sources, the code of the project, the options with a recommendation, the observations in the documentation, the conclusions from the dialogue, the memory, the commit and the push, a short report |
| the topic changes | a thought that stayed open becomes an open question, and a lesson is recorded if there is one |

A session may break off at any moment, so "до завтра" or "до следующей сессии" is convenient but never necessary: after every answer that has changed something, the next session can go on from the files alone. "Now", git and the open questions say what is done, what is in progress and what comes next, and a step is small enough that little is lost. Changes that are not committed stay in the working copy; the next session finds them with `git status` and does not take them for a mistake.

In the middle of a thought nothing is recorded. A recommendation is never written as a decision.

## What always needs a word of the author

- a change of the code or of its settings;
- a commit of changes in the working copy that the assistant did not make; the finished and more or less significant changes of its own it commits and pushes at once, without a word;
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
9. Does the change bring a smell of [code-smells.md](code-smells.md) into the code, or remove one that is listed there? The note follows.
10. Does every dependency of every module still have the right kind, such as `implementation` or `runtimeOnly`, by what the code imports now? A removed import can turn one into the other, and the build does not notice it.

The report then has at most four parts: what was done, how it was checked, what is not certain, what is needed from the author.

The numbers of the stages in the lessons are those of the plan of their day; the plan was renumbered on 1 January 2027.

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
| packages, constants, controllers and the beans changed in one uncommitted change of more than sixty files | each request followed the one before it without a commit | each finished part is committed and pushed before the next one begins |
| a starting point for each of the five combinations was given up after a day | a module was made for a difference that lies only in settings | a module stands for a difference in the libraries; a difference in settings is a profile |
| the advice on the names of modules was given partly from memory and checked only after the author had doubted it | the answer seemed obvious | a fact is checked before the first answer, not after the question whether it is certain |
| a line of code that sets the language was defended, although two settings of Spring Boot replace it | one setting was tried, found insufficient, and the search ended there | before code of the project's own is defended, the other settings of the same mechanism are looked for |
| lists of profiles that differed were recommended because each difference had a reason | the reason was known to the assistant and not visible to the reader | like parts look alike, as the principle of least astonishment in `CLAUDE.md` says |
| the way to choose the DBMS was rewritten four times, through a placeholder of the project's own and a profile that stayed active beside the chosen one, before two ordinary settings of Spring met every wish | each wish was answered by a new construction, and the difference between `include` and `active` was not looked at first | all the wishes are written down together, and the standard settings are tried before a construction of the project's own |
| the author asked what a new line of the settings was for after it had been committed | the report named the line but not its purpose | the report says of every new line of the settings what would happen without it |
| the author asked about `include`, `active` and `default` many times over | the answers began with the history of Spring, and one of them said wrongly that Spring Boot had reversed the order of the sources | an explanation begins with the two lines of our own file and one start of the application; the history is told only when it is asked for |
| an asymmetric line was recommended for MongoDB as a protection, hours after the principle of least astonishment had been agreed on | the danger was weighed by itself, without the principles already chosen | a proposal is checked against the decisions of the day first, and a protection is looked for that keeps like parts alike |
| an import was recommended as a guard of the profiles, then withdrawn, because it allowed one profile only; an earlier rejection of imports was then named as a reason, although it concerned another use | the solution was checked against the present set of profiles only, and the earlier record was applied by the name of the setting and not by its purpose | a solution is tried against a set that has grown, and an earlier decision is an argument only if its situation was the same |
| a sentence in the README was recommended against a wrong `include` or `default` | the likelihood of the mistake was weighed instead of the aim, that it cannot be made | what must not happen is prevented by the application; the documentation explains a protection and never replaces it |

## Lessons of 21 December 2026

| What happened | Why | What follows |
|---|---|---|
| the author asked whether `include` and `active` load the files of settings, and needed three more messages to learn that the answer was yes | the answer began with "yes, but" and a remark about the mechanism that sounded like a denial | the first sentence answers the question in full and by itself; a refinement follows separately and does not seem to contradict it |
| a rule in the documentation was listed among the guards against a forgotten test, a day after it had been agreed that a text protects nothing | the table was filled for completeness | an option that a principle already excludes is not offered |
| a check for forgotten test classes was refined over several answers before it was asked why there are classes to forget | the symptom, a missing class, was guarded, and its cause, the repetition by hand, was named by the author | before a check is proposed, it is asked whether the mistake can be made impossible |

## Lessons of 22 December 2026

| What happened | Why | What follows |
|---|---|---|
| a setting of the driver and an import of the files of the parts were proposed, although both had been tried and given up, as the records said | the proposals were reasoned before the records of the project were searched | before a solution is proposed, the records are searched for an earlier trial of it |
| a review was named as the protection of the conventions that nothing enforces, right after a text had been declined as one | the word gave a place to what remained unguarded | what the structure does not guard is called unguarded, and a review or a rule is not offered as a protection |

## Lessons of 23 December 2026

| What happened | Why | What follows |
|---|---|---|
| the services were made classes and became interfaces again on the same day | the recommendation weighed the need for an interface and not that the services would no longer look like `StorageUserDetailsService`, although the principle of least astonishment had been agreed on | a proposal about one class is first tried on all the classes of its kind, side by side |
| the author repeated one thought about events three times | the answers corrected the word before they said in which sense the thought is right | a repeated thought is a sign that it was not understood; its right sense is named first, and the limits after it |
| a hint for the editor seemed not to work | IntelliJ IDEA had checked the file as it was before the change; the line number in its report showed it | after a change on the disk the report of the editor is trusted only if its line numbers match the file |
| "Now" told to divide a class, and the author's question why showed that there was no need | the list of mixed places counted the converters in the file and did not ask for its reasons to change | a place enters the list only with the harm that it does; without one it is left as it is |

## Lessons of 24 December 2026

| What happened | Why | What follows |
|---|---|---|
| value objects were advised against three times and then recommended, once the author had named the uniformity between the parts of the application | the first answers weighed the price of the classes and not the requirement of the project that identity rests on the structure | a proposal of the author is weighed against the requirements in `CLAUDE.md` first, and against its price afterwards |
| the UUIDs were said to need no types, and the next argument of the author showed the opposite for the sharing of notes | only the rules of a value were considered, and not the confusion of values of one type | a value is asked two questions: has it rules, and can it be confused with its neighbour |
| a test was recommended against a check that can be lost unnoticed, and the author had to repeat that reliability rests on the structure | the trial had shown a weakness of the structure, and it was answered with a guard | a weakness that is found is first answered with a structure in which it cannot occur |
| an enum of rules, a validator and an exception were written for each value, and the author found them too complex and unclear | the independence of the object from Jakarta Validation was weighed, and the reader was not | the number of files and the first reading by a beginner are weighed before a pattern is repeated for a second value |
| the author had to repeat the wish for replaceable fields three times and asked why such an approach had not been proposed | each answer weighed one class and its price and began with an objection, although the requirement that reliability rests on the structure led to the whole scheme | from a requirement of the author the whole scheme is derived and shown at once, with the part that is not recommended and its reason |
| the interfaces of models were judged from memory until the author asked about large systems | the question of practice was not asked by the assistant itself | an unusual pattern is looked up in the sources of known systems before it is judged |
| the author asked in several ways whether the approach is understood, approved and supported | the answers held a "yes" together with reservations, so that the reservations were heard first | support and disagreement are said in the first sentence and by name, a price is named once, and what the author has chosen is then done fully |
| an evening of discussion passed after the direction had been agreed on, and the first step was not made | nearly every answer ended with new reservations and one more question | once the direction is chosen, the next step is named in one line with the word that starts it, and the discussion is not reopened by the assistant |
| the author stated the same requirement in new words, each time adding a part: replaceable fields, a descriptive core, a move to another language, rich adapters | the parts were answered one by one | the parts are put together into one sentence and given back to the author, so that it is seen whether the whole is understood |
| the author repeated "the core is radically declarative" after an answer that already agreed | the answer turned a decision into another proposal with a question at its end | a decision is recorded as one and confirmed in a sentence; its consequences are named as recommendations, without asking for the decision again |
| authors and years of the known approaches were named from memory in the answers and checked only before they were written down | the question sounded like a conversation and not like a fact to be checked | names, years and quotations are checked before the answer, or the answer says that they come from memory |
| the same note recommended to keep Jakarta Validation and `@Service` in the core and, further down, to remove them; two updates of the documentation had passed it by | each update added a section and did not read the older ones beside it | after a decision the whole note that it concerns is read for sentences that say the opposite, before anything is added |
| the author was told that Evans keeps the steps of a scenario inside the core, while his reference separates the model from the logic of the application; and the pattern that names the direction of the author was found only when the sources were read | the approaches were compared from memory and from the first lines of their pages | what an author holds is said after reading that author, and the reading comes before the comparison and not after it |
| the author had to ask for the whole series of articles, then for the comments, then for the discussions around them; the comments had even been cut off as superfluous | a source was taken for the text of its author alone, and the reading stopped at the first article that answered | a request to read a subject covers the whole series, the comments and the discussions: the author says why, the readers say where it hurts; what was not read is named |
| the author sent the same question four times, each time with more technologies in the list | each answer added a row for the new names, and no rule for a name that is not in the list yet | when a list grows by examples, the rule behind it is looked for and written down, and the examples stand under it |
| a statement that no example of a field as an interface was found became wrong an hour later, when Apache James was read | the first search looked at four systems chosen from memory | "not found" is said together with where it was looked for, and a wider search precedes a judgement built on it |
| a command stood still for five minutes on a tool started inside it, and the steps after it did not run | a trial, edits, a commit and a build were joined in one command | a trial that may wait for input runs by itself and with a limit of time |
| a `switch` over the outcomes was recommended, although the author had long ago called `switch` a smell and the memory held it | the memory was not searched for the topic before the answer | before a construction is recommended, the recorded preferences of the author on it are read |
| the author said "patterns that replace `switch` and private methods" three times before the patterns were listed | the first answers explained when a `switch` is harmless instead of looking for its replacement | a preference of the author is first carried out to its end; the reservation is one sentence |
| a border "no choice by kind in the core" was proposed, and the code, read one answer later, did not keep to it | the rule was worded before the code was searched | a rule about the code is checked against the code before it is proposed |
| the author had to ask for the same sequence again: look at the subject, record it, draw the conclusions, commit | the records were tied to a command or to a closed question, while a discussion of principles closes no question | the sequence belongs to every topic that has given an outcome, and what is not decided is recorded as an observation |
| the storages were called an example of good polymorphism, and a comparison of their files showed the same decision written three times | the structure was judged by its interfaces and not by the text behind them | parts that are alike are compared line by line before they are praised |
| most smells were first listed as "present on purpose", and the author answered that smells are to be avoided radically | what the code does now was defended before a way out was looked for | the present code is no argument for itself: for each place the way out is named first, and then what stands against it |
| the author gave up the "pragmatic" structure on the evening on which its contradiction with the theme had been noted as an open question | a decision was still used as an argument after its reasons had fallen away | when a new decision takes the reason from an older one, all records are searched for the older one at once, and those that still rest on it are named |
| the requirement that `core` is understood without knowing a technology showed traces that the scheme had missed: regular expressions, a comment about PostgreSQL, hints for the editor | the core had been checked by its dependencies, and not by what its reader has to know | a requirement of the author is turned into one question and asked of every file; after a stricter requirement the milder wordings of it are corrected as well |

## Lessons of 25 December 2026

| What happened | Why | What follows |
|---|---|---|
| the author asked whether the scheme gives a declarative and agnostic core, then a pure one, then what is proposed, and ended with "if you have understood my direction, do what you propose" | each answer explained one more property and its limits, and did not say that all of them are one direction | when a question comes back with one more word, the whole direction is first given back in one sentence, and then the step that starts it |
| all the tests passed after the hashing of a password had moved, and none of them reaches the hashing | "the build passes" was close to being taken for "the behaviour is the same" | after a change it is asked whether a test runs through the changed line; if none does, it is tried on the running application, and the report says so |
| tests were recommended a day after the author had put them off, and the author answered with a request to be reminded at the right time | the recommendation named a moment that suited the assistant, "now", and not the condition that the author cares about, that nothing is written twice | what is put off is recorded with a condition that can be checked, and the assistant watches for it and reminds once |
| `runtimeOnly project(':security')` was added right under `implementation project(':core')`, and the author's question about the two words showed that the older line was wrong | the new line was weighed, and its neighbours were taken as right because they had stood there before | when a line is added to a list, the lines beside it are checked by the same rule |
| a replacement of the names of the modules in all the documents also changed `${database:mysql}`, a property | the pattern saw the text and not its meaning | every place that an automatic replacement has changed is read before the commit, as was done here |
| several commits of documents alone were made without the build that `CLAUDE.md` asks for before a commit | the open proposal to leave it out for documents was treated as if it had been decided | a proposal that is not decided changes nothing in the way of work |
| a new order of the steps of the core dropped two ports that the author had asked for, and "do you remember our discussion of the architecture?" was needed to notice it | the plan was simplified by its own logic and not read against the recorded requirements | a changed plan is compared with every requirement of the author on its subject before it is shown |
| the packages `operation` and `need` were proposed, and the author had never heard of them | the names were made up, and it was not said that they were | a structure and its names are looked for in known projects before they are proposed, and an own name is called so |
| the assistant advised to divide the ports of the storage "when Elasticsearch comes", and the author had to repeat what the core is for | the advice weighed the present code and the number of files, and not the purpose that the author had stated | an advice about the core is held against its measure first: does a planned technology change it? |
| `SignUpUseCase` stood beside `CreateNoteUseCase` right after a like structure for like parts had been agreed, and the author noticed it | the word was taken from the page and not held against the agreed pattern | new names are laid side by side and compared before they are shown |
| `Find` was defended as the more exact word, and the author chose the words of CRUD | exactness of one word was weighed, and not that a reader learns one closed list | one vocabulary that everybody knows is preferred to the best word for each case |
| "do you use only buckpal?" showed that the names rested on one project, and the comparison made then described the library of DDD by Examples wrongly | one source seemed enough, and then the list of its files was read and not the files | several known projects are compared, and a statement about a project rests on its opened files |
| the author sent the list of approaches three times, each time a little longer | the first answers weighed the approaches one by one, and did not say what is still missing for all of them together | a repeated list is answered with one picture: where each item belongs, what is not met yet and which step meets it |
| `core` was divided by layer, and the author had to remind that the application becomes microservices, which take a function whole | only the present defect, a page that can reach a storage, was weighed, and not the stages 60 and 64 | a structure is held against the whole plan before it is proposed, and first against the stages that divide the application |
| the author had to say several times that use cases are a layer of their own in clean architecture, before the assistant proposed `use-case` beside `core` | a rule of `CLAUDE.md` about modules was applied without noticing that it disagrees with the rule about atoms, and each answer defended the former one | when the author returns to a thought for the second time, a solution in which it holds is built first, and only then is it weighed against real objections; two rules that disagree are named at once |
| `common` was divided into `validation` and a leftover, `model/record`, and the question "why is `record` in the model?" was enough to dissolve it | the part that was left over got a module, because it had to lie somewhere | when a mixed part is divided, everything in it is placed by what it is, and nothing is kept as a leftover |
| "фиксируй" came as the answer to a question that offered a change of the code and a commit in one sentence | the question joined two actions, of which the command names one | the command means the documentation and the commit, and never the change offered beside it; a question about a change does not mention the commit, which follows by itself |
| the author asked for a view independent of their own opinions, and it said that the structure ran ahead: 70 commits since 24 December without a new function, and no note could be saved | almost every answer had ended with an offer of one more rearrangement | after a rearrangement a function goes through it next, and what hinders there decides about the following one |
| a search of GitHub for `port/in` found nothing, although buckpal has this directory | the search did not understand the query, and an empty result looks like an answer | a search is first tried on a case that is known to exist; only then does an empty result mean something |
| `port.in` and `port.out` were taken because a known project has them, and the author, who had never met them, found them not obvious | "established" was weighed, and not whether a reader who does not know the project understands the name | a name passes two checks: known projects use it, and it is clear without knowing them; the second one decides |
| the first function after the rearrangement of the modules needed three files of the pages and none of the core | the structure had been judged by reasoning alone until then | the number of modules that a function touches is the measure of the structure, and it is named in the report |
| `port` was recommended with the remark that it is not clear to everybody, and the next question of the author was how it differs from `usecase` | the word of the pattern was kept although the check had just been written down | a name that needs a remark has failed the check; the thing is named after what it is for, as `storage` |
| "how does `usecase` differ from `port`?", "`ReadNotesUseCase` and `ReadNotesStorage` do not differ at all" and "they differ only in the number of arguments" were answered one by one | each question was taken by itself, and all three pointed at one place, a boundary that the structure did not show | several questions about one place are a sign of a defect there: it is named as one cause, and the change that removes it is proposed |
| the assistant advised to keep the interfaces of the storage in the module of the use cases, and withdrew it when the author proposed to divide them | the advice rested on what changes together, and nobody had looked who uses what | before an advice about a boundary the imports are listed; a reversed advice is named as reversed |
| `git grep` with `\b` gave an empty answer again, after the same mistake had been found before | the lesson was in the summary of a session and in no list that is read | with the git of this computer a search uses no `\b`; an empty answer is checked by a pattern that must find something |
| a clear name came first, then a clear package, and only then the module was seen: `port.in` and `port.out`, `usecase` and `port`, `usecase` and `storage`, `core-storage` | a vague name hides that two things lie in one place | names are cleared before a division is discussed, because a precise name often shows the boundary by itself |
| modules for the ports were made, given up on the same day because of their nesting, and came back as one flat module on the proposal of the author | together with the unfit form its purpose was given up, the protection of the storage from the pages, and it was put off until 10 | when a form is rejected, its purpose is written down and another form is looked for at once |
| `core-storage` was made as one module by the word of the author, who then said that this had been a mistake and that the assistant should have noticed it | the assistant had seen that the other layers are divided, but called it an open question without urgency, and even drew a conclusion in favour of the exception | a command that disagrees with a rule of the project is carried out, and the disagreement is named at once and plainly, with the rule and a recommendation; a reason is not looked for afterwards |
| `core-service` was advised against, because one word would name the promise and its implementation, and `CreateNoteStorage`, because it reads as the creation of a storage; both objections fell at the second question of the author | the same thing had been recommended for `core-storage` and `spring-storage`, and nobody reads `CreateNoteService` as the creation of a service | an objection is first tried on the parts that are accepted already; if it would reject them too, it is no objection |
| each corrected name showed the next one: the package, the module, the pair, the interfaces, the implementations | the names had been weighed one at a time | names are weighed as a table of all the layers, in which an exception is seen at once |
| the assistant said several times that the structure or the names were finished, and each time the next question of the author found one more unevenness | the statement rested on an impression and on the wish to go on to the next function | "nothing is left" is said only after a list made from the code has been compared with the rule, and the report names what the list has shown |
| the author asked to mark everything that is built around a note as open to revision | the documentation said "as the author decided" of answers that were only taken in order to go on | what is built is not decided by being built; a behaviour is recorded as the variant for now with the others that were weighed, and what the assistant has chosen is named as such |
| the assistant said that the Spring PetClinic edits and deletes through addresses of their own, and its controllers have no deletion at all | the statement came from memory | a reference is opened before it is used as an argument, and what it does not have is said as well |
| the Spring PetClinic REST answers an empty list with `404` and opens its API to every origin | a reference application is an example and no standard | the approach is followed, and each departure is written down with its reason, as `CLAUDE.md` asks |
| two pictures of the pages showed no styles, and the page of an error seemed to lack its text; both were mistakes of the check, which found files of an earlier run and did not present itself as a browser | the check had not started from a clean state | a surprising result is first tried again with a clean check, and only then looked for in the application |
| the list after a creation was confirmed by the author and gave way to the page of the note a few steps later | the decision was taken when the page did not exist yet, and nobody had written down on what it depended | a decision is recorded with its condition, and when the condition changes the assistant names the decision again |
| the structure was called good or excessive by opinion | nothing had been counted | after a function the modules that it touched are taken from git, and the table in `architectural-approaches.md` goes on |
| the update of the storages was tried first on a copy without the check of the version, and the tests failed there | a test that has never failed proves little | what protects from a loss of data is removed once on a copy, to see that a test notices it |
| of four requests of one form for editing three left a superfluous copy; the documentation called such cases few | the limitation was accepted before the page existed and nobody could count | an accepted limitation is measured when the function is built, and the number goes beside it for a new decision |
| the same sentence, "make conclusions from our dialogue", was written again and again | a command that is often repeated had no word of its own | the author made "выводы" a word of command; when a request comes for the third time, the assistant proposes a word for it |
| "Now" and the step were brought up to date after the editing of a note, while five other places still said that a note cannot be changed | only the records about the function itself were read again | after a function the documentation is searched for sentences that said "not yet" about it, and for numbers, such as how many classes there are |
| the structure had been called finished several times, and the lists from the code found a circle between two packages that stands since the layout was made | it was checked by reading and by impression, and only for the part under discussion | the author asked that every command of this kind includes the check; it is described below, so that it does not depend on the memory of the assistant |
| the five calls that read a `CreatorId` from the principal were weighed twice, and only the author's question about an `OwnerId` showed that the parameter means the one who asks | the type was checked by its value, which is right today, and not by what the name says in each place | a type is read in every place where it stands: does it mean the same there, and will it after the next stages of the plan? |
| the author asked once more for a type of its own for every field, and wrote that this had been said many times | the wish was recorded and even recommended, but it stood as one of many steps, behind others that the assistant found more useful | a wish that the author repeats goes to the front of the order, and "Now" names it as the next action |
| a variable in the constructors of `Note` and `User` hid a field, and the author found the warning after the assistant had reported none | the assistant relied on the inspections that it can start, which do not contain this one | "no warnings" is said of the inspections that ran; this case has a line of its own in the lists |
| `StorageTests` compared dates in every test, and none of them noticed the precision of the time that the services take | every test gave its dates itself, already in milliseconds | when a source of a value is replaced, it is asked which test uses the real source; the new test is broken once on a copy |
| the tests of the controllers passed while every page showed the keys of its texts instead of the texts | the module of the pages did not switch on its own profile, and no test looked at a text | a test of a page looks at one text of it, and a module is tested with the settings with which it runs |
| test fixtures in `spring-storage`, a directory without code of its own, were recommended and made, and looked wrong to the author at once | the way of the containers was carried over without a look at where known projects keep fixtures | also a place in the build is compared with known projects before it is recommended |
| interfaces of the project for the time and for a new identifier were recommended several times, and the JDK and Spring turned out to have both | the ready means were not looked for, although `CLAUDE.md` asks for it before every proposal | before an interface of the project is proposed, the libraries that are already in use are searched for one |
| the constants of a note were put beside its values, and the author asked twice why they are there | they were moved to where they needed the fewest public fields, and not to where their kind belongs | after a division each package is read by its name: is every file in it what the name says? |
| after that the constants were put above the entity, and the author asked at once why the note is inside and the constants at the entrance | the move answered the question that had been asked and avoided a circle, and the tree was not looked at as a whole | the tree is read from above as a newcomer reads it: the main thing comes first, and what stands beside each other is of one rank |
| `core-model/entity` was recommended for the ancestors after a look at the Spring PetClinic alone; the author said that one source is not enough, and that the name misleads, because the module holds more than entities | the same had been said of buckpal before, and the quick answer seemed sufficient | several projects and the source of the notion are compared before a name is recommended, and the name is then read against everything that the module holds |
| a search of the code gave an empty answer again, because `git grep -E` was given `\s` and `\b` | the lesson forbade a pattern and named no habit in its place, so the hand wrote the usual one | a rule names what is done instead: `git grep -P`, which understands both; `-E` on macOS follows POSIX, which has neither, and reports nothing |
| to keep the private constructor of the files of constants was recommended, and the author answered that private constructors are a smell as well | the forms were compared by custom, and the exception in `CLAUDE.md` was taken for the wish of the author; that the constructor may simply be left out was not among the options | the first option of a comparison is to leave the thing out |
| "давай по порядку" was taken for the command to make the whole step, and 17 files were changed; the author had asked for the changes and their options one by one, and the files were put back before a commit | the question before it offered a change, so the answer was read as consent, although it named no action | an answer that names no action and is not a bare "да" changes no code; in doubt the assistant goes on proposing |
| the final class without a constructor was recommended after an empty report of the inspections, and the editor of the author showed a warning of SonarQube at once | the inspections that the assistant can start do not include SonarQube | the rules of SonarQube for the construction in question are read in its source before a form is recommended |
| the limit of a note was defended with the standard and the settings of today, first for a short note and then for any future character; the author asked about long documents and about a change of the standard | the calculation was correct, and it was not asked what happens when its premises change | a number that rests on a foreign limit is weighed by what happens when that limit changes, and who notices it |
| a new limit of a note was recommended, and the author said that it was taken out of thin air | the number followed from an estimate of the assistant, which was not named as one | a number has a source, such as a known system or a need of the application, or it is called an estimate |
| after three numbers for the limit of a note the author said that the limit was being fitted and the problem not solved | every remark was answered with another number, and the first question, what the limit is for, was not taken as a question about the rule itself | when a value is doubted a second time, it is asked whether the thing it belongs to is needed, and whether it stands in the right place |
| the name of the limit, its unit, its number, its place and the lean of the password on BCrypt were found by the author one after another | each remark was closed by itself, and nobody asked what the other limits of the project look like | a fault found in one place is looked for at once in all like places, and the finding becomes a question of the check |
| to move the constants into their types was recommended three times, against the recorded rule that they stand in a file of their own; the author declined it because the constants are then searched for in several classes | the rule was treated as the price of a solution, and nobody asked what the author gains by it | a recorded rule of the author is a condition of the search; a solution within it is looked for first |
| a type `Version` was planned for the core and met the annotation `@Version` in six classes of the storages | the name was weighed inside the core alone | a name of the core is also tried beside the names of the libraries that the adapters use |
| the index of the notes of a user was missing in PostgreSQL, while MySQL and MongoDB had one | the two schemas looked alike, and nobody asked what each DBMS does by itself; no test measures speed | schemas are compared by what the DBMS holds, such as `show create table` and `\d`, and not by the text of the scripts |
| a rule was recorded that small departures are not reported; the author answered within minutes that it is better to be on the safe side and report them | "really surprising" was taken for a limit of what to report, and not for its order | a wish to be told is read widely: everything is reported, the important first |
| three constants of `UserConstants` were used by no class of the model; two tables of the notes already said so, and they moved only when the author asked whether constants might stand in the wrong place | the check asked whether a constant stands in the file of its function, and not who uses it; the finding waited for a later step, although nothing held it back | for each constant the modules that use it are listed; a finding that depends on no later step is proposed as a step of its own, and not tied to one |
| the harm of an anaemic model was written into the documentation from memory, and the text of Fowler, opened later, named another one | the page did not open, and the answer said so, but the record did not | a record that rests on memory says it in the record itself, and is checked as soon as the source can be read |
| the author had chosen `auth` for a session in the cloud, and two commits went to a branch that the session had made for itself; it was said only when the author asked | the branch was taken from the settings of the session and not compared with the one in which the work goes on | at the beginning of a session the branch is compared with the one of the author, and a difference is named before the first commit |
| asked how two constructors would look with Java 21, the assistant kept silent while a build was running, and then gave whole files and a table of differences; the author had to find out alone that nothing differs but a variable | a detail found by the way was presented as a difference that matters, and the main fact was not said | a question that comes during the work is answered at once, in one sentence that says first whether the difference matters; code is shown only where it differs, both versions side by side |

## Lessons of 26 December 2026

| What happened | Why | What follows |
|---|---|---|
| constants in the types that they describe were recommended without a word that the author had declined them the day before, although both the decision and its reasons were recorded | the code was counted, and the notes were not searched for the same question | before a recommendation the notes are searched for an earlier decision about it; if there is one, it is named first, with what has changed since |
| the author asked how every heir can be obliged to keep common rules, and got four answers about repeated lines, `null` and a plugin before the plain one: a constructor of an abstract class | the example was solved in place of the question, and the abstract class had been put aside by counting lines | the question is first said again in general words, without the example, and each way is weighed by what it guarantees |
| a discussion in a side chat led to decisions that this conversation did not know; asked about them, the assistant could only say so | a side chat takes the conversation with it and hands nothing back, and nothing had been written into the repository | what is decided elsewhere is brought back as a text or as a commit; the assistant says at once that it does not know it and never guesses |
| the author brought the decisions back as a task with the reason, the steps, what is not to be done, the order and what had not been tried yet, and two refactorings of 23 files were done without one question | the limits were named beside the aim, so nothing had to be guessed | the form is worth keeping for a larger step; if a part of it is missing, the assistant names its assumption |
| a refactoring that "changes no behaviour" did change a message, which no test noticed; it was found because one small program ran over the old and the new `core` and its outputs were compared | tests check what somebody thought of, while a comparison shows every difference | before a refactoring of `core` is reported as such, the outputs of the old and the new version are compared, and each difference is named |
| the first full build in the cloud passed only after about twenty minutes of attempts | the container had no Java 25, its Docker was not running, and Maven Central refused requests that came too often, after which Gradle remembered files as missing | in the cloud: install the JDK, start `dockerd`, and give Gradle the mirror of Maven Central at Google by an init script outside the project; the settings of the project are not changed for it |

## Lessons of 27 December 2026

| What happened | Why | What follows |
|---|---|---|
| asked to move the constants of `CommonConstants`, the assistant analysed them and recommended a place that had already lost its sense: the night before, a session in the cloud had made `Entity` and `ValueObject` abstract classes, and the local copy was 13 commits behind | the state of the work was read from the local copy, and `git status` compares with what was fetched last and not with the server | a session begins with `git fetch`; if the local branch is behind, this is said before anything is analysed |
| `EntityState` was recommended several times and withdrawn when the author said that it was not clear | the recommendation weighed the repeated check and not the measure of `core`, clarity without an explanation | a new type for `core` is first shown as its reader would meet it, by its name and one line of its use; if it needs an explanation, it is not recommended |
| the author asked about `Entity<T, ID>`, and the assistant answered about `T` of jMolecules, while the author meant the content of the entity | the first meaning that came to mind was taken for the only one | a short proposal of the author is compared with the code of the project first, here `ValueObject<T>`, and the meaning that is assumed is named at the start of the answer |
| `Validatable` was advised against, and the author had to explain the idea again before it was tried and recommended | it was judged by the interface alone, `validate()` that somebody has to call, and not by the form in which the ancestor calls it, although this form had been named in passing | an idea of the author is weighed in its strongest form, and tried in it, before anything is said against it |
| the author had to push every step on `common`, and said that this was tiring: the assistant offered one small remedy at a time and defended the form that was there | each question was answered inside the decisions already taken | when the author gives a whole area to the assistant, as `common` on this day, it is looked at anew, the extreme form is tried, and the finished steps are made one after another without a question between them |
| the author waited for the proposal to remove the packages `entity` and `values` and had to make it | the composed `Entity` had taken away their reason, and only the code was changed | after every change of a structure it is asked what else stood on the old one: packages, names, constants, visibility, texts |
| after the packages were removed, three empty directories stayed on the disk, and the author saw them first | git does not show an empty directory, and the check asked only git | after files are moved, the directories are looked at on the disk as well |
| the author asked that neither the work nor the way to it is lost | the notes held outcomes, and the way only where it had been asked for | at every commit the whole dialogue of the session is gone through, as `CLAUDE.md` describes |
| tests of `core` were proposed again, against a recorded decision | the decision was not looked up | before a recommendation the records are searched for an earlier decision |

## The check of the structure

Asked by the author on 25 December 2026 for every "выводы", "фиксируй" and "до завтра". The lists are taken from the code, and each is compared with its rule:

| List | Rule |
|---|---|
| the imports between the packages of the project | no two packages know each other, directly or through others; `core` knows neither `user` nor `note`, except in `core/application`, and these do not know each other |
| the imports of `core/domain`, `core/exception` and of `domain`, `service`, `storage` and `security` of each function | only the JDK, JSpecify and each other |
| the dependencies of each `build.gradle` beside the imports of its classes | the kind is right, and nothing is declared that is not used |
| the classes with their modules and packages | one word for a layer in the module, the package and the ending of the interface; a part is in the place that its name promises; no package in two modules |
| the classes with the same name, and the parts with like content | nothing is written twice, and like parts have a like structure and visibility |
| the changed files in the inspections of the editor | no warnings caused by the project |
| the local variables beside the fields of their class | none has the name of a field; the inspections that the assistant can start do not report it |
| the constants | each is private in the class that uses it, or public in the class whose rule it is because another class needs it; a value that explains itself and is used once has no constant |
| the limits and lengths | each passes [the questions to a limit](architectural-approaches.md#questions-to-a-limit) |
| private constructors, private methods and `switch`, searched for in every file of Java and every template | none; those that remain stand in [the table of the places](architectural-approaches.md#patterns-in-place-of-switch-and-private-methods) with their reason; the report says what was found |
| the files of the modules `web/thymeleaf` and the tests of the web beside the matching files of the Spring PetClinic and the Spring PetClinic REST | done in the same way, even against the rules of the other parts of the project; each departure stands with its reason in [Implementation and interfaces as in the Spring PetClinic](one-application-several-stores.md#implementation-and-interfaces-as-in-the-spring-petclinic); the report says whether the rule is kept |
| the order of the repository and what would surprise an experienced developer of Spring | no leftover files, old names or lines without an effect; every departure from common practice, and above all from the Spring PetClinic and the Spring PetClinic REST, is named in the report with its reason, the surprising ones first, and corrected or put into the open questions if it has none; in doubt it is reported |
| the comments | none, apart from the hints for a tool |
| the tests, by class, annotation and adapter, beside [the table of the tests](spring-tests.md) | every class, adapter and combination stands in the table, and every row that says no still has a valid reason |
| the documentation | no old names and no "not yet" about what exists; every link between the documents leads to a file and a heading that exist, also when no code has changed |

A breach of a recorded rule that changes no behaviour is corrected at once. A question of taste or a decision goes into the open questions with a recommendation. When no code has changed since the last check, it is not repeated.

## To be considered: the command to commit

The order and the content of the command were confirmed by the author on 25 December 2026 and stand in the table of the words above. Proposed by the assistant on 20 December 2026 and not decided:

1. the steps of the command as a skill of Claude Code, a short list that is loaded whole when the command is given; `.claude/` is ignored by git, so the skill would need an exception there;
2. what happens when things do not go as intended: the build fails, the branch on GitHub has commits of others, there is no connection, a question is still being discussed, the working copy holds changes that the assistant did not make, there is nothing to commit;
3. a commit for each subject: the code with its documentation, and the rules of work with the lessons;
4. no build when only documents have changed;
5. a report of the same four lines each time: what was committed, whether it was pushed, what is to be considered, what comes next.

Rules in a text are read by the assistant but not enforced. If a check of the list is missed again and again, it is to be considered whether the build or a hook of the tool can perform it.

## Lessons of 31 December 2026

| What happened | Why | What follows |
|---|---|---|
| a recommendation to leave the verification of Spring Modulith right before the services was withdrawn in the next answer | the question "why so late" was answered inside the present order, and what each ability needs was not asked | the place of a technology is weighed for each of its abilities, by the first stage that gives it something to work on |
| the renaming of `core-model` in the editor also changed the text of `README.md`, where `core-model/user` and `core-model/note` both became `core-entity` | the editor replaces the name of a module in texts as well, without the rest of the path | after a renaming in the editor the changes of the documents are read before they are committed |
| the name `core-entity` was carried through the whole project and taken back within the hour | the assistant named its two weaknesses only in the report about the finished work | a disagreement with a name is said in one line before the work, and the command is carried out all the same |
| a commit was pushed in which two builds still had the old name, and the next commit had to correct it | `git grep` does not see files that were moved and not yet added, and the commit was in the same command as the check, so its failure stopped nothing | after a move the names are searched for in the files and not in the index, and a commit is made only after the result of the check has been read |
| the author began to replace the classes of `common` by interfaces for jMolecules, and the assistant listed what was lost and tried the library itself only at the end | the change was taken as given | when a library is prepared for, it is first tried on a copy with the code as it is |

## Lessons of 1 January 2027

| What happened | Why | What follows |
|---|---|---|
| jMolecules was called of little use, and a trial an hour later showed a mistake that only its rules found | the answer came from its documentation and a comparison in thought | the use of a tool is judged after a trial with a mistake planted in the code |
| the first text of stage 04 took the form of `common` recommended by the assistant for granted | the recommendation was written down while the author was making another choice | a text about a part that the author is changing says only what the author has done |
| the author gave the word to make the project compile with `core-model/common` untouched, and the whole change went through in one step | the command named the aim and the limit | a command of this kind is enough: the assistant names afterwards what the change costs and does not reopen the choice |
| "commit my intermediate edits" came while changes of the assistant were still being built | both stood in one working copy | the edits of the author are committed at once and alone, and those of the assistant after their build |
| the author asked about Spring Modulith and modules, and the answer explained that the word has two meanings | the assistant took the word in the sense of the tool and not in that of the author | the words of the author are taken in the sense in which the author uses them; a module is one of Gradle |
| the assistant recommended to keep `ValidationException` in `core/domain` and took it back when the author said that the directory is to be deleted | what becomes of a place later was not asked before something was put there | before a thing gets a place, the plan for this place is read |
| the moves of the structure came one by one, with five renamings of the same documents, before the author drew the three directories | the assistant proposed the next small step each time and did not ask how the whole should look at the end | when a structure is changed in several steps, the picture of the end is agreed first |
| thirteen modules declared `core/domain` without importing it, and no check before had named it | the list of the dependencies was compared by eye | the list is made from the imports by a script at every review |
| the author asked whether `api` can be used less, and the answer was found by taking every `api` away and reading what the compiler said | a rule of a handbook was compared with the code and not repeated | how much of a thing is needed is found by removing all of it on a copy |
| a check with Spring Modulith reported forty breaches, and all but one came from the settings of the check itself | the shared part had not been opened to the functions | a surprising number is first looked for in the check and then in the code |
| "does the project work" was answered by the tests and then by starting it against real servers in all five combinations | the tests passed before, but the modules and the names of the jars were new | after a change of the structure the application is started as a user starts it, and its path is walked through |
| forty-three names were changed to the style of Spring and changed back within the hour | a general wish, to follow the known conventions, was taken for the answer to a question about one rule of the author | a recorded rule of the author is given up only by words about this rule; a general wish fills what the rules leave open |
| the common tests of the notes went on creating a user for hours after the foreign key that needed one had gone | the reviews and the rules of ArchUnit look at `src/main` and leave the test fixtures out | when a reason disappears, what it held is looked for in the tests and their dependencies as well |
| the author could not tell what some lines of an answer about the approaches meant; on reading it again, two statements were also wrong: four `if` were called decisions of the domain, and only two are, and the services were said to be tested with Mockito alone | the thoughts were pressed into cells of a table and into formulas such as "the right is a type", with the name of the pattern in place of the explanation | first what is meant, in plain words, then an example from the code, then the name; a line that cannot be said plainly is checked against the code, because it often hides a mistake |
| the author asked the same question about the approaches three times | the assistant named five gaps where the whole list was asked for, and softened the extreme forms with "only for the tests" and "not in every build" | a question that comes again was not answered; the whole is given first, and the extreme form without a reservation, whose price is named beside it |
| the notes said that the service does not save an unchanged text, and the code did; a comparison of the storages with random actions showed it in a minute | the statement was written as a requirement and never compared with the code | a promise of the documentation about behaviour gets a test, or says that it is not met yet |

### What slows the work

Asked by the author on 1 January 2027 and measured:

| What | Time |
|---|---|
| `./gradlew clean build` | 51 s, nearly all of it the tests against the databases |
| the same without `clean`, nothing changed | 2 s |
| compiling everything | 3 s |
| the tests of the pages without a database | 5 s |

Three things cost more than the machine: a check with ArchUnit, Spring Modulith or NullAway needs a copy of the project, a build file and the rules written anew each time; `clean` makes Gradle forget what has not changed; and there were twice as many commits of documentation as of code, because one decision is written in several files. Done on the same day at the word of the author: the tools are in the project; the build runs without `clean`; `gradle.properties` switches on the parallel build, the cache of the results and the cache of the configuration; and the tests of the storages share the application and the server of the DBMS with those of the pages. Measured after it: 0.6 s without a change, 4 s for a clean build of unchanged code, 44 s for everything from the beginning. Still open: a decision is written in full in one place and only linked from the others.

One commit of the day, `cfee48ba`, does not build by itself: a file moved for the next commit went into it. The one after it, `2f73f58a`, does. Before a commit that holds a part of the changes the list of the files is read, and not only its length.

Conclusions of the day:

| What happened | Why | What follows |
|---|---|---|
| the same checks were written on a copy several times before they entered the project | the plan put the tools into later stages, and nobody asked what their absence costs | a check that is used a second time belongs in the project |
| ArchUnit reported three private constructors that nobody had written | the compiler writes them for an enum | a rule is run against the code as it is before it is called a rule |
| the wishes "improve", "follow all conventions" and "make the recommended changes" came within one day | the first two name no step, the third names those recommended last | the last list of recommendations is kept short and exact, so that one word is enough to start it |
| the minimum viable product was finished in one go, about 130 files, while a step should be read in 10 to 15 minutes | the author asked for the whole | the reading comes next, function by function, before anything is added; "Now" in the README of 01 says so |
| two commits of the day do not build by themselves, `cfee48ba` and `1da1d737` | the check and the commit stood in one command, so the commit did not wait for the result | the result of the build is read first, and the commit is a command of its own; the same lesson was written down on 31 December and not kept |
| REST Assured first took the place of the tests of Spring and was then put beside them | "add" was read as "replace" | adding a tool never removes another one; what would be removed is named first |
| `@DataJpaTest` found a deleted record that could still be read, which 454 tests through the services had not shown | they looked at the storage only from outside a transaction | another kind of test finds another kind of mistake; variety is worth more than number |
| five controllers were changed to one form of `orElseThrow` and changed back | the difference between two forms was taken for an inconsistency, and the build was started together with the trial | for a difference between like parts the reason is looked for first; the whole build starts after the trial has passed |
| a test written on that day used `TestRestTemplate`, deprecated in the very version of Spring Boot that the project uses | the class was found in the jar, and that it exists was taken for a recommendation; the compiler does not stop at a deprecation | for a class that is new to the project `@Deprecated` is looked up in the version in use |
| the table of the tests showed that the JSON of a user had no test, and writing it showed five records of the API that did not hide their content in `toString` | the rule had been kept for the types of `core` and for passwords, and not for the records of the API | a list of all modules side by side shows what is missing in one of two like parts |
