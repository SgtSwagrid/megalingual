package com.alecdorrington.megalingual.grammar.german

import com.alecdorrington.megalingual.grammar.{Case, Gender, Number}

/**
  * A German adjective, declined before a noun.
  *
  * @param base
  *   The undeclined form, as `neu`, which a predicate takes (`ist neu`).
  * @param stem
  *   What its endings follow, as `hoh` for `hoch` and `dunkl` for `dunkel`.
  */
final case class Adjective(base: String, stem: String):

  /**
    * The adjective declined before a noun.
    *
    * @param declension
    *   How the determiner before it has it declined.
    * @param grammaticalCase
    *   The noun's case.
    * @param gender
    *   The noun's gender.
    * @param number
    *   The noun's number.
    * @return
    *   The declined form.
    */
  def apply
    (
      declension: Declension,
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : String = stem + Table.adjective(
    declension,
    grammaticalCase,
    gender,
    number,
  )

object Adjective:

  /**
    * An adjective whose endings follow its undeclined form, dropping the `e` of
    * a final `el` or `er` after a diphthong (`dunkl`, `teur`) and a final `e`
    * (`leis`).
    *
    * @param base
    *   The undeclined form.
    * @return
    *   The adjective.
    */
  def apply(base: String): Adjective = Adjective(base, stem(base))

  /** The stem endings follow. */
  private def stem(base: String): String =
    if base.endsWith("el") then base.dropRight(2) + "l"
    else if base.endsWith("euer") || base.endsWith("auer") then
      base.dropRight(2) + "r"
    else if base.endsWith("e") then base.dropRight(1)
    else base
