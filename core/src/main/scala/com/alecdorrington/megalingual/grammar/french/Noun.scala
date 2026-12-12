package com.alecdorrington.megalingual.grammar.french

import com.alecdorrington.megalingual.grammar.{Gender, Number, Spelling}
import com.alecdorrington.megalingual.grammar.romance.{
  Agreement, Determiners as Of, Gendered, Phrase,
}

/**
  * A French noun.
  *
  * @param singular
  *   The singular, as `note`.
  * @param plural
  *   The plural, as `notes`.
  * @param gender
  *   Its gender, `Masculine` or `Feminine`.
  * @param aspirated
  *   Whether it begins with an aspirated `h`, before which nothing is elided
  *   (`le héros`).
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
    aspirated: Boolean = false,
  )
  extends Gendered:

  override protected def determiners: Of = Determiners

  override def elides: Boolean = !aspirated && super.elides

object Noun:

  /**
    * A noun whose plural French writes by its usual rules: unchanged after `s`,
    * `x` or `z`, `x` after `au` or `eu`, `aux` for `al`, else `s`.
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

/** French's regular endings. */
private[french] object Rules:

  /** A plural, by the usual rule. */
  def plural(word: String): String =
    if "sxz".contains(word.last) then word
    else if word.endsWith("au") || word.endsWith("eu") then word + "x"
    else if word.endsWith("al") then Spelling.ending(word, 2, "aux")
    else word + "s"

/** French's determiners. */
object Determiners extends Of:

  /** The prepositions joining `le` and `les`, and what they make. */
  private val joining = Map("de" -> ("du", "des"), "à" -> ("au", "aux"))

  override def definite(phrase: Phrase): String = agreeing(
    elided(
      Agreement("le", "la", "les", "les"),
      "l'",
      phrase,
    ),
    phrase,
  )

  override def indefinite(phrase: Phrase): String = agreeing(
    Agreement("un", "une", "des", "des"),
    phrase,
  )

  override def demonstrative(phrase: Phrase): String =
    val masculine = if phrase.elides then "cet" else "ce"
    agreeing(
      Agreement(masculine, "cette", "ces", "ces"),
      phrase,
    )

  override def possessive(phrase: Phrase): String = agreeing(
    Agreement("votre", "votre", "vos", "vos"),
    phrase,
  )

  override def contracted(preposition: String, phrase: Phrase): String =
    val article = definite(phrase)
    joining
      .get(preposition)
      .filter(_ => article.startsWith("le ") || article.startsWith("les "))
      .fold(s"$preposition $article") { (singular, plural) =>
        val joined =
          if phrase.number == Number.Singular then singular else plural
        s"$joined ${ phrase.word }"
      }

  /** The articles, the singular's elided before a vowel. */
  private def elided
    (
      forms: Agreement,
      to: String,
      phrase: Phrase,
    )
    : Agreement =
    if phrase.elides then forms.copy(masculine = to, feminine = to) else forms
