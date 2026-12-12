package com.alecdorrington.megalingual.grammar.romance

import com.alecdorrington.megalingual.grammar.{Gender, Number}

/**
  * A word agreeing with a noun in gender and number, as an adjective, a
  * participle or a determiner does in the Romance languages.
  *
  * @param masculine
  *   The masculine singular.
  * @param feminine
  *   The feminine singular.
  * @param masculinePlural
  *   The masculine plural.
  * @param femininePlural
  *   The feminine plural.
  */
final case class Agreement
  (
    masculine: String,
    feminine: String,
    masculinePlural: String,
    femininePlural: String,
  ):

  /**
    * The form agreeing with a gender and a number. A gender other than
    * `Feminine` takes the masculine.
    *
    * @param gender
    *   The gender.
    * @param number
    *   The number.
    * @return
    *   The form.
    */
  def apply(gender: Gender, number: Number): String = (gender, number) match
    case (Gender.Feminine, Number.Singular) => feminine
    case (Gender.Feminine, Number.Plural)   => femininePlural
    case (_, Number.Singular)               => masculine
    case (_, Number.Plural)                 => masculinePlural

  /**
    * The forms changed alike.
    *
    * @param change
    *   What to do to each form.
    * @return
    *   These forms, each changed.
    */
  def map(change: String => String): Agreement = Agreement(
    change(masculine),
    change(feminine),
    change(masculinePlural),
    change(femininePlural),
  )

object Agreement:

  /**
    * The same form in every gender and number.
    *
    * @param form
    *   The form.
    * @return
    *   The forms.
    */
  def invariable(form: String): Agreement = Agreement(form, form, form, form)
