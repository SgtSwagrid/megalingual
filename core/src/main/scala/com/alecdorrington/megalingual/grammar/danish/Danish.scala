package com.alecdorrington.megalingual.grammar.danish

import com.alecdorrington.megalingual.grammar.{Gender, Number}
import com.alecdorrington.megalingual.grammar.nordic.{Suffixed, Tensed}

/**
  * A Danish noun.
  *
  * @param indefinite
  *   The indefinite singular, as `elev`.
  * @param definite
  *   The definite singular, as `eleven`.
  * @param plural
  *   The indefinite plural, as `elever`.
  * @param definitePlural
  *   The definite plural, as `eleverne`.
  * @param gender
  *   `Common` for an `en` word, `Neuter` for an `et` word.
  */
final case class Noun
  (
    indefinite: String,
    definite: String,
    plural: String,
    definitePlural: String,
    gender: Gender,
  )
  extends Suffixed:

  override protected def article: String =
    if gender == Gender.Neuter then "et" else "en"

object Noun:

  /**
    * A noun inflected by its usual rules: one in `e` adding `n` or `t`, `r` and
    * `rne` (`pige`, `pigen`, `piger`, `pigerne`); another common noun adding
    * `en`, `er` and `erne` (`elev`); another neuter adding `et`, nothing and
    * `ene` (`år`, `året`, `år`, `årene`). A noun inflected otherwise (`hus`,
    * `huse`; `barn`, `børn`) is written out whole.
    *
    * @param indefinite
    *   The indefinite singular.
    * @param gender
    *   `Common` or `Neuter`.
    * @return
    *   The noun.
    */
  def regular(indefinite: String, gender: Gender): Noun =
    val neuter = gender == Gender.Neuter
    if indefinite.endsWith("e") then
      Noun(
        indefinite,
        indefinite + (if neuter then "t" else "n"),
        indefinite + "r",
        indefinite + "rne",
        gender,
      )
    else if neuter then
      Noun(
        indefinite,
        indefinite + "et",
        indefinite,
        indefinite + "ene",
        gender,
      )
    else
      Noun(
        indefinite,
        indefinite + "en",
        indefinite + "er",
        indefinite + "erne",
        gender,
      )

/**
  * A Danish adjective.
  *
  * @param common
  *   The form before a common noun, as `ny`.
  * @param neuter
  *   The form before a neuter noun, as `nyt`.
  * @param plural
  *   The plural and definite form, as `nye`.
  */
final case class Adjective
  (
    common: String,
    neuter: String,
    plural: String,
  ):

  /**
    * The form agreeing with an indefinite noun.
    *
    * @param gender
    *   The noun's gender.
    * @param number
    *   The noun's number.
    * @return
    *   The form.
    */
  def apply(gender: Gender, number: Number): String =
    if number == Number.Plural then plural
    else if gender == Gender.Neuter then neuter
    else common

object Adjective:

  /**
    * An adjective whose forms add `t` and `e`, as `stor`, `stort`, `store`, a
    * final `t` taking no more `t` and a final `e` no more `e`. One whose
    * spelling changes (`smuk`, `smukke`) is written out whole.
    *
    * @param common
    *   The common form.
    * @return
    *   The adjective.
    */
  def regular(common: String): Adjective = Adjective(
    common,
    if common.endsWith("t") then common else common + "t",
    if common.endsWith("e") then common else common + "e",
  )

/**
  * A Danish verb.
  *
  * @param infinitive
  *   The infinitive, as `bedømme`.
  * @param present
  *   The present tense, as `bedømmer`.
  * @param past
  *   The past tense, as `bedømte`.
  * @param supine
  *   The supine, as `bedømt`.
  * @param imperative
  *   The command, as `bedøm`.
  */
final case class Verb
  (
    infinitive: String,
    present: String,
    past: String,
    supine: String,
    imperative: String,
  )
  extends Tensed[Verb]:

  override def map(change: String => String): Verb = Verb(
    change(infinitive),
    change(present),
    change(past),
    change(supine),
    change(imperative),
  )

object Verb:

  /**
    * A verb of the first conjugation, as `lave`: `laver`, `lavede`, `lavet`,
    * `lav`.
    *
    * @param infinitive
    *   The infinitive, in `e`.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb = Verb(
    infinitive,
    infinitive + "r",
    infinitive + "de",
    infinitive + "t",
    command(infinitive),
  )

  /**
    * A verb of the second conjugation, as `spise`: `spiser`, `spiste`, `spist`,
    * `spis`.
    *
    * @param infinitive
    *   The infinitive, in `e`.
    * @return
    *   The verb.
    */
  def second(infinitive: String): Verb =
    val stem = infinitive.dropRight(1)
    Verb(
      infinitive,
      infinitive + "r",
      stem + "te",
      stem + "t",
      command(infinitive),
    )

  /** The command: the infinitive without its `e`, and a doubled consonant. */
  private def command(infinitive: String): String =
    val stem = infinitive.stripSuffix("e")
    if stem.length > 2 && stem.last == stem(stem.length - 2) then
      stem.dropRight(1)
    else stem
