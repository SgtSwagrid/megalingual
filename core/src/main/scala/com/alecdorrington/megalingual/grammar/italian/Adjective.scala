package com.alecdorrington.megalingual.grammar.italian

import com.alecdorrington.megalingual.grammar.{Gender, Spelling}
import com.alecdorrington.megalingual.grammar.romance.Agreement

/** Italian adjectives and participles, which agree as [[romance.Agreement]]s. */
object Adjective:

  /**
    * An adjective whose forms Italian writes by its usual rules: `o` to `a`,
    * `i` and `e` (`valutato`); `e` to `i` in both genders (`grande`); `ista` to
    * `isti` and `iste`; `co` and `go` to `chi` and `ghi`.
    *
    * @param masculine
    *   The masculine singular.
    * @return
    *   The adjective's forms.
    */
  def regular(masculine: String): Agreement =
    if masculine.endsWith("o") then
      val feminine = Spelling.ending(masculine, 1, "a")
      Agreement(
        masculine,
        feminine,
        Rules.plural(masculine, Gender.Masculine),
        Rules.plural(feminine, Gender.Feminine),
      )
    else if masculine.endsWith("a") then
      Agreement(
        masculine,
        masculine,
        Spelling.ending(masculine, 1, "i"),
        Spelling.ending(masculine, 1, "e"),
      )
    else
      val plural = Rules.plural(masculine, Gender.Masculine)
      Agreement(masculine, masculine, plural, plural)
