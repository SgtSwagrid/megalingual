package com.alecdorrington.megalingual.grammar.nordic

import com.alecdorrington.megalingual.grammar.{Countable, Gender, Number}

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
