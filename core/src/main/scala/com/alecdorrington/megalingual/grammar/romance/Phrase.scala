package com.alecdorrington.megalingual.grammar.romance

import com.alecdorrington.megalingual.grammar.{
  Countable, Gender, Number, Spelling,
}

/**
  * A noun in one number, which its language's determiners go before.
  *
  * @param word
  *   The noun in that number.
  * @param gender
  *   The noun's gender.
  * @param number
  *   The number.
  * @param elides
  *   Whether its articles take their elided form before it, as French writes
  *   `l'heure` and Spanish `el agua`.
  * @param determiners
  *   Its language's determiners.
  */
final case class Phrase
  (
    word: String,
    gender: Gender,
    number: Number,
    elides: Boolean,
    determiners: Determiners,
  ):

  /**
    * The noun after its definite article, as `los comentarios` or `l'heure`.
    *
    * @return
    *   The article and the noun.
    */
  def the: String = determiners.definite(this)

  /**
    * The noun after its indefinite article, as `una nota` or `des notes`.
    *
    * @return
    *   The article and the noun.
    */
  def a: String = determiners.indefinite(this)

  /**
    * The noun after the demonstrative for what is near, as `estos comentarios`.
    *
    * @return
    *   The demonstrative and the noun.
    */
  def demonstrative: String = determiners.demonstrative(this)

  /**
    * The noun after the possessive of someone addressed formally, as `sus
    * comentarios` (`usted`) or `vos notes` (`vous`).
    *
    * @return
    *   The possessive and the noun.
    */
  def your: String = determiners.possessive(this)

  /**
    * The noun after a preposition and its definite article, joined as the
    * language joins them, as `del baremo` or `aux élèves`.
    *
    * @param preposition
    *   The preposition.
    * @return
    *   The preposition, the article and the noun.
    */
  def after(preposition: String): String =
    determiners.contracted(preposition, this)

  override def toString: String = word

/** A language's determiners, each written before a noun in a [[Phrase]]. */
trait Determiners:

  /**
    * The noun after its definite article.
    *
    * @param phrase
    *   The noun.
    * @return
    *   The article and the noun.
    */
  def definite(phrase: Phrase): String

  /**
    * The noun after its indefinite article.
    *
    * @param phrase
    *   The noun.
    * @return
    *   The article and the noun.
    */
  def indefinite(phrase: Phrase): String

  /**
    * The noun after the demonstrative for what is near.
    *
    * @param phrase
    *   The noun.
    * @return
    *   The demonstrative and the noun.
    */
  def demonstrative(phrase: Phrase): String

  /**
    * The noun after the possessive of someone addressed formally.
    *
    * @param phrase
    *   The noun.
    * @return
    *   The possessive and the noun.
    */
  def possessive(phrase: Phrase): String

  /**
    * The noun after a preposition and its definite article. By default they are
    * not joined.
    *
    * @param preposition
    *   The preposition.
    * @param phrase
    *   The noun.
    * @return
    *   The preposition, the article and the noun.
    */
  def contracted(preposition: String, phrase: Phrase): String =
    s"$preposition ${ definite(phrase) }"

  /** A word after another, apart unless the first ends in an apostrophe. */
  protected final def before(determiner: String, word: String): String =
    if determiner.endsWith("'") then determiner + word else s"$determiner $word"

  /**
    * One of four determiners, by the phrase's gender and number, written before
    * it.
    */
  protected final def agreeing(forms: Agreement, phrase: Phrase): String =
    before(
      forms(phrase.gender, phrase.number),
      phrase.word,
    )

/** A noun with a gender, whose articles and other determiners agree with it. */
trait Gendered:

  /**
    * The singular.
    *
    * @return
    *   The singular.
    */
  def singular: String

  /**
    * The plural.
    *
    * @return
    *   The plural.
    */
  def plural: String

  /**
    * The noun's gender.
    *
    * @return
    *   The gender.
    */
  def gender: Gender

  /**
    * The determiners of the noun's language.
    *
    * @return
    *   The determiners.
    */
  protected def determiners: Determiners

  /**
    * Whether its articles take their elided form before it. By default, when it
    * begins with a vowel or `h`.
    *
    * @return
    *   Whether they do.
    */
  def elides: Boolean = Spelling.opensWithVowel(singular) ||
    singular.headOption.exists(_.toLower == 'h')

  /**
    * The noun in a number.
    *
    * @param number
    *   The number.
    * @return
    *   The singular or the plural.
    */
  final def apply(number: Number): String = number match
    case Number.Singular => singular
    case Number.Plural   => plural

  /**
    * The noun in a number, for its determiners.
    *
    * @param number
    *   The number.
    * @return
    *   The phrase.
    */
  final def in(number: Number): Phrase = Phrase(
    apply(number),
    gender,
    number,
    elides,
    determiners,
  )

  /**
    * The singular after its definite article.
    *
    * @return
    *   The article and the singular.
    */
  final def the: String = in(Number.Singular).the

  /**
    * The singular after its indefinite article.
    *
    * @return
    *   The article and the singular.
    */
  final def a: String = in(Number.Singular).a

  /**
    * The noun's forms by plural category.
    *
    * @return
    *   Its singular for one, else its plural.
    */
  final def countable: Countable = Countable(singular, plural)
