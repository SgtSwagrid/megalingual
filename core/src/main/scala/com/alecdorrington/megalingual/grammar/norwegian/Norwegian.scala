package com.alecdorrington.megalingual.grammar.norwegian

import com.alecdorrington.megalingual.grammar.{Gender, Number}
import com.alecdorrington.megalingual.grammar.nordic.{Suffixed, Tensed}

/**
  * A Norwegian Bokmål noun.
  *
  * @param indefinite
  *   The indefinite singular, as `elev`.
  * @param definite
  *   The definite singular, as `eleven`.
  * @param plural
  *   The indefinite plural, as `elever`.
  * @param definitePlural
  *   The definite plural, as `elevene`.
  * @param gender
  *   `Masculine`, `Feminine` or `Neuter`.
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

  override protected def article: String = gender match
    case Gender.Neuter   => "et"
    case Gender.Feminine => "ei"
    case _               => "en"

object Noun:

  /**
    * A noun inflected by its usual rules: a masculine adding `en`, `er` and
    * `ene` (`elev`); a feminine `a`, `er` and `ene` (`jente`, `jenta`); a
    * neuter `et`, `er` and `ene` (`eple`, `eplet`, `epler`), a final `e`
    * dropped before a vowel. A neuter of one syllable (`hus`, plural `hus`), or
    * another inflected otherwise, is written out whole.
    *
    * @param indefinite
    *   The indefinite singular.
    * @param gender
    *   Its gender.
    * @return
    *   The noun.
    */
  def regular(indefinite: String, gender: Gender): Noun =
    val stem     = indefinite.stripSuffix("e")
    val definite = gender match
      case Gender.Neuter   => stem + "et"
      case Gender.Feminine => stem + "a"
      case _               => stem + "en"
    Noun(
      indefinite,
      definite,
      stem + "er",
      stem + "ene",
      gender,
    )

/**
  * A Norwegian Bokmål adjective.
  *
  * @param common
  *   The form before a masculine or feminine noun, as `ny`.
  * @param neuter
  *   The form before a neuter noun, as `nytt`.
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
    * spelling changes (`ny`, `nytt`) is written out whole.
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
  * A Norwegian Bokmål verb.
  *
  * @param infinitive
  *   The infinitive, as `vurdere`.
  * @param present
  *   The present tense, as `vurderer`.
  * @param past
  *   The past tense, as `vurderte`.
  * @param supine
  *   The supine, as `vurdert`.
  * @param imperative
  *   The command, as `vurder`.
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
    * A verb conjugated as `snakke`: `snakker`, `snakket`, `snakket`, `snakk`.
    *
    * @param infinitive
    *   The infinitive, in `e`.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    val stem = infinitive.stripSuffix("e")
    Verb(
      infinitive,
      infinitive + "r",
      stem + "et",
      stem + "et",
      stem,
    )

  /**
    * A verb conjugated as `vurdere`: `vurderer`, `vurderte`, `vurdert`,
    * `vurder`.
    *
    * @param infinitive
    *   The infinitive, in `e`.
    * @return
    *   The verb.
    */
  def second(infinitive: String): Verb =
    val stem = infinitive.stripSuffix("e")
    Verb(
      infinitive,
      infinitive + "r",
      stem + "te",
      stem + "t",
      stem,
    )
