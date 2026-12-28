package com.alecdorrington.megalingual.grammar.french

import com.alecdorrington.megalingual.grammar.Spelling
import com.alecdorrington.megalingual.grammar.romance.Agreement

/** French adjectives and participles, which agree as [[romance.Agreement]]s. */
object Adjective:

  /** Endings and the feminine's, the longest first. */
  private val feminines = List(
    "eux" -> "euse",
    "eur" -> "euse",
    "if"  -> "ive",
    "er"  -> "ère",
    "el"  -> "elle",
    "en"  -> "enne",
    "on"  -> "onne",
    "et"  -> "ette",
    "e"   -> "e",
  )

  /**
    * An adjective whose forms French writes by its usual rules: `e`, `s` and
    * `es` added (`noté`, `notée`, `notés`, `notées`); a final `e` the same in
    * both genders; `eux`, `if`, `er`, `el`, `en`, `on` and `et` taking their
    * own feminines (`heureuse`, `active`, `première`).
    *
    * @param masculine
    *   The masculine singular.
    * @return
    *   The adjective's forms.
    */
  def regular(masculine: String): Agreement =
    val feminine = feminines
      .find((end, _) => masculine.endsWith(end))
      .fold(masculine + "e")((end, to) =>
        Spelling.ending(masculine, end.length, to),
      )
    Agreement(
      masculine,
      feminine,
      Rules.plural(masculine),
      feminine + "s",
    )
