package com.alecdorrington.megalingual.grammar.spanish

import com.alecdorrington.megalingual.grammar.{Gender, Number, Spelling}
import com.alecdorrington.megalingual.grammar.romance.{
  Agreement, Determiners as Of, Gendered, Phrase,
}

/**
  * A Spanish noun.
  *
  * @param singular
  *   The singular, as `nota`.
  * @param plural
  *   The plural, as `notas`.
  * @param gender
  *   Its gender, `Masculine` or `Feminine`.
  * @param stressedA
  *   Whether it is feminine and begins with a stressed `a`, as `agua`, which
  *   takes `el` and `un` in the singular.
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
    stressedA: Boolean = false,
  )
  extends Gendered:

  override protected def determiners: Of = Determiners

  override def elides: Boolean = stressedA

object Noun:

  /**
    * A noun whose plural Spanish writes by its usual rule: `s` after a vowel,
    * `ces` for a final `z`, else `es`, dropping the accent of a last syllable
    * (`canciones`).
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

/** Spanish's regular endings. */
private[spanish] object Rules:

  /** Accented vowels and their plain forms. */
  private val accents = Map(
    'á' -> 'a',
    'é' -> 'e',
    'í' -> 'i',
    'ó' -> 'o',
    'ú' -> 'u',
  )

  /** A plural, by the usual rule. */
  def plural(word: String): String =
    if word.lastOption.exists(Spelling.vowel) then word + "s"
    else if word.endsWith("z") then Spelling.ending(word, 1, "ces")
    else unaccented(word) + "es"

  /** A word ending in a consonant with its last syllable's accent dropped. */
  def unaccented(word: String): String =
    val at = word.length - 2
    if at >= 0 && accents.contains(word(at)) then
      word.updated(at, accents(word(at)))
    else word

/** Spanish's determiners. */
object Determiners extends Of:

  override def definite(phrase: Phrase): String =
    if feminineA(phrase) then s"el ${ phrase.word }"
    else
      agreeing(
        Agreement("el", "la", "los", "las"),
        phrase,
      )

  override def indefinite(phrase: Phrase): String =
    if feminineA(phrase) then s"un ${ phrase.word }"
    else
      agreeing(
        Agreement("un", "una", "unos", "unas"),
        phrase,
      )

  override def demonstrative(phrase: Phrase): String = agreeing(
    Agreement("este", "esta", "estos", "estas"),
    phrase,
  )

  override def possessive(phrase: Phrase): String = agreeing(
    Agreement("su", "su", "sus", "sus"),
    phrase,
  )

  override def contracted(preposition: String, phrase: Phrase): String =
    val article = definite(phrase)
    if article.startsWith("el ") && Set("a", "de")(preposition) then
      s"${ preposition }l ${ article.drop(3) }"
    else s"$preposition $article"

  /** Whether a feminine singular takes the masculine's article. */
  private def feminineA(phrase: Phrase): Boolean = phrase.elides &&
    phrase.number == Number.Singular
