# Passwords

An application that signs its users in with a password stores a hash of it, chooses the encoder that computes the hash, and sets the rules that a new password must follow. This note describes the encoders of Spring Security 7.2, the characters of a password and their bytes, the rules of OWASP ASVS and of large systems, as the background of these choices in `01-monolith` and later in `auth-server`. The decisions stay in the `README.md` of the stages.

## The encoder

A `PasswordEncoder` turns a password into a hash with `encode` and checks a typed password against a stored hash with `matches`. `PasswordEncoderFactories.createDelegatingPasswordEncoder()` returns a `DelegatingPasswordEncoder`, which in 7.2.0 hashes with BCrypt and also understands the hashes of `argon2`, `scrypt`, `pbkdf2`, `noop`, `ldap` and the old MD4, MD5, SHA-1 and SHA-256 encoders. It stores the hash with the identifier of its algorithm as a prefix, such as `{bcrypt}$2a$10$...`, and chooses the algorithm for a check by that prefix, so a change of the default algorithm keeps the old hashes valid, and a `UserDetailsPasswordService` can rehash them at the next sign-in.

`DaoAuthenticationProvider` creates this encoder for itself when the application declares no `PasswordEncoder` bean, and Spring Boot auto-configures none; an application that hashes passwords at sign-up declares the bean so that the sign-up and the sign-in use the same encoder. `BCryptPasswordEncoder` has the strength 10 by default; `Argon2PasswordEncoder` and the encoder of scrypt need the library Bouncy Castle.

The algorithm of new hashes is chosen by Spring Security: in the source of 7.2.0 the factory names `bcrypt` as its identifier for encoding, so an upgrade that changes it changes the algorithm of new hashes without a change of the application. Of the sixteen encoders of the factory, eleven are deprecated, and the method suppresses the warnings about them with `@SuppressWarnings("deprecation")`, while the method itself is not deprecated and its caller gets no warning: the classes `LdapShaPasswordEncoder`, `Md4PasswordEncoder`, `MessageDigestPasswordEncoder` (MD5, SHA-1 and SHA-256), `StandardPasswordEncoder` and `NoOpPasswordEncoder`, and the old parameters `Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_5()`, `SCryptPasswordEncoder.defaultsForSpringSecurity_v4_1()` and `Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2()`. They only check old hashes, but each of them also accepts a hash with its prefix that is written past the application, such as `{noop}` and the password itself.

A `DelegatingPasswordEncoder` of the application's own choice is built by its constructor, which in 7.2.0 always takes two arguments: the identifier of the encoder for new hashes and a `Map` from identifiers to the encoders that check stored hashes, such as `new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder()))`. With one algorithm both name the same encoder; a change of the algorithm adds an entry to the map and changes the identifier, while the old entry keeps checking the old hashes. A hash without a prefix, which `BCryptPasswordEncoder` used directly produces, is rejected by a `DelegatingPasswordEncoder` unless `setDefaultPasswordEncoderForMatches` names an encoder for it, so a later change of the algorithm leaves hashes of two formats in the column and needs that setting while such a hash remains.

## Characters and bytes

Three terms describe the characters of a password.

- ASCII is a set of 128 characters: the Latin letters, the digits, the punctuation, the space and control characters, each stored in one byte; 95 of them, from the space U+0020 to the tilde U+007E, are printable.
- Unicode is a list of the characters of every writing system, each with a number, its code point, such as U+0041 for `A`, U+044F for `я` and U+1F600 for `😀`. Its first 128 code points are those of ASCII. Unicode says nothing about bytes.
- UTF-8 is an encoding of Unicode into bytes: a character takes one to four bytes, and a text of ASCII characters is the same bytes in UTF-8 as in ASCII.

| Character | Code point | Bytes in UTF-8 |
|---|---|---|
| `a` | U+0061 | 1 |
| `я` | U+044F | 2 |
| `€` | U+20AC | 3 |
| `😀` | U+1F600 | 4 |

A Java `String` is stored in UTF-16, so `length()` counts units of UTF-16 rather than characters — `"😀".length()` is 2 — while `codePointCount` counts code points and `getBytes(StandardCharsets.UTF_8).length` counts bytes. One visible character may also have several forms in Unicode: `й` is one code point U+0439 or the two code points `и` and the combining breve, which look the same but give different bytes and so different hashes, unless the text is normalized, for example to the form NFC.

