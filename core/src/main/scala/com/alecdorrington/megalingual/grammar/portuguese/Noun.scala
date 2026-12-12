package com.alecdorrington.megalingual.grammar.portuguese

import com.alecdorrington.megalingual.grammar.{Gender, Spelling}
import com.alecdorrington.megalingual.grammar.romance.{
  Agreement, Determiners as Of, Gendered, Phrase,
}

/**
  * A Portuguese noun.
  *
  * @param singular
  *   The singular, as `redação`.
  * @param plural
  *   The plural, as `redações`.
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

object Noun:

  /**
    * A noun whose plural Portuguese writes by its usual rules: `s` after a
    * vowel, `ões` for `ão`, `ns` for `m`, `is` for `l` (`papéis`, `anuais`),
    * `eses` for `ês`, else `es`. Many words in `ão` take `ãos` or `ães`
    * instead, and are written out whole.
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
    Rules.plural(singular),
    gender,
  )

/** Portuguese's regular endings. */
private[portuguese] object Rules:

  /** Endings and what the plural writes for them, the longest first. */
  private val endings = List(
    "ão" -> "ões",
    "ês" -> "eses",
    "al" -> "ais",
    "el" -> "éis",
    "ol" -> "óis",
    "ul" -> "uis",
    "il" -> "is",
    "m"  -> "ns",
  )

  /** A plural, by the usual rule. */
  def plural(word: String): String = endings
    .find((end, _) => word.endsWith(end))
    .fold(
      if word.lastOption.exists(Spelling.vowel) then word + "s" else word + "es",
    )((end, to) => Spelling.ending(word, end.length, to))

/** Portuguese's determiners. */
object Determiners extends Of:

  /** Each preposition that joins the definite article, and how it begins. */
  private val joining = Map(
    "de"  -> "d",
    "em"  -> "n",
    "por" -> "pel",
    "a"   -> "a",
  )

  override def definite(phrase: Phrase): String =
    agreeing(Agreement("o", "a", "os", "as"), phrase)

  override def indefinite(phrase: Phrase): String = agreeing(
    Agreement("um", "uma", "uns", "umas"),
    phrase,
  )

  override def demonstrative(phrase: Phrase): String = agreeing(
    Agreement("este", "esta", "estes", "estas"),
    phrase,
  )

  override def possessive(phrase: Phrase): String = agreeing(
    Agreement("seu", "sua", "seus", "suas"),
    phrase,
  )

  override def contracted(preposition: String, phrase: Phrase): String = joining
    .get(preposition)
    .fold(s"$preposition ${ definite(phrase) }")(start =>
      agreeing(article(start), phrase),
    )

  /** The definite article joined to a preposition beginning so. */
  private def article(start: String): Agreement =
    if start == "a" then Agreement("ao", "à", "aos", "às")
    else if start == "pel" then Agreement("pelo", "pela", "pelos", "pelas")
    else Agreement("o", "a", "os", "as").map(start + _)
