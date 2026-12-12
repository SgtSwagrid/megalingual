package com.alecdorrington.megalingual.grammar.dutch

import com.alecdorrington.megalingual.grammar.{Countable, Gender, Number}

/**
  * A Dutch noun.
  *
  * @param singular
  *   The singular, as `cijfer`.
  * @param plural
  *   The plural, as `cijfers`.
  * @param gender
  *   `Common` for a `de` word, `Neuter` for a `het` word.
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
  ):

  /**
    * The noun in a number.
    *
    * @param number
    *   The number.
    * @return
    *   The singular or the plural.
    */
  def apply(number: Number): String = number match
    case Number.Singular => singular
    case Number.Plural   => plural

  /**
    * The noun after its definite article and any adjectives, as `het nieuwe
    * cijfer`.
    *
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The article, the adjectives and the noun.
    */
  def the(number: Number, adjectives: Adjective*): String = phrase(
    definite(number),
    number,
    adjectives,
    inflected = true,
  )

  /**
    * The singular after `een` and any adjectives, as `een nieuw cijfer`.
    *
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The article, the adjectives and the noun.
    */
  def a(adjectives: Adjective*): String = phrase(
    Some("een"),
    Number.Singular,
    adjectives,
    inflected = !neuter,
  )

  /**
    * The noun after the demonstrative for what is near, as `dit cijfer` or
    * `deze cijfers`.
    *
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The demonstrative, the adjectives and the noun.
    */
  def demonstrative(number: Number, adjectives: Adjective*): String =
    val word = if neuter && number == Number.Singular then "dit" else "deze"
    phrase(
      Some(word),
      number,
      adjectives,
      inflected = true,
    )

  /**
    * The noun after `uw`, the possessive of someone addressed as `u`.
    *
    * @param number
    *   The number.
    * @param adjectives
    *   The adjectives before it.
    * @return
    *   The possessive, the adjectives and the noun.
    */
  def your(number: Number, adjectives: Adjective*): String = phrase(
    Some("uw"),
    number,
    adjectives,
    inflected = true,
  )

  /**
    * The noun's forms by plural category.
    *
    * @return
    *   Its singular for one, else its plural.
    */
  def countable: Countable = Countable(singular, plural)

  /** Whether it is a `het` word. */
  private def neuter: Boolean = gender == Gender.Neuter

  /** The definite article. */
  private def definite(number: Number): Option[String] =
    Some(if neuter && number == Number.Singular then "het" else "de")

  /**
    * The noun after a determiner and adjectives, inflected unless before a
    * `het` word's singular after `een` or nothing.
    */
  private def phrase
    (
      determiner: Option[String],
      number: Number,
      adjectives: Seq[Adjective],
      inflected: Boolean,
    )
    : String =
    val forms = adjectives.map(adjective =>
      if inflected || number == Number.Plural then adjective.inflected
      else adjective.base,
    )
    (determiner.toList ++ forms :+ apply(number)).mkString(" ")

object Noun:

  /** The endings after which the plural takes `s`. */
  private val withS = List("el", "em", "en", "er", "je", "e")

  /**
    * A noun whose plural Dutch writes by its usual rules: `s` after an
    * unstressed `el`, `em`, `en`, `er` or `e`, or after `je`; `'s` after
    * another vowel (`auto's`); else `en`, its stem spelt as written. A plural
    * in `en` that changes its spelling (`boeken`, `bomen`, `lessen`) is written
    * out whole.
    *
    * @param singular
    *   The singular.
    * @param gender
    *   `Common` or `Neuter`.
    * @return
    *   The noun.
    */
  def regular(singular: String, gender: Gender): Noun =
    Noun(singular, plural(singular), gender)

  /** A plural, by the usual rule. */
  private def plural(singular: String): String =
    if withS.exists(singular.endsWith) then singular + "s"
    else if "aiouy".contains(singular.last) then singular + "'s"
    else singular + "en"
