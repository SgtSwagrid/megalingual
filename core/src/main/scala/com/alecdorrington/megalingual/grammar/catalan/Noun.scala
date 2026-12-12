package com.alecdorrington.megalingual.grammar.catalan

import com.alecdorrington.megalingual.grammar.{Gender, Spelling}
import com.alecdorrington.megalingual.grammar.romance.{
  Agreement, Determiners as Of, Gendered, Phrase,
}

/**
  * A Catalan noun.
  *
  * @param singular
  *   The singular, as `nota`.
  * @param plural
  *   The plural, as `notes`.
  * @param gender
  *   Its gender, `Masculine` or `Feminine`.
  */
final case class Noun
  (
    singular: String,
    plural: String,
    gender: Gender,
  )
  extends Gendered:

  override protected def determiners: Of = Determiners

object Noun:

  /**
    * A noun whose plural Catalan writes by its usual rules: `a` to `es`,
    * spelling a consonant before it as it sounds (`boques`, `llengües`,
    * `platges`); `ió` to `ions`; `s`, `ç` and `x` adding `os`; else `s`.
    *
    * @param singular
    *   The singular.
    * @param gender
    *   Its gender.
    * @return
    *   The noun.
    */
  def regular(singular: String, gender: Gender): Noun = Noun(
    singular,
    Rules.plural(singular),
    gender,
  )

/** Catalan's regular endings. */
private[catalan] object Rules:

  /** How a consonant before `a` is spelt before `e`. */
  private val softened = List(
    "qua" -> "qüe",
    "gua" -> "güe",
    "ca"  -> "que",
    "ga"  -> "gue",
    "ça"  -> "ce",
    "ja"  -> "ge",
  )

  /** A plural, by the usual rule. */
  def plural(word: String): String =
    if word.endsWith("a") then feminine(word) + "s"
    else if word.endsWith("ió") then Spelling.ending(word, 2, "ions")
    else if word.endsWith("ç") then word.dropRight(1) + "ços"
    else if "sx".contains(word.last) then word + "os"
    else word + "s"

  /** A word in `a` written with `e` in its place, as before `s`. */
  def feminine(word: String): String = softened
    .find((end, _) => word.endsWith(end))
    .fold(Spelling.ending(word, 1, "e"))((end, to) =>
      Spelling.ending(word, end.length, to),
    )

/** Catalan's determiners. */
object Determiners extends Of:

  /** The prepositions joining `el` and `els`, and how they begin. */
  private val joining = Map("a" -> "a", "de" -> "de", "per" -> "pe")

  override def definite(phrase: Phrase): String =
    agreeing(articles(phrase), phrase)

  override def indefinite(phrase: Phrase): String = agreeing(
    Agreement("un", "una", "uns", "unes"),
    phrase,
  )

  override def demonstrative(phrase: Phrase): String = agreeing(
    Agreement(
      "aquest",
      "aquesta",
      "aquests",
      "aquestes",
    ),
    phrase,
  )

  override def possessive(phrase: Phrase): String = agreeing(
    Agreement(
      "el seu",
      "la seva",
      "els seus",
      "les seves",
    ),
    phrase,
  )

  override def contracted(preposition: String, phrase: Phrase): String =
    val article = definite(phrase)
    joining
      .get(preposition)
      .filter(_ => article.startsWith("el ") || article.startsWith("els "))
      .fold(s"$preposition $article")(start => start + article.drop(1))

  /**
    * The definite articles: `l'` before a vowel or `h`, but for the feminine
    * before an unstressed `i` or `u`, taken to be any.
    */
  private def articles(phrase: Phrase): Agreement =
    val lower     = phrase.word.toLowerCase.stripPrefix("h")
    val masculine = if phrase.elides then "l'" else "el"
    val feminine  =
      if phrase.elides && !lower.headOption.exists("iu".contains(_)) then "l'"
      else "la"
    Agreement(masculine, feminine, "els", "les")
