package com.alecdorrington.megalingual.grammar.portuguese

import com.alecdorrington.megalingual.grammar.Spelling
import com.alecdorrington.megalingual.grammar.romance.Agreement

/**
  * Portuguese adjectives and participles, which agree as
  * [[romance.Agreement]]s.
  */
object Adjective:

  /** Endings whose feminine adds `a`. */
  private val adding = List("or", "ês", "u")

  /**
    * An adjective whose forms Portuguese writes by its usual rules: `o` to `a`,
    * `os` and `as` (`excluído`); `or`, `ês` and `u` adding `a` (`inglesa`);
    * `ão` to `ã`; any other the same in both genders (`verde`, `útil`).
    *
    * @param masculine
    *   The masculine singular.
    * @return
    *   The adjective's forms.
    */
  def regular(masculine: String): Agreement =
    if masculine.endsWith("o") then
      byGender(
        masculine,
        Spelling.ending(masculine, 1, "a"),
      )
    else if masculine.endsWith("ão") then
      byGender(
        masculine,
        Spelling.ending(masculine, 2, "ã"),
      )
    else if adding.exists(masculine.endsWith) then
      byGender(masculine, unaccented(masculine) + "a")
    else
      val plural = Rules.plural(masculine)
      Agreement(masculine, masculine, plural, plural)

  /** An adjective with a feminine of its own. */
  private def byGender(masculine: String, feminine: String): Agreement =
    val plural =
      if masculine.endsWith("ão") then masculine + "s"
      else Rules.plural(masculine)
    Agreement(
      masculine,
      feminine,
      plural,
      feminine + "s",
    )

  /** A word in `ês` without its accent, as its other forms write it. */
  private def unaccented(word: String): String =
    if word.endsWith("ês") then Spelling.ending(word, 2, "es") else word
