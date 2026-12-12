package com.alecdorrington.megalingual.grammar.italian

import com.alecdorrington.megalingual.grammar.{Gender, Number, Spelling}
import com.alecdorrington.megalingual.grammar.romance.{
  Agreement, Determiners as Of, Gendered, Phrase,
}

/**
  * An Italian noun.
  *
  * @param singular
  *   The singular, as `voto`.
  * @param plural
  *   The plural, as `voti`.
  * @param gender
  *   Its gender, `Masculine` or `Feminine`.
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
  )
  extends Gendered:

  override protected def determiners: Of = Determiners

  override def elides: Boolean = Spelling.opensWithVowel(singular)

object Noun:

  /**
    * A noun whose plural Italian writes by its usual rules: `o` and `e` to `i`;
    * `a` to `e`, or `i` if masculine; `ca` and `ga` to `che` and `ghe`; `co`
    * and `go` to `chi` and `ghi`; a word ending in a consonant or an accent
    * unchanged. A word in `co` taking `ci` (`amici`) is written out whole.
    *
    * @param singular
    *   The singular.
    * @param gender
    *   Its gender.
    * @return
    *   The noun.
    */
  def regular(singular: String, gender: Gender): Noun = Noun(
    singular,
    Rules.plural(singular, gender),
    gender,
  )

/** Italian's regular endings. */
private[italian] object Rules:

  /** A plural, by the usual rule. */
  def plural(word: String, gender: Gender): String =
    if word.endsWith("ca") || word.endsWith("ga") then
      Spelling.ending(word, 1, "he")
    else if word.endsWith("co") || word.endsWith("go") then
      Spelling.ending(word, 1, "hi")
    else if word.endsWith("io") then Spelling.ending(word, 1, "")
    else if word.endsWith("a") && gender == Gender.Feminine then
      Spelling.ending(word, 1, "e")
    else if word.endsWith("a") || word.endsWith("o") || word.endsWith("e") then
      Spelling.ending(word, 1, "i")
    else word

/** Italian's determiners. */
object Determiners extends Of:

  /** The beginnings that take `lo`, `gli` and `uno`. */
  private val impure = List("gn", "ps", "pn", "x", "y", "z")

  /** The prepositions that join the definite article, and how they begin. */
  private val joining = Map(
    "di" -> "de",
    "a"  -> "a",
    "da" -> "da",
    "in" -> "ne",
    "su" -> "su",
  )

  override def definite(phrase: Phrase): String =
    agreeing(articles(phrase), phrase)

  override def indefinite(phrase: Phrase): String =
    val masculine = if strong(phrase.word) then "uno" else "un"
    val feminine  = if phrase.elides then "un'" else "una"
    val plural    = contracted("di", phrase).takeWhile(_ != ' ')
    if phrase.number == Number.Plural then s"$plural ${ phrase.word }"
    else
      agreeing(
        Agreement(masculine, feminine, "", ""),
        phrase,
      )

  override def demonstrative(phrase: Phrase): String = agreeing(
    Agreement("questo", "questa", "questi", "queste"),
    phrase,
  )

  override def possessive(phrase: Phrase): String = agreeing(
    Agreement("il suo", "la sua", "i suoi", "le sue"),
    phrase,
  )

  override def contracted(preposition: String, phrase: Phrase): String = joining
    .get(preposition)
    .fold(s"$preposition ${ definite(phrase) }") { start =>
      agreeing(
        articles(phrase).map(joined(start, _)),
        phrase,
      )
    }

  /** The definite articles before a word. */
  private def articles(phrase: Phrase): Agreement =
    val masculine =
      if strong(phrase.word) then "lo" else if phrase.elides then "l'" else "il"
    val feminine = if phrase.elides then "l'" else "la"
    val plural   = if masculine == "il" then "i" else "gli"
    Agreement(masculine, feminine, plural, "le")

  /** A preposition joined to an article, as `del`, `dello`, `nell'`. */
  private def joined(start: String, article: String): String =
    if article == "il" then start + "l"
    else if article == "i" || article == "gli" then start + article
    else start + "l" + article

  /** Whether a masculine word takes `lo`, `gli` and `uno`. */
  private def strong(word: String): Boolean =
    val lower = word.toLowerCase
    impure.exists(lower.startsWith) ||
    (lower.startsWith("s") && lower.lift(1).exists(!Spelling.vowel(_))) ||
    (lower.startsWith("i") && lower.lift(1).exists(Spelling.vowel))
