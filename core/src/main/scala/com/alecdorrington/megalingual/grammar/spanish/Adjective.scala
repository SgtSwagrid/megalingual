package com.alecdorrington.megalingual.grammar.spanish

import com.alecdorrington.megalingual.grammar.Spelling
import com.alecdorrington.megalingual.grammar.romance.Agreement

/** Spanish adjectives and participles, which agree as [[romance.Agreement]]s. */
object Adjective:

  /**
    * An adjective whose forms Spanish writes by its usual rules: `o` to `a`,
    * `os` and `as`; `or` to `ora`, `ores` and `oras`; a final `e`, `a` or other
    * consonant the same in both genders (`verde`, `útil`).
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
    else if masculine.endsWith("or") then byGender(masculine, masculine + "a")
    else
      val plural = Rules.plural(masculine)
      Agreement(masculine, masculine, plural, plural)

  /** An adjective with a feminine of its own, each plural made regularly. */
  private def byGender(masculine: String, feminine: String): Agreement =
    Agreement(
      masculine,
      feminine,
      Rules.plural(masculine),
      feminine + "s",
    )
