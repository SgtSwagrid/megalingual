package com.alecdorrington.megalingual.grammar.german

import com.alecdorrington.megalingual.grammar.{Conjugated, Imperatives, Persons}
import com.alecdorrington.megalingual.grammar.germanic.Prefixes

/**
  * A German verb. The formal forms are those of `Sie`: the third person plural,
  * and commands naming it (`Bewerten Sie`).
  *
  * @param infinitive
  *   The infinitive, as `bewerten`.
  * @param present
  *   The present tense, for `ich`, `du`, `er`, `wir`, `ihr` and `sie`.
  * @param participle
  *   The past participle, as `bewertet`.
  * @param imperative
  *   The commands to `du`, `Sie`, `ihr` and `Sie`.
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

  /**
    * The verb with a separable prefix, which stands before its infinitive and
    * participle and after its other forms, as `anmelden`, `meldet an`,
    * `angemeldet`.
    *
    * @param prefix
    *   The prefix, as `an`.
    * @return
    *   The verb with the prefix.
    */
  def separable(prefix: String): Verb = Verb(
    prefix + infinitive,
    present.map(form => s"$form $prefix"),
    prefix + participle,
    imperative.map(form => s"$form $prefix"),
  )

object Verb:

  /** The prefixes that never separate, and take no `ge`. */
  private val inseparable = List(
    "be",
    "emp",
    "ent",
    "er",
    "ge",
    "miss",
    "ver",
    "zer",
  )

  /** The letters after which `m` or `n` keeps an `e` before an ending. */
  private val liquids = "aeiouäöülrh"

  /**
    * A weak verb, all of whose forms German writes by its usual rules:
    * `bewerten` (`bewertest`, `bewertet`), `machen` (`gemacht`), `sammeln`
    * (`sammle`), `heißen` (`du heißt`), `öffnen` (`öffnest`), `studieren`
    * (`studiert`). A strong verb, or one with a separable prefix, is written
    * out whole or made [[Verb.separable]].
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    val stem  = infinitive.stripSuffix("n").stripSuffix("e")
    val small = smallE(infinitive)
    val e     = if keepsE(stem) then "e" else ""
    val s     = if sibilant(stem) then "" else "s"
    val first =
      if small then stem.dropRight(2) + stem.last + "e" else stem + "e"
    val ihr = s"$stem${ e }t"
    Verb(
      infinitive,
      Persons(
        if infinitive.endsWith("ern") then stem + "e" else first,
        s"$stem$e${ s }t",
        ihr,
        infinitive,
        ihr,
        infinitive,
      ),
      participle(infinitive, s"$stem${ e }t"),
      Imperatives(
        if small then first
        else if e.nonEmpty || infinitive.endsWith("ern") then stem + "e"
        else stem,
        s"$infinitive Sie",
        ihr,
        s"$infinitive Sie",
      ),
    )

  /** Whether the infinitive ends in `eln`, whose `e` drops before `e`. */
  private def smallE(infinitive: String): Boolean = infinitive.endsWith("eln")

  /** Whether an `e` comes between the stem and an ending in `t` or `st`. */
  private def keepsE(stem: String): Boolean = stem.endsWith("d") ||
    stem.endsWith("t") ||
    (stem.length > 1 && "mn".contains(stem.last) &&
    !liquids.contains(stem(stem.length - 2)) &&
    stem(stem.length - 2) != stem.last)

  /** Whether the stem ends in a sibilant, after which `st` is `t`. */
  private def sibilant(stem: String): Boolean =
    List("s", "ß", "x", "z").exists(stem.endsWith)

  /** The participle: `ge` before, unless inseparable or in `-ieren`. */
  private def participle(infinitive: String, form: String): String =
    if infinitive.endsWith("ieren") ||
      Prefixes.prefixed(infinitive, inseparable)
    then form
    else "ge" + form
