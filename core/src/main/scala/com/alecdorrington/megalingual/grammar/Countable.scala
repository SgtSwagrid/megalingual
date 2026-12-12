package com.alecdorrington.megalingual.grammar

import com.alecdorrington.megalingual.{Language, Plural}

/**
  * A word in each form a count may take, by plural category. A category given
  * no form of its own takes `other`.
  *
  * @param other
  *   The form of every category given none.
  * @param special
  *   The form of each category that has its own.
  */
final case class Countable
  (
    other: String,
    special: Map[Plural, String] = Map.empty,
  ):

  /**
    * The form of a plural category.
    *
    * @param category
    *   The plural category.
    * @return
    *   The form that category takes.
    */
  def apply(category: Plural): String = special.getOrElse(category, other)

  /**
    * The form a count takes in a language.
    *
    * @param count
    *   The count.
    * @param language
    *   The language counting, whose plural rule chooses the form.
    * @return
    *   The form, without the count.
    */
  def of(count: Long, language: Language): String =
    apply(language.plural(count))

  /**
    * A count followed by the form it takes, as most languages write one.
    *
    * @param count
    *   The count.
    * @param language
    *   The language counting, whose plural rule chooses the form.
    * @return
    *   The count, a space, and its form.
    */
  def counting(count: Long, language: Language): String =
    s"$count ${ of(count, language) }"

  /**
    * This word with a form of its own for one more category.
    *
    * @param category
    *   The plural category.
    * @param form
    *   The form it takes.
    * @return
    *   This word, the category taking that form.
    */
  def when(category: Plural, form: String): Countable =
    copy(special = special.updated(category, form))

object Countable:

  /**
    * A word with a form for one and another for every other count, as English
    * and most of Western Europe count.
    *
    * @param one
    *   The form of `One`.
    * @param other
    *   The form of every other category.
    * @return
    *   The word.
    */
  def apply(one: String, other: String): Countable =
    Countable(other, Map(Plural.One -> one))
