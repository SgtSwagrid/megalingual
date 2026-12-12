package com.alecdorrington.megalingual.grammar.catalan

import com.alecdorrington.megalingual.grammar.{
  Conjugated, Imperatives, Persons, Spelling,
}

/**
  * A Catalan verb. The formal commands are those of `vostè` and `vostès`.
  *
  * @param infinitive
  *   The infinitive, as `avaluar`.
  * @param gerund
  *   The gerund, as `avaluant`.
  * @param participle
  *   The past participle, masculine singular, as `avaluat`.
  * @param present
  *   The present tense, `vostè` taking the third person singular.
  * @param imperative
  *   The commands to `tu`, `vostè`, `vosaltres` and `vostès`.
  */
final case class Verb
  (
    infinitive: String,
    gerund: String,
    participle: String,
    present: Persons,
    imperative: Imperatives,
  )
  extends Conjugated[Verb]:

  override def map(change: String => String): Verb = Verb(
    change(infinitive),
    change(gerund),
    change(participle),
    present.map(change),
    imperative.map(change),
  )

object Verb:

  /** How a stem's last consonant is spelt before `e` or `i`. */
  private val softened = List(
    "qu" -> "qü",
    "gu" -> "gü",
    "c"  -> "qu",
    "g"  -> "gu",
    "ç"  -> "c",
    "j"  -> "g",
  )

  /**
    * A verb all of whose forms Catalan writes by its usual rules: `-ar` verbs
    * (`avaluar`, with `busques` and `comencem`), `-ir` verbs taking `eix`
    * (`servir`, `serveixo`), and `-re` and `-er` verbs (`perdre`, `témer`). An
    * `-ir` verb taking no `eix` is [[pure]] instead.
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    if infinitive.endsWith("ar") then first(infinitive.dropRight(2))
    else if infinitive.endsWith("ir") then incoative(infinitive.dropRight(2))
    else
      val stem = infinitive.stripSuffix("re").stripSuffix("er")
      second(infinitive, unaccented(stem))

  /**
    * An `-ir` verb taking no `eix`, as `dormir` (`dormo`, `dorm`).
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def pure(infinitive: String): Verb =
    val stem = infinitive.dropRight(2)
    Verb(
      infinitive,
      stem + "int",
      stem + "it",
      Persons(
        stem + "o",
        stem + "s",
        stem,
        stem + "im",
        stem + "iu",
        stem + "en",
      ),
      Imperatives(stem, stem + "i", stem + "iu", stem + "in"),
    )

  /** A verb in `-ar`. */
  private def first(stem: String): Verb =
    val soft = soften(stem)
    Verb(
      stem + "ar",
      stem + "ant",
      stem + "at",
      Persons(
        stem + "o",
        soft + "es",
        stem + "a",
        soft + "em",
        soft + "eu",
        soft + "en",
      ),
      Imperatives(
        stem + "a",
        diaeresis(soft, "i"),
        soft + "eu",
        diaeresis(soft, "in"),
      ),
    )

  /**
    * An ending in `i` after a stem ending in a sounded vowel, which takes a
    * diaeresis (`avaluï`, `canviï`).
    */
  private def diaeresis(stem: String, ending: String): String =
    if stem.lastOption.exists("aeiou".contains(_)) && !stem.endsWith("qu") &&
      !stem.endsWith("gu")
    then stem + "ï" + ending.drop(1)
    else stem + ending

  /** An `-ir` verb taking `eix`. */
  private def incoative(stem: String): Verb =
    val long = stem + "eix"
    Verb(
      stem + "ir",
      stem + "int",
      stem + "it",
      Persons(
        long + "o",
        long + "es",
        long,
        stem + "im",
        stem + "iu",
        long + "en",
      ),
      Imperatives(long, long + "i", stem + "iu", long + "in"),
    )

  /** A verb in `-re` or `-er`. */
  private def second(infinitive: String, stem: String): Verb = Verb(
    infinitive,
    stem + "ent",
    stem + "ut",
    Persons(
      stem + "o",
      stem + "s",
      stem,
      stem + "em",
      stem + "eu",
      stem + "en",
    ),
    Imperatives(stem, stem + "i", stem + "eu", stem + "in"),
  )

  /** A stem spelt for an ending beginning with `e` or `i`. */
  private def soften(stem: String): String = softened
    .find((end, _) => stem.endsWith(end))
    .fold(stem)((end, to) => Spelling.ending(stem, end.length, to))

  /** A stem without the accent its infinitive alone bears, as `tém`. */
  private def unaccented(stem: String): String = stem.map {
    case 'é'   => 'e'
    case 'è'   => 'e'
    case other => other
  }
