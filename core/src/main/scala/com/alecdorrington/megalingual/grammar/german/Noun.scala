package com.alecdorrington.megalingual.grammar.german

import com.alecdorrington.megalingual.grammar.{Case, Countable, Gender, Number}

/**
  * A German noun.
  *
  * @param singular
  *   The nominative singular, as `Note`.
  * @param plural
  *   The nominative plural, as `Noten`.
  * @param gender
  *   Its gender, `Masculine`, `Feminine` or `Neuter`.
  * @param weak
  *   Whether it is a weak masculine, taking `en` in every case but the
  *   nominative singular, as `Student` (`des Studenten`).
  * @param genitive
  *   Its genitive singular, where its gender and weakness do not say it.
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
    weak: Boolean = false,
    genitive: Option[String] = None,
  ):

  /**
    * The noun in a case and a number.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @return
    *   The noun so declined.
    */
  def apply(grammaticalCase: Case, number: Number): String = number match
    case Number.Plural   => pluralIn(grammaticalCase)
    case Number.Singular => singularIn(grammaticalCase)

  /**
    * The noun after its definite article, and any adjectives, as `dem neuen
    * Lehrer`.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The article, the adjectives and the noun.
    */
  def the
    (
      grammaticalCase: Case,
      number: Number,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Definite,
    grammaticalCase,
    number,
    adjectives,
  )

  /**
    * The singular after its indefinite article, and any adjectives, as `einen
    * neuen Lehrer`.
    *
    * @param grammaticalCase
    *   The case.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The article, the adjectives and the noun.
    */
  def a
    (
      grammaticalCase: Case,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Indefinite,
    grammaticalCase,
    Number.Singular,
    adjectives,
  )

  /**
    * The noun after `kein`, and any adjectives, as `keine Noten`.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The determiner, the adjectives and the noun.
    */
  def no
    (
      grammaticalCase: Case,
      number: Number,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Negative,
    grammaticalCase,
    number,
    adjectives,
  )

  /**
    * The noun after `dieser`, and any adjectives, as `diese Noten`.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The determiner, the adjectives and the noun.
    */
  def demonstrative
    (
      grammaticalCase: Case,
      number: Number,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Demonstrative,
    grammaticalCase,
    number,
    adjectives,
  )

  /**
    * The noun after `Ihr`, the possessive of someone addressed as `Sie`, and
    * any adjectives, as `Ihre Noten`.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The possessive, the adjectives and the noun.
    */
  def your
    (
      grammaticalCase: Case,
      number: Number,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Formal,
    grammaticalCase,
    number,
    adjectives,
  )

  /**
    * The noun with no determiner, and any adjectives declined strong, as
    * `neue Noten`.
    *
    * @param grammaticalCase
    *   The case.
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The adjectives and the noun.
    */
  def bare
    (
      grammaticalCase: Case,
      number: Number,
      adjectives: Adjective*,
    )
    : String = phrase(
    Article.Bare,
    grammaticalCase,
    number,
    adjectives,
  )

  /**
    * The noun's forms by plural category, in the nominative.
    *
    * @return
    *   Its singular for one, else its plural.
    */
  def countable: Countable = Countable(singular, plural)

  /** The noun after a determiner and adjectives. */
  private def phrase
    (
      article: Article,
      grammaticalCase: Case,
      number: Number,
      adjectives: Seq[Adjective],
    )
    : String =
    val words =
      article(grammaticalCase, gender, number).toList ++ adjectives.map(_(
        article.declension,
        grammaticalCase,
        gender,
        number,
      )) :+ apply(grammaticalCase, number)
    words.mkString(" ")

  /** The singular in a case. */
  private def singularIn(grammaticalCase: Case): String = grammaticalCase match
    case Case.Genitive   => genitive.getOrElse(genitiveSingular)
    case Case.Nominative => singular
    case _               => if weak then weakForm else singular

  /** The genitive singular its gender and weakness give. */
  private def genitiveSingular: String =
    if weak then weakForm
    else if gender == Gender.Feminine then singular
    else if Noun.sibilant(singular) || Noun.syllables(singular) == 1 then
      singular + "es"
    else singular + "s"

  /** The weak masculine's form outside the nominative singular. */
  private def weakForm: String =
    if singular.endsWith("e") then singular + "n" else singular + "en"

  /** The plural in a case: the dative adds `n` unless it ends in `n` or `s`. */
  private def pluralIn(grammaticalCase: Case): String =
    if grammaticalCase == Case.Dative && !plural.endsWith("n") &&
      !plural.endsWith("s")
    then plural + "n"
    else plural

object Noun:

  /** Whether a genitive in `es` is written, after a sibilant. */
  private[german] def sibilant(word: String): Boolean =
    List("s", "ß", "x", "z", "sch").exists(word.endsWith)

  /** The number of syllables, by its runs of vowels. */
  private[german] def syllables(word: String): Int = "[aeiouäöüy]+"
    .r
    .findAllIn(word.toLowerCase)
    .length