BCrypt hashes the bytes of the password in UTF-8 and rejects more than 72 of them; in 7.2.0 its message is `password cannot be more than 72 bytes`. The limit is therefore 72 Latin letters but 36 Cyrillic ones. It rejects them only when it hashes a password, at sign-up; when it checks a password at sign-in, it uses the first 72 bytes and ignores the rest. It also appends a terminating zero byte to the password, which fits into the 72 bytes only for a password of at most 71 bytes. Checked with 7.2.0: a password of 71 characters followed by `x` does not match its hash, but a password of 72 characters followed by `x` or `xyz` does, so a password of exactly 72 bytes is checked with truncation. An exact check, as ASVS 6.2.8 requires, therefore needs a maximum of at most 71 bytes. With ASCII characters only, a character, a code point and a byte are the same, so a limit of length is stated in characters, and no normalization is needed. The limit is therefore right only together with the rule about the characters, as [Limits that lean on another rule](architectural-approaches.md#limits-that-lean-on-another-rule) describes.

## The alphabet of a password

The printable characters of ASCII are a set with standard names: the 95 characters from the space U+0020 to the tilde U+007E, that is the 52 Latin letters, the 10 digits, the 32 special characters `` !"#$%&'()*+,-./:;<=>?@[\]^_`{|}~ `` and the space. POSIX (Issue 8, the class keywords of `LC_CTYPE`) defines `print` as the "printable characters, including the <space>" and `graph` as the "printable characters, not including the <space>"; in the POSIX locale the space "cannot belong to punct or graph, but shall automatically belong to the print class", and no control character belongs to either. The list of password special characters of OWASP is the same 32 characters together with the space, "a selection of punctuation characters that are present on standard US keyboard and frequently used in passwords".

| Set | POSIX class | Java (`java.util.regex`) | Characters |
|---|---|---|---|
| printable | `[:print:]` | `\p{Print}` | 95, the space included |
| graphic | `[:graph:]` | `\p{Graph}` | 94, without the space |
| punctuation | `[:punct:]` | `\p{Punct}` | the 32 special characters |

Java names these classes with `\p{...}` in its table "POSIX character classes (US-ASCII only)", where `\p{Print}` is "A printable character: `[\p{Graph}\x20]`", and only the flag `UNICODE_CHARACTER_CLASS` extends them beyond ASCII, so `\p{Print}` rejects a Cyrillic letter; it does not support the bracket form of POSIX, in which `[[:print:]]` silently means the characters `:`, `p`, `r`, `i`, `n` and `t` (checked with Java 25). The range `[ -~]` expresses the same set in the syntax of POSIX extended regular expressions: checked with Java 25 against every code point of Unicode, `\p{Print}` and `[ -~]` accept the same 95 characters and differ on none. They differ in two other ways. With the flag `UNICODE_CHARACTER_CLASS`, or `(?U)` inside the expression, `\p{Print}` accepts the printable characters of all Unicode, 292 369 more code points, while `[ -~]` stays the same under any flag; `@Pattern` of Jakarta Validation sets no such flag by default. And `[ -~]` works unchanged in POSIX tools such as `grep -E`, in JavaScript and in SQL, while `\p{Print}` is the syntax of Java and Perl.

## OWASP ASVS

The Application Security Verification Standard of OWASP is the common standard for verifying the security of web applications; its latest stable version is 5.0.0 of 30 May 2025, and the project follows it, as recorded in ADR 0001. Its section V6.2 "Password Security" lists the rules of a password, each with a level: L1 for every application and L2 for applications with sensitive data. As read in the chapter `0x15-V6-Authentication.md` of its release `v5.0.0_release`:

| Rule | Level | Requirement |
|---|---|---|
| 6.2.1 | L1 | at least 8 characters, "although a minimum of 15 characters is strongly recommended" |
| 6.2.2 | L1 | the user can change the password |
| 6.2.3 | L1 | a change requires the current and the new password |
| 6.2.4 | L1 | a new password is checked against at least the top 3000 common passwords that match the policy of the application |
| 6.2.5 | L1 | "passwords of any composition can be used, without rules limiting the type of characters permitted"; no minimum number of capital or small letters, digits or special characters |
| 6.2.6 | L1 | the field is of the type `password`, and the user may view the password |
| 6.2.7 | L1 | paste, the password helpers of the browser and external password managers are permitted |
| 6.2.8 | L1 | the password is verified exactly as received, without truncation or a change of case |
| 6.2.9 | L2 | passwords of at least 64 characters are permitted |
| 6.2.10 | L2 | no periodic change of the password is required |
| 6.2.11 | L2 | a documented list of words of the context of the application prevents easy passwords |
| 6.2.12 | L2 | a new password is checked against a set of breached passwords |

The word Unicode does not occur in the English text of ASVS 5.0.0, and the space and the set of characters are not mentioned apart from 6.2.5. Its first sentence, "without rules limiting the type of characters permitted", can be read broadly, as any character, Unicode included, or narrowly, as the classes of characters — capital and small letters, digits, special characters — that its second sentence names; the text settles neither reading. A maximum length agrees with 6.2.8 when a longer password is rejected with a message rather than cut and the hash checks every byte up to that maximum.

## Spring Security

Spring Security has no rules of a password, neither of its length nor of its characters; they are constraints of Jakarta Validation, composed into one annotation of the domain as the rules of the username are. For breached passwords it has the interface `CompromisedPasswordChecker` and its implementation `HaveIBeenPwnedRestApiPasswordChecker`, which asks the service Have I Been Pwned whether a password has leaked (7.2.0), and `DaoAuthenticationProvider` accepts such a checker for the sign-in.

## The guidelines of OWASP

The Cheat Sheet Series of OWASP gives practical guidance next to ASVS.

- The Password Storage Cheat Sheet puts Argon2id first, "with a minimum configuration of 19 MiB of memory, an iteration count of 2, and 1 degree of parallelism", then scrypt, and says that bcrypt "should only be used for password storage in legacy systems where Argon2 and scrypt are not available", with a work factor of at least 10 and a password limit of 72 bytes, "or less if the bcrypt implementation in use has smaller limits". It warns against pre-hashing a long password for bcrypt because of null bytes and password shucking, unless the hash is an HMAC with a secret pepper encoded in base64.
- The Authentication Cheat Sheet says that the maximum length "should be at least 64 characters to allow passphrases", that passwords are never silently truncated, and that a password shorter than 15 characters is weak while no second factor is enabled, shorter than 8 characters with one.
- Appendix C of ASVS 5.0.0 approves bcrypt with "cost ≥ 10" and Argon2id with, for two iterations, "m ≥ 19456 (19 MiB)". The defaults of `Argon2PasswordEncoder` of Spring Security 7.2.0 are two iterations with 16 384 KiB, 16 MiB, below that minimum, so a move to Argon2id sets its parameters explicitly.

## The rules of large systems

The rules that large systems publish, as found on their pages:

| System | Minimum length | Composition |
|---|---|---|
| Google | not stated for an account, at least 12 advised; between 8 and 100 as set by an administrator of Google Workspace | no rules of composition; ASCII only, without accented characters; no space at the start or the end |
| Microsoft Entra ID | 8, at most 256 | three of the four categories capital letters, small letters, numbers and symbols; ASCII letters, digits, symbols and the blank space, no Unicode |
| Apple | 8 | letters and numbers, no three identical characters in a row, not a common password |
| GitHub | 15 of any characters, or 8 with a number and a lowercase letter | — |
| X | 10 advised, not enforced | — |
| Facebook | not stated | — |
| Linux with `pam_pwquality` | 8 by default, never below 6 | none by default |

Apart from Microsoft and Google, these pages state neither a maximum length nor whether a space is accepted. Google accepts "ASCII-standard characters only" and no password that "Starts or ends with a blank space"; Microsoft Entra ID allows the blank space and rejects "Unicode characters", but requires three of four categories of characters, a rule of composition that ASVS 6.2.5 excludes.

## Sources

- [OWASP ASVS 5.0, V6 Authentication](https://github.com/OWASP/ASVS/blob/v5.0.0_release/5.0/en/0x15-V6-Authentication.md), OWASP
- [PasswordEncoderFactories](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/crypto/factory/PasswordEncoderFactories.html), Spring Security 7.2.0 API
- [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html), Spring Security reference
- [Create a strong password & a more secure account](https://support.google.com/accounts/answer/32040), Google Account Help
- [Combined password policy and check for weak passwords](https://learn.microsoft.com/en-us/entra/identity/authentication/concept-password-ban-bad-combined-policy), Microsoft Entra ID
- [Enforce and monitor password requirements for users](https://support.google.com/a/answer/139399), Google Workspace Admin Help
- [Apple Account security](https://support.apple.com/en-ca/guide/security/apple-account-security-secbd5822138/web), Apple Platform Security
- [Creating a strong password](https://docs.github.com/en/enterprise-cloud@latest/authentication/keeping-your-account-and-data-secure/creating-a-strong-password), GitHub Docs
- [About account security](https://help.x.com/en/safety-and-security/account-security-tips), X Help Center
- [Make a strong Facebook password](https://www.messenger.com/help/124904560921566), Meta
- [pwquality.conf(5)](https://man.archlinux.org/man/pwquality.conf.5.en), libpwquality
- [Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html) and [Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html), OWASP
- [OWASP ASVS 5.0, Appendix C: Cryptography](https://github.com/OWASP/ASVS/blob/v5.0.0_release/5.0/en/0x92-Appendix-C_Cryptography.md), OWASP
- [Locale](https://pubs.opengroup.org/onlinepubs/9799919799/basedefs/V1_chap07.html) and [Regular Expressions](https://pubs.opengroup.org/onlinepubs/9799919799/basedefs/V1_chap09.html), The Open Group Base Specifications Issue 8 (POSIX)
- [Pattern](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/regex/Pattern.html), Java SE 25 API
- [Password special characters](https://community.owasp.org/password-special-characters), OWASP
