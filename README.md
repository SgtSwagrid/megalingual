<div align="center">

  <h1>🌐 Megalingual</h1>
  <p>Internationalisation helpers with languages and flags.</p>
  
  <span>
    <a href="https://github.com/SgtSwagrid/megalingual/actions/workflows/build-integrity.yml"><img src="https://github.com/SgtSwagrid/megalingual/actions/workflows/build-integrity.yml/badge.svg" alt="Build status" /></a>
    <a href="https://search.maven.org/artifact/com.alecdorrington/megalingual_3"><img src="https://img.shields.io/maven-central/v/com.alecdorrington/megalingual_3.svg" alt="Maven Central" /></a>
    <a href="https://alecdorrington.com/megalingual"><img src="https://img.shields.io/badge/docs-latest-blue.svg" alt="Documentation" /></a>
  </span>
  
</div>

> [!WARNING]
> Megalingual is still a prototype. Anything could be broken or change between minor versions.

## ⬇️ Installation

There are several components which can be installed separately, but the same version number (e.g. [latest](../../releases/latest)) must be used across all of them.
The following applies for [Scala 3](https://www.scala-lang.org/) projects built with [sbt 2](https://www.scala-sbt.org/).
Add the desired components to your `build.sbt` file:

```scala
// Core (required)
libraryDependencies += "com.alecdorrington" %% "megalingual" % "{version}"

// Laminar language picker component
libraryDependencies += "com.alecdorrington" %% "megalingual-laminar" % "{version}"

// The browser's languages and voices, for Scala.js
libraryDependencies += "com.alecdorrington" %% "megalingual-web" % "{version}"
```

## 🗣️ Usage

_Megalingual_ knows 59 languages and varieties, as a tree (e.g. with British English beneath English), each
with its flag, the direction it's written in (left-to-right vs. right-to-left), its plural rule, and the full matrix of language names.
These are all the languages there are: one an app needs that _Megalingual_ lacks is added here, by a pull request.

```scala
import com.alecdorrington.megalingual.*
import com.alecdorrington.megalingual.Language.*

French.name(in = German)  // "Französisch"
English.title(in = French) // "Anglais", as it begins a menu's item
Polish.plural(22)          // Plural.Few
Language.fromTag("es-MX")  // Some(LatinAmericanSpanish)
Language.region("es-MX")   // Some("MX")
BritishEnglish.region      // Some("GB")

SwissStandardGerman.respell("Straße", German) // "Strasse"
```

A variety that spells its parent's words otherwise says how, as a list of regular-expression
`Substitution`s, which its own varieties take too: German as Switzerland writes it has no `ß`.

An app names the languages it supports in a `Localised`, with what it has in each, such as its
interface's text. A language outside them is read in the nearest one: a variety of it, else its
parent's nearest, else the default. So a reader naming a broader language may get any variety of it the
app has: a browser sending `de-CH`, German (Switzerland), gets Swiss German, the dialects, from an app
with them but not Swiss Standard German. A reader's language is negotiated from
their choice and their browser's preferences, and the picker offers the supported languages, with
their flags and names, varieties beneath the languages they are varieties of, searched by their names
in any language:

```scala
import com.alecdorrington.megalingual.*
import com.alecdorrington.megalingual.Language.*
import com.alecdorrington.megalingual.laminar.*
import com.alecdorrington.megalingual.web.Browser
import com.raquo.laminar.api.L.*

trait Strings:
  def languageLabel: String
  def greeting: String

object BritishStrings extends Strings:
  val languageLabel = "Language"
  val greeting      = "Hello"

object FrenchStrings extends Strings:
  val languageLabel = "Langue"
  val greeting      = "Bonjour"

val strings = Localised(BritishEnglish):
  case BritishEnglish => BritishStrings
  case French         => FrenchStrings

val reading = Var(strings.negotiate(chosen = None, Browser.preferences))

val app = div(
  Written.in(reading.signal),
  LanguagePicker(
    languages = strings.listed,
    chosen = reading.signal,
    choose = reading.writer.contramap: chosen =>
      strings.negotiate(Some(chosen), Browser.preferences),
    in = reading.signal,
    label = reading.signal.map(strings(_).languageLabel),
    ownFirst = true,
  ),
  p(child.text <-- reading.signal.map(strings(_).greeting)),
)
```

`Written.in(language)` marks an element as written in a language (`lang` and `dir`), and
`Intl` sorts and lists names as a language does, and names regions as it does
(`Intl.region("CH", German)` is `"Schweiz"`). The picker's stylesheet goes in the page's head,
so a picker inside a shadow root is unstyled.

### Putting words into phrases

The core's `grammar` package holds what an app needs to put one word into many phrases, so that a
word chosen apart (by a variety, a setting, a user) is written once and inflected where it goes.
`Countable` is a word's form for each plural category (`Countable("task", "tasks").counting(3,
BritishEnglish)` is `"3 tasks"`), however finely the language divides them. Each language
package holds its nouns, adjectives and verbs, every form given or, through `regular`, made by the
language's usual rules, and every irregular form written out whole. What a family of languages
shares, and no other, is in that family's package: `romance` (`Agreement`, `Phrase`) and `nordic`.

```scala
import com.alecdorrington.megalingual.grammar.Gender.Feminine
import com.alecdorrington.megalingual.grammar.Number.Plural
import com.alecdorrington.megalingual.grammar.{english, portuguese}

