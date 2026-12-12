package com.alecdorrington.megalingual.grammar

/**
  * A form for each grammatical person, in the singular and the plural, as a
  * verb's present tense has. A formal "you" takes the form its language gives
  * it: the third person in Spanish (`usted`), the second plural in French
  * (`vous`), the third plural in German (`Sie`).
  *
  * @param firstSingular
  *   The form for "I".
  * @param secondSingular
  *   The form for a familiar "you".
  * @param thirdSingular
  *   The form for "he", "she" or "it".
  * @param firstPlural
  *   The form for "we".
  * @param secondPlural
  *   The form for "you", more than one, familiarly.
  * @param thirdPlural
  *   The form for "they".
  */
final case class Persons
  (
    firstSingular: String,
    secondSingular: String,
    thirdSingular: String,
    firstPlural: String,
    secondPlural: String,
    thirdPlural: String,
  ):

  /**
    * The forms changed alike.
    *
    * @param change
    *   What to do to each form.
    * @return
    *   These forms, each changed.
    */
  def map(change: String => String): Persons = Persons(
    change(firstSingular),
    change(secondSingular),
    change(thirdSingular),
    change(firstPlural),
    change(secondPlural),
    change(thirdPlural),
  )

  /**
    * The forms in order, first singular to third plural.
    *
    * @return
    *   The six forms.
    */
  def toList: List[String] = List(
    firstSingular,
    secondSingular,
    thirdSingular,
    firstPlural,
    secondPlural,
    thirdPlural,
  )

object Persons:

  /**
    * The same form for every person, as Swedish and English's past have.
    *
    * @param form
    *   The form.
    * @return
    *   The forms.
    */
  def alike(form: String): Persons = Persons(form, form, form, form, form, form)
