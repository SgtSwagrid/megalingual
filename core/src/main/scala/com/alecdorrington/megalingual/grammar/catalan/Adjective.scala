package com.alecdorrington.megalingual.grammar.catalan

import com.alecdorrington.megalingual.grammar.Spelling
import com.alecdorrington.megalingual.grammar.romance.Agreement

/** Catalan adjectives and participles, which agree as [[romance.Agreement]]s. */
object Adjective:

  /** Endings and the feminine's, the longest first. */
  private val feminines = List(
    "at" -> "ada",
    "it" -> "ida",
    "ut" -> "uda",
    "ós" -> "osa",
    "ès" -> "esa",
    "e"  -> "a",
  )

  /** Endings the same in both genders. */
  private val common = List("ble", "al", "il", "ent", "ant", "ar")

  /**
    * An adjective whose forms Catalan writes by its usual rules: `a`, `s` and
    * `es` added (`fosc`, `fosca`); `at`, `it` and `ut` to `ada`, `ida` and
    * `uda` (`avaluat`, `avaluada`); `ós` and `ès` to `osa` and `esa`; `e` to
    * `a`; and `ble`, `al`, `il`, `ent`, `ant` and `ar` the same in both genders
    * (`amable`, `útil`).
    *
    * @param masculine
    *   The masculine singular.
    * @return
    *   The adjective's forms.
    */
  def regular(masculine: String): Agreement =
    if common.exists(masculine.endsWith) then
      val plural = masculine + "s"
      Agreement(masculine, masculine, plural, plural)
    else
      val feminine = feminines
        .find((end, _) => masculine.endsWith(end))
        .fold(masculine + "a")((end, to) =>
          Spelling.ending(masculine, end.length, to),
        )
      Agreement(
        masculine,
        feminine,
        masculinePlural(masculine),
        Rules.feminine(feminine) + "s",
      )

  /** The masculine plural: `os` after `ós`, `ès`, `s`, `ç` or `x`. */
  private def masculinePlural(masculine: String): String =
    if masculine.endsWith("ós") then Spelling.ending(masculine, 2, "osos")
    else if masculine.endsWith("ès") then Spelling.ending(masculine, 2, "esos")
    else if masculine.endsWith("e") then masculine + "s"
    else Rules.plural(masculine)
