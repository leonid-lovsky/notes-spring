# Passwords

An application that signs its users in with a password stores a hash of it, chooses the encoder that computes the hash, and sets the rules that a new password must follow. This note describes the encoders of Spring Security 7.2, the characters of a password and their bytes, and the rules of large systems, as the background of these choices in `01-monolith` and later in `auth-server`. The decisions stay in the `README.md` of the stages.

## The encoder

A `PasswordEncoder` turns a password into a hash with `encode` and checks a typed password against a stored hash with `matches`. `PasswordEncoderFactories.createDelegatingPasswordEncoder()` returns a `DelegatingPasswordEncoder`, which in 7.2.0 hashes with BCrypt and also understands the hashes of `argon2`, `scrypt`, `pbkdf2`, `noop`, `ldap` and the old MD4, MD5, SHA-1 and SHA-256 encoders. It stores the hash with the identifier of its algorithm as a prefix, such as `{bcrypt}$2a$10$...`, and chooses the algorithm for a check by that prefix, so a change of the default algorithm keeps the old hashes valid, and a `UserDetailsPasswordService` can rehash them at the next sign-in.

`DaoAuthenticationProvider` creates this encoder for itself when the application declares no `PasswordEncoder` bean, and Spring Boot auto-configures none; an application that hashes passwords at sign-up declares the bean so that the sign-up and the sign-in use the same encoder. `BCryptPasswordEncoder` has the strength 10 by default; `Argon2PasswordEncoder` and the encoder of scrypt need the library Bouncy Castle.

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

BCrypt hashes the bytes of the password in UTF-8 and rejects more than 72 of them; in 7.2.0 its message is `password cannot be more than 72 bytes`. The limit is therefore 72 Latin letters but 36 Cyrillic ones. With ASCII characters only, a character, a code point and a byte are the same, so a limit of length is stated in characters, and no normalization is needed.

## The rules of large systems

The rules that large systems publish, as found on their pages:

| System | Minimum length | Composition |
|---|---|---|
| Google | 8 | no rules of composition; an administrator of Google Workspace sets the length between 8 and 100 |
| Apple | 8 | letters and numbers, no three identical characters in a row, not a common password |
| GitHub | 15 of any characters, or 8 with a number and a lowercase letter | — |
| X | 10 advised, not enforced | — |
| Facebook | not stated | — |
| Linux with `pam_pwquality` | 8 by default, never below 6 | none by default |

None of these pages states a maximum length or whether a space is accepted. On the characters, Microsoft accounts do not accept Unicode in passwords, and a study of 2012 found Google rejecting characters outside ASCII. Limiting a password to printable ASCII avoids the questions of bytes, keyboard layouts and normalization described above.

## Sources

- [PasswordEncoderFactories](https://docs.spring.io/spring-security/reference/api/java/org/springframework/security/crypto/factory/PasswordEncoderFactories.html), Spring Security 7.2.0 API
- [Password Storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html), Spring Security reference
- [Enforce and monitor password requirements for users](https://support.google.com/a/answer/139399), Google Workspace Admin Help
- [Apple Account security](https://support.apple.com/en-ca/guide/security/apple-account-security-secbd5822138/web), Apple Platform Security
- [Creating a strong password](https://docs.github.com/en/enterprise-cloud@latest/authentication/keeping-your-account-and-data-secure/creating-a-strong-password), GitHub Docs
- [About account security](https://help.x.com/en/safety-and-security/account-security-tips), X Help Center
- [Make a strong Facebook password](https://www.messenger.com/help/124904560921566), Meta
- [pwquality.conf(5)](https://man.archlinux.org/man/pwquality.conf.5.en), libpwquality
- [Allow any UTF-8 characters in Microsoft account passwords](https://techcommunity.microsoft.com/discussions/identityauth/allow-any-utf8-characters-in-microsoft-account-passwords/3045484), Microsoft Tech Community
- [Character encoding issues for web passwords](https://jbonneau.com/doc/BX12-W2SP-passwords_character_encoding-slides.pdf), Bonneau and Xu, W2SP 2012
