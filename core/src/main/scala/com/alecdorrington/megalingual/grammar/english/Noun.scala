package com.alecdorrington.megalingual.grammar.english

import com.alecdorrington.megalingual.grammar.{Countable, Number, Spelling}

/**
  * An English noun.
  *
  * @param singular
  *   The singular, as `mark`.
  * @param plural
  *   The plural, as `marks`.
  */
final case class Noun(singular: String, plural: String):

  /**
    * The noun in a number.
    *
    * @param number
    *   The number.
    * @return
    *   The singular or the plural.
    */
  def apply(number: Number): String = number match
    case Number.Singular => singular
    case Number.Plural   => plural

  /**
    * The noun's forms by plural category.
    *
    * @return
    *   Its singular for one, else its plural.
    */
  def countable: Countable = Countable(singular, plural)

  /**
    * The singular after its indefinite article, as `a mark` or `an hour`.
    *
    * @return
    *   The article and the singular.
    */
  def a: String = s"${ Article.indefinite(singular) } $singular"

  /**
    * The noun, capitalised as it would begin a sentence or a label.
    *
    * @return
    *   This noun, each form capitalised.
    */
  def capitalised: Noun = Noun(singular.capitalize, plural.capitalize)

object Noun:

  /**
    * A noun whose plural English writes by its usual rule: `es` after a
    * sibilant (`boxes`), `ies` for a `y` after a consonant (`entries`), else
    * `s`.
    *
    * @param singular
    *   The singular.
    * @return
    *   The noun.
    */
  def regular(singular: String): Noun = Noun(singular, Rules.plural(singular))

/** English's regular endings. */
private[english] object Rules:

  /** The endings after which `s` is written `es`. */
  private val sibilants = List("s", "x", "z", "ch", "sh")

  /** Whether `es` is written in place of `s`. */
  def sibilant(word: String): Boolean = sibilants.exists(word.endsWith)

  /** A plural, or a third person singular, by the usual rule. */
  def plural(word: String): String =
    if EnglishSpelling.endsInConsonantY(word) then
      Spelling.ending(word, 1, "ies")
    else if sibilant(word) then word + "es"
    else word + "s"

  /** A word with an ending beginning with `e`, as `ed` or `er`. */
  def withE(word: String, suffix: String): String =
    if EnglishSpelling.endsInConsonantY(word) then
      Spelling.ending(word, 1, "i" + suffix)
    else if word.endsWith("e") then word + suffix.drop(1)
    else word + suffix

  /** A gerund, by the usual rule. */
  def gerund(word: String): String =
    if word.endsWith("ie") then Spelling.ending(word, 2, "ying")
    else if word.endsWith("e") && !silentKept(word) then
      Spelling.ending(word, 1, "ing")
    else word + "ing"

  /** Whether a final `e` stays before `ing`, as in `seeing` or `dyeing`. */
  private def silentKept(word: String): Boolean =
    List("ee", "ye", "oe").exists(word.endsWith)

/** English's articles. */
object Article:

  /**
    * The words that begin with a vowel letter but not a vowel sound, or the
    * other way round, by their first letters.
    */
  private val exceptions: List[(String, String)] = List(
    "hour"   -> "an",
    "honest" -> "an",
    "honour" -> "an",
    "honor"  -> "an",
    "heir"   -> "an",
    "uni"    -> "a",
    "use"    -> "a",
    "usu"    -> "a",
    "uti"    -> "a",
    "eu"     -> "a",
    "one"    -> "a",
    "once"   -> "a",
    "ewe"    -> "a",
  )

  /**
    * The indefinite article a word takes, by its first letters: `an` before a
    * vowel sound (`an hour`), else `a` (`a user`).
    *
    * @param word
    *   The word the article comes before.
    * @return
    *   `a` or `an`.
    */
  def indefinite(word: String): String =
    val lower = word.toLowerCase
    exceptions
      .find((start, _) => lower.startsWith(start))
      .fold(if Spelling.opensWithVowel(word) then "an" else "a")(_._2)