english.Verb.regular("grade").agent.plural                     // "graders"
val senha = portuguese.Noun.regular("senha", Feminine)
senha.the                                                      // "a senha"
senha.in(Plural).after("de")                                   // "das senhas"
portuguese.Adjective.regular("excluído")(Feminine, Plural)     // "excluídas"
portuguese.Verb.regular("iniciar").followedBy("sessão").imperative.formal // "inicie sessão"
```

| Package | Nouns | Adjectives | Verbs |
| --- | --- | --- | --- |
| `english` | Singular and plural; `a` or `an` | | Base, third person, past, participle, gerund and agent (`grader`) |
| `spanish`, `portuguese`, `french`, `italian`, `catalan` | Gender; definite and indefinite articles, demonstrative, formal possessive, and an article joined to a preposition (`del`, `às`, `aux`, `nelle`, `pels`), as a `Phrase` | Four forms agreeing in gender and number (`Agreement`) | Infinitive, gerund, participle, present tense (`Persons`) and the commands to each way of addressing someone (`Imperatives`) |
| `german` | Gender and the four cases, with every determiner (`der`, `ein`, `kein`, `dieser`, `Ihr`) and the adjectives after it declined | Declined strong, weak or mixed by the determiner before it | Infinitive, present tense, participle and commands, and separable prefixes |
| `dutch` | `de` and `het`; determiners, and adjectives inflected after them | Uninflected and inflected | Infinitive, present tense, participle and command |
| `swedish`, `danish`, `norwegian` | Indefinite and definite, singular and plural, and the indefinite article | Common, neuter and plural | Infinitive, present, past, supine and command |

Every verb's forms can be followed by more words (`followedBy`), for a phrasal verb (`sign in`,
`poner nota`), and every type is a case class, so an irregular word is written out whole or made
regularly and changed with `copy`. The regular rules ask nothing of a word's stress, so a word
whose form depends on it (Spanish `el agua`, a doubling English verb, a French aspirated `h`) says
so explicitly. Languages whose words take many cases, as Polish does, have none of this yet:
`Case` and `Countable` already hold what they will need.

### Saying words aloud

`megalingual-web` holds what the browser knows of its reader's languages (`Browser.preferences`, from
`navigator.languages`, and the regions they name, `Browser.regions`) and its voices, which say text aloud through the Web Speech API, in any effect
with cats-effect's `Async`. The browser's voices read text as it is spelt; none reads IPA.

```scala
import cats.effect.IO
import com.alecdorrington.megalingual.Language.*
import com.alecdorrington.megalingual.web.Speech

val speech = Speech[IO]

speech.voice(German).flatMap:
  case Some(voice) => speech.say("Guten Tag", voice)
  case None        => IO.unit
```

| | Is | Worth knowing |
| --- | --- | --- |
| `voices` | The browser's voices, each with its `language` and whether it is `local` | It waits a moment for Chromium, which lists none until first asked. A worker, as an extension's service worker is, has none. |
| `voice(language)` | The voice that best says the language's words (`Voice.best`) | Of the language's tree, the nearest to the variety it is spoken in (German in German German, `Language.spoken`), then one on the device before one online. None where there is none of its tree. |
| `say(text, voice)` | Says the text, done once it is said | It cuts short whatever the browser was saying. It begins in its first step, so that a program run at once from a click (as `IO`'s `syncStep` runs one) still has the reader's activation, which a browser may need to speak. Cancelled, it stops. An online voice sends the text to the browser's maker. |

## 👁️ See also

- This library was made using [Scala Library Template](https://github.com/SgtSwagrid/scala-library-template).
