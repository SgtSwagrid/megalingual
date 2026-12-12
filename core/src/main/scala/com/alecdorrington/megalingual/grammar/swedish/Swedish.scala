package com.alecdorrington.megalingual.grammar.swedish

import com.alecdorrington.megalingual.grammar.{Gender, Number, Spelling}
import com.alecdorrington.megalingual.grammar.nordic.{Suffixed, Tensed}

/**
  * A Swedish noun.
  *
  * @param indefinite
  *   The indefinite singular, as `bil`.
  * @param definite
  *   The definite singular, as `bilen`.
  * @param plural
  *   The indefinite plural, as `bilar`.
  * @param definitePlural
  *   The definite plural, as `bilarna`.
  * @param gender
  *   `Common` for an `en` word, `Neuter` for an `ett` word.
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
    if gender == Gender.Neuter then "ett" else "en"

object Noun:

  /**
    * A noun inflected by its usual declension: a common noun in `a` as `flicka`
    * (`flickor`), another common noun as `bil` (`bilar`), a neuter in a vowel
    * as `äpple` (`äpplen`), and another neuter as `hus` (`hus`). A noun of
    * another declension (`bok`, `böcker`) is written out whole.
    *
    * @param indefinite
    *   The indefinite singular.
    * @param gender
    *   `Common` or `Neuter`.
    * @return
    *   The noun.
    */
  def regular(indefinite: String, gender: Gender): Noun =
    val vowel = indefinite.lastOption.exists(Spelling.vowel)
    if gender == Gender.Neuter then
      if vowel then
        Noun(
          indefinite,
          indefinite + "t",
          indefinite + "n",
          indefinite + "na",
          gender,
        )
      else
        Noun(
          indefinite,
          indefinite + "et",
          indefinite,
          indefinite + "en",
          gender,
        )
    else if indefinite.endsWith("a") then
      val stem = indefinite.dropRight(1)
      Noun(
        indefinite,
        indefinite + "n",
        stem + "or",
        stem + "orna",
        gender,
      )
    else
      val stem = indefinite.stripSuffix("e")
      Noun(
        indefinite,
        indefinite + (if vowel then "n" else "en"),
        stem + "ar",
        stem + "arna",
        gender,
      )

/**
  * A Swedish adjective.
  *
  * @param common
  *   The form before a common noun, as `ny`.
  * @param neuter
  *   The form before a neuter noun, as `nytt`.
  * @param plural
  *   The plural and definite form, as `nya`.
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
    * An adjective whose forms add `t` and `a`, as `stor`, `stort`, `stora`, a
    * final `t` taking none more (`trött`). One whose spelling changes (`ny`,
    * `nytt`) is written out whole.
    *
    * @param common
    *   The common form.
    * @return
    *   The adjective.
    */
  def regular(common: String): Adjective = Adjective(
    common,
    if common.endsWith("t") then common else common + "t",
    common + "a",
  )

/**
  * A Swedish verb.
  *
  * @param infinitive
  *   The infinitive, as `bedöma`.
  * @param present
  *   The present tense, as `bedömer`.
  * @param past
  *   The past tense, as `bedömde`.
  * @param supine
  *   The supine, as `bedömt`.
  * @param imperative
  *   The command, as `bedöm`.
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
    * A verb of the first conjugation, as `tala`: `talar`, `talade`, `talat`,
    * `tala`.
    *
    * @param infinitive
    *   The infinitive, in `a`.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb = Verb(
    infinitive,
    infinitive + "r",
    infinitive + "de",
    infinitive + "t",
    infinitive,
  )

  /**
    * A verb of the second conjugation, as `bedöma`: `bedömer`, `bedömde`,
    * `bedömt`, `bedöm`; `t` in the past after a voiceless consonant (`läste`).
    *
    * @param infinitive
    *   The infinitive, in `a`.
    * @return
    *   The verb.
    */
  def second(infinitive: String): Verb =
    val stem      = infinitive.dropRight(1)
    val voiceless = "kpstx".contains(stem.last)
    Verb(
      infinitive,
      if stem.endsWith("r") then stem else stem + "er",
      stem + (if voiceless then "te" else "de"),
      if stem.endsWith("d") then stem.dropRight(1) + "t" else stem + "t",
      stem,
    )
