package com.alecdorrington.megalingual.grammar

/**
  * A noun whose definite form is a suffix, as the Scandinavian languages write
  * (`bil`, `bilen`, `bilar`, `bilarna`).
  */
trait Suffixed:

  /**
    * The indefinite singular.
    *
    * @return
    *   The indefinite singular, as `bil`.
    */
  def indefinite: String

  /**
    * The definite singular.
    *
    * @return
    *   The definite singular, as `bilen`.
    */
  def definite: String

  /**
    * The indefinite plural.
    *
    * @return
    *   The indefinite plural, as `bilar`.
    */
  def plural: String

  /**
    * The definite plural.
    *
    * @return
    *   The definite plural, as `bilarna`.
    */
  def definitePlural: String

  /**
    * The noun's gender.
    *
    * @return
    *   The gender.
    */
  def gender: Gender

  /**
    * The indefinite article the noun's gender takes, as `en` or `ett`.
    *
    * @return
    *   The article.
    */
  protected def article: String

  /**
    * The noun in a number, definite or not.
    *
    * @param number
    *   The number.
    * @param definiteness
    *   Whether it is definite.
    * @return
    *   The noun so inflected.
    */
  final def apply(number: Number, definiteness: Boolean): String =
    (number, definiteness) match
      case (Number.Singular, false) => indefinite
      case (Number.Singular, true)  => definite
      case (Number.Plural, false)   => plural
      case (Number.Plural, true)    => definitePlural

  /**
    * The definite form in a number.
    *
    * @param number
    *   The number.
    * @return
    *   The definite singular or plural.
    */
  final def the(number: Number): String = apply(number, definiteness = true)

  /**
    * The singular after its indefinite article, as `en bil`.
    *
    * @return
    *   The article and the singular.
    */
  final def a: String = s"$article $indefinite"

  /**
    * The noun's indefinite forms by plural category.
    *
    * @return
    *   Its singular for one, else its plural.
    */
  final def countable: Countable = Countable(indefinite, plural)

/**
  * A verb with one form for every person in each tense, as the Scandinavian
  * languages conjugate.
  *
  * @tparam V
  *   The verb's own type.
  */
trait Tensed[V <: Tensed[V]]:

  /**
    * The infinitive.
    *
    * @return
    *   The infinitive, without its marker (`att`, `at`).
    */
  def infinitive: String

  /**
    * The present tense.
    *
    * @return
    *   The present tense.
    */
  def present: String

  /**
    * The past tense.
    *
    * @return
    *   The past tense.
    */
  def past: String

  /**
    * The supine, which the perfect tenses take.
    *
    * @return
    *   The supine.
    */
  def supine: String

  /**
    * The command.
    *
    * @return
    *   The command.
    */
  def imperative: String

  /**
    * The verb with every form changed alike.
    *
    * @param change
    *   What to do to each form.
    * @return
    *   This verb, each form changed.
    */
  def map(change: String => String): V

  /**
    * The verb followed by words in every form, as `logga in`.
    *
    * @param words
    *   What follows the verb.
    * @return
    *   This verb, each form followed by the words.
    */
  final def followedBy(words: String): V = map(form => s"$form $words")
