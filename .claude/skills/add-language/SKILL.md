---
name: add-language
description: Add a language to Megalingual (or revise one's names, flag or plural rule). Use when asked to add a language or a variety, or to fix how one is named.
---

# Add a language to Megalingual

A language is an `object` in a file of its own, `core/src/main/scala/com/alecdorrington/megalingual/languages/<Name>.scala`
(package `com.alecdorrington.megalingual.languages`), and everything the library knows of it is written there by
hand: its code, direction, flag, plural rule and the names it gives languages. Nothing is generated from CLDR or
anything else; write the data yourself, checking it against CLDR where that helps. Then:

1. **Its file.** Copy the shape of a language like it (`Polish.scala` for a root, `BritishEnglish.scala` for a
   variety), with its Scaladoc where something about it needs saying.
   - A language that is no variety of another extends `Language.Root("<code>", <Direction>)`; a variety extends
     `Language.Variety("<code>", of = <Parent>)`, and takes its parent's direction, plural rule and names unless it
     overrides them. The code is its BCP 47 tag, as specific as tells it from the others.
   - Its flag, `override lazy val flag: Flag`, drawn with `Flag`'s shapes: `Flag.bands(...)` for stripes, otherwise
     `Flag.drawn(...)`, a few SVG shapes on a canvas 60 units wide by 40 high, as a Scala string, with `Flag.star`
     and `Flag.canton` where they help. A flag another language has already drawn is taken from it (`Hindi.flag`).
   - Its plural rule, `override def plurals: Plural.Rule` (a root's, or a variety's that differs from its parent's):
     CLDR's cardinal rule for whole numbers, one of `Plural`'s shared rules (`Plural.oneOrOther`) where one fits,
     else its own, `n => ...`, of counts never negative.
   - If browsers name it by tags that would otherwise reach another language, or none (`es-MX` for `es-419`, `no`
     for `nb`), list them in `override def claims`.
   - A variety that spells its parent's words otherwise, as German of Switzerland writes `ß` as `ss`, says how in
     `override def substitutions: List[Substitution]`; its own varieties take them, so they go on the broadest
     variety that spells so.
   - A second variety of a language turns it into one with varieties: add a file for each beneath it (`en-GB` and
     `en-US` beneath `en`), give the parent `Flag.tile(code)`, and list first among its children the variety a reader
     naming only the language should get. Codes may change: nothing keeps old ones readable.
   - A missing language is read in its siblings before its parent's, so where its readers read one sibling best, as
     Cantonese's read Taiwan's traditional Chinese, the two share a parent of their own (`zh-Hant` above `zh-TW` and
     `zh-HK`, `de-CH` above Swiss Standard German and Swiss German), which is then a language with varieties like
     any other.
2. **List it.** Add it to the aliases in `Language`'s companion (`val <Name>: Language = languages.<Name>`, in
   `Language.scala`) and to `Language.all` below them, both in alphabetical order of its English name, with a variety
   after its parent (and after the parent's other varieties).
3. **Its name in every language.** Add a case to the `names` of every root, in the same place as in
   `Language.all`, and to a variety's only where it names the language otherwise than its parent. Each name is
   the one a native writer of that language uses, as it reads mid-sentence (lower case in French, "anglais");
   `Language.title` capitalises it for menus. Within one language no two languages may share a name, so a parent and
   its varieties all differ.
4. **Every language's name in it.** A root's `names` names every language, itself too, in `Language.all`'s
   order, as `override def names: PartialFunction[Language, String]` of `case <Language> => "<name>"`. A variety's
   names only those it names otherwise than its parent, as `EuropeanPortuguese.scala` does, or none at all.
5. **Check.** Run `sbt "scalafmtRepo; testFull"`, with `WERROR=1` set as CI has it. The tests check that every
   language names every other in its `names` (or its parent's), that no name repeats within a language, that no
   variety repeats its parent's name, that codes are distinct and each finds its language, that each parent is
   listed before its varieties, and that every language has a plural category for every count. Add a row for the
   new language to `PluralSuite`'s table, in `Language.all`'s order, even if it shares a rule with another (with the
   rule's counts, if the rule is new): the table names every language, each with its rule, and must equal
   `Language.all`.

Apps using Megalingual need no change: they name the languages they support in a `Localised`, never all of them, and
pickers offer what the app lists. Megalingual's languages are all there are: an app needing one it lacks gets it
added here, as only Megalingual can make a `Language.Root` or `Language.Variety`.
