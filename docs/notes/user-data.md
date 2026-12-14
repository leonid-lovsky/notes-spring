# Data of a user

A user of `01-monolith` has only a username and a password. This note collects what has to be weighed before other data are added, such as a name, an email, a phone number or a text about the user: what each value is for, who sees it and where it is kept. Nothing in it is decided and none of these data is a requirement yet; the fields are examples.

State on 13 December 2026: the topic needs a discussion. 01 does not depend on it.

## Three questions for each value

One value may serve both to sign in and to be shown to others, so the data do not simply divide into those of sign-in and those of a profile. Three independent questions are answered for each value: whether it may be used to sign in, whether it has to be confirmed, and who sees it. A proposal:

| Value | May serve to sign in | Has to be confirmed | Visible by default |
|---|---|---|---|
| username | yes | no | to those who share a note with the user |
| email | yes | yes | to nobody |
| phone number | yes | yes | to nobody |
| name | no | no | as the user chooses |
| about | no | no | as the user chooses |

A single field for the name is preferred to a first and a last name, because not every culture divides names this way.

## Protection

- An email or a phone number that is not confirmed serves neither to sign in nor to restore a password; otherwise a person could occupy the address of another one or lose access through a typing mistake.
- An identifier that is public does not open an account by itself, because the password and the second factor protect it, but it helps phishing, spam and password guessing. Email and phone number are therefore closed by default.
- The service checks who may see a value, as it does with the access to a note, so a closed value is absent from the answer of every interface rather than hidden by a page.
- Sign-in, the recovery of a password and a search do not reveal whether an email or a phone number is registered.

## A value for sign-in and a public contact

The first question to decide, because the others depend on it: whether the very value that is used for sign-in may be shown to others.

1. A public contact is a field of its own, and the value for sign-in is never shown. Recommended: a mistake in the visibility cannot reveal the data of sign-in, each value changes without the other, and nothing has to be divided when sign-in moves to an identity provider. The price is that a value is sometimes typed twice, and that the contact is confirmed separately or shown as not confirmed.
2. One value with a setting of its visibility. It is typed once and already confirmed, but the protection rests on one setting, and from 42 the provider keeps the value while the application keeps its visibility.

A linked external account is divided in the same way: one serves to sign in and is not shown, another is only a confirmed reference in the profile, such as the ORCID iD in GitHub, as described in [identity-providers.md](identity-providers.md).

The username is the exception: it serves to sign in and is seen by others, because access to a note is given by it.

## Where the data are kept

1. An entity of its own that refers to the user, as a note refers to its owner. Recommended: `User` stays the data of sign-in and does not change with every new field, at the price of one more table and query.
2. Columns of `user`: simpler for one or two fields, but they mix with the data of sign-in and are divided when sign-in moves.
3. The identity provider, which gives them as claims of OpenID Connect such as `name` and `picture`: there is no provider before 42, and the application would depend on the fields that the provider supports.

Such data are an ordinary resource: they may be read and changed on a page and through the API with a token, while the username and the password change only on a page. The entity can be added later without a change of sign-in or of the notes, so it is not created in advance.

## The name of another user

When a note is shared, the owner names the person who gets access, and that person sees whose note it is. The username is enough for both: it is unique, while several people may have the same name, and anyone can write the name of another person as their own. A name could therefore only complement the username and never replace it. In an answer of the API the owner of a note would be the UUID and the username, without the other data of the user.

A token tells only about the user who has signed in, while sharing needs the names of other users. After sign-in moves to an identity provider in 42 and 46, the subject identifier alone is therefore not enough for the application: it also needs a copy of the username to show it and to find a user by it, updated for example when the user signs in. How the copy is kept is decided with 42.

## When the data could come

- An email not before the application can send one (16), and a phone number together with its confirmation (44).
- A name and a text about the user do not depend on other stages.
- The choice of visibility comes with the first value that can be opened to others.
