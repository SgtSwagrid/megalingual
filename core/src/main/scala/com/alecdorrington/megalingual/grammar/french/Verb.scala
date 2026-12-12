package com.alecdorrington.megalingual.grammar.french

import com.alecdorrington.megalingual.grammar.{Conjugated, Imperatives, Persons}

/**
  * A French verb. The formal commands, and the familiar plural, are those of
  * `vous`.
  *
  * @param infinitive
  *   The infinitive, as `noter`.
  * @param gerund
  *   The present participle, as `notant`.
  * @param participle
  *   The past participle, masculine singular, as `noté`.
  * @param present
  *   The present tense, `vous` taking the second person plural.
  * @param imperative
  *   The commands to `tu` and to `vous`.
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

  /**
    * A verb all of whose forms French writes by its usual rules: `-er` verbs
    * (`noter`, with `mangeons` and `commençons`), `-ir` verbs taking `iss`
    * (`finir`, `finissons`), and `-re` verbs (`vendre`). A verb changing its
    * stem (`acheter`, `appeler`) is irregular, and is written out whole.
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    if infinitive.endsWith("er") then first(infinitive.dropRight(2))
    else if infinitive.endsWith("ir") then second(infinitive.dropRight(2))
    else third(infinitive.dropRight(2))

  /** A verb of the first group, in `-er`. */
  private def first(stem: String): Verb =
    val hard =
      if stem.endsWith("g") then stem + "e"
      else if stem.endsWith("c") then stem.dropRight(1) + "ç"
      else stem
    conjugated(
      s"${ stem }er",
      s"${ hard }ant",
      s"${ stem }é",
      Persons(
        s"${ stem }e",
        s"${ stem }es",
        s"${ stem }e",
        s"${ hard }ons",
        s"${ stem }ez",
        s"${ stem }ent",
      ),
      s"${ stem }e",
    )

  /** A verb of the second group, in `-ir`, taking `iss`. */
  private def second(stem: String): Verb =
    val long = stem + "iss"
    conjugated(
      s"${ stem }ir",
      s"${ long }ant",
      s"${ stem }i",
      Persons(
        s"${ stem }is",
        s"${ stem }is",
        s"${ stem }it",
        s"${ long }ons",
        s"${ long }ez",
        s"${ long }ent",
      ),
      s"${ stem }is",
    )

  /** A verb in `-re`, as `vendre`. */
  private def third(stem: String): Verb = conjugated(
    s"${ stem }re",
    s"${ stem }ant",
    s"${ stem }u",
    Persons(
      s"${ stem }s",
      s"${ stem }s",
      stem,
      s"${ stem }ons",
      s"${ stem }ez",
      s"${ stem }ent",
    ),
    s"${ stem }s",
  )

  /** A verb whose commands are its `tu` command and its `vous` form. */
  private def conjugated
    (
      infinitive: String,
      gerund: String,
      participle: String,
      present: Persons,
      familiar: String,
    )
    : Verb =
    val vous = present.secondPlural
    Verb(
      infinitive,
      gerund,
      participle,
      present,
      Imperatives(familiar, vous, vous, vous),
    )
