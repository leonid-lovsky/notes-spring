# Regular expressions

Validation rules such as those of a username were regular expressions in the `@Pattern` constraint of Jakarta Validation. This note explains how to read the expressions of the project, which standards exist and where Java differs from them. The decisions stay in [conventions.md](../conventions.md#java) and the stage `README.md` files.

Since 25 December 2026 the rules are written in plain Java. The expressions that remain are private constants of the values, compared with `String.matches`: the characters and the first letter of a username, the characters of a password and those of the content of a note. The rules about the hyphens use `contains` and `endsWith`. The note stays as a reference and shows the expressions as they were.

## Reading an expression

`@Pattern` compares the whole value with the expression, so an expression describes the value from its first character to its last one.

| Part | Meaning |
|---|---|
| `[a-zA-Z0-9-]` | one character of the list: a Latin letter, a digit or a hyphen |
| `[^-]` | one character that is not a hyphen |
| `.` | any character except a line break |
| `*`, `+` | the previous part any number of times, or at least once |
| `(?!…)` | what follows must not match the group |
| `$` | the end of the value |

The rules of a username read as follows:

| Expression | Meaning |
|---|---|
| `[a-zA-Z0-9-]*` | only Latin letters, digits and hyphens |
| `[a-zA-Z].*` | a Latin letter first, then anything |
| `(?!.*--).*` | anything without two hyphens in a row |
| `(?!.*-$).*` | anything without a hyphen at the end |

An expression that may read nothing, such as `[a-zA-Z0-9-]*`, accepts an empty value: it contains no forbidden character. `@Pattern` and `@Size` also accept `null`, so a required value needs a constraint of its own, such as `@NotBlank`.

## Negative lookahead

`(?!…)` checks what follows without consuming it. In `(?!.*--).*` the group looks from the start of the value for any number of characters followed by `--`; if they are found, the value does not match. The `.*` after the group then takes the whole value; without it the expression would match only an empty value, because the group itself reads no character. "Any number" includes none, so `--bob` is rejected as well. The question mark after the opening bracket starts a special group and does not mean that something may be absent.

The last two rules of a username have the same form, `(?!.*…).*`, which names what the value must not contain, so whoever understands one of them can read the other.

## Line breaks

A dot does not match a line break unless the expression starts with the flag `(?s)`, which is named `DOTALL` in Java. The rules of a username do not need it: a line break cannot be typed into the field of the form, and the rule of the allowed characters rejects it.

## Standards

There is no single standard of regular expressions:

| Standard | Used by | `(?!…)` | `(?s)` |
|---|---|---|---|
| POSIX, basic (BRE) and extended (ERE) | `grep`, `sed`, `awk` | no | no |
| ECMAScript (ECMA-262) | JavaScript, the `pattern` attribute of HTML, JSON Schema | yes | no, a flag of the expression instead |
| XML Schema (W3C) | XML | no | no |
| I-Regexp (RFC 9485) | exchange of expressions between systems | no | no |

Java follows none of them: its expressions resemble those of Perl. The parts of ERE that the project uses, such as `[…]`, `*`, `+`, `?`, `|` and `(…)`, mean the same in Java, while the groups of BRE, written `\(…\)`, do not.

## Limits

A regular expression in the strict sense cannot count without a limit, so it cannot check, for example, that every opened bracket is closed. Two hyphens in a row are not such a case: in ERE the rule is `[^-]*(-[^-]+)*-?`. Java, however, repeats such a group by recursion, and the expression overflows the stack on a value with about a thousand hyphens or more; `(?!.*--).*` has no such limit and is easier to read.
