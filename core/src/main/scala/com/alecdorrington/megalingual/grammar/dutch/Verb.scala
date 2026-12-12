package com.alecdorrington.megalingual.grammar.dutch

import com.alecdorrington.megalingual.grammar.{Conjugated, Imperatives, Persons}
import com.alecdorrington.megalingual.grammar.germanic.Prefixes

/**
  * A Dutch verb. Its command is the same however one is addressed, and `u`
  * takes the second person singular.
  *
  * @param infinitive
  *   The infinitive, as `beoordelen`.
  * @param present
  *   The present tense, for `ik`, `jij`, `hij`, `wij`, `jullie` and `zij`.
  * @param participle
  *   The past participle, as `beoordeeld`.
  * @param imperative
  *   The commands.
  */
final case class Verb
  (
    infinitive: String,
    present: Persons,
    participle: String,
    imperative: Imperatives,
  )
  extends Conjugated[Verb]:

  override def map(change: String => String): Verb = Verb(
    change(infinitive),
    present.map(change),
    change(participle),
    imperative.map(change),
  )

object Verb:

  /** The prefixes that take no `ge`. */
  private val prefixes = List("be", "er", "ge", "her", "ont", "ver")

  /** The stems' last letters after which the participle ends in `t`. */
  private val voiceless = List("t", "k", "f", "s", "ch", "p", "x")

  /**
    * A weak verb, all of whose forms Dutch writes by its usual rules from its
    * stem: `werken` (`werk`, `gewerkt`), `bellen` (`bel`, `gebeld`), `leven`
    * (`leef`, `geleefd`), `beoordelen` (`beoordeel`, `beoordeeld`). Its stem
    * changes its spelling from the infinitive's, so is given.
    *
    * @param infinitive
    *   The infinitive.
    * @param stem
    *   The stem, as the first person singular writes it.
    * @return
    *   The verb.
    */
  def regular(infinitive: String, stem: String): Verb =
    val third = if stem.endsWith("t") then stem else stem + "t"
    Verb(
      infinitive,
      Persons(
        stem,
        third,
        third,
        infinitive,
        infinitive,
        infinitive,
      ),
      participle(infinitive, stem),
      Imperatives.alike(stem),
    )

  /** The participle: `ge`, the stem, then `t` or `d` by 't kofschip. */
  private def participle(infinitive: String, stem: String): String =
    val voiced =
      "vz".contains(infinitive.dropRight(2).lastOption.getOrElse(' '))
    val ending =
      if stem.endsWith("t") || stem.endsWith("d") then ""
      else if !voiced && voiceless.exists(stem.endsWith) then "t"
      else "d"
    val start = if Prefixes.prefixed(infinitive, prefixes) then "" else "ge"
    s"$start$stem$ending"
