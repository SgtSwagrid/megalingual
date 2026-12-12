package com.alecdorrington.megalingual.grammar.italian

import com.alecdorrington.megalingual.grammar.{Conjugated, Imperatives, Persons}

/**
  * An Italian verb. The formal commands are those of `Lei` and `Loro`.
  *
  * @param infinitive
  *   The infinitive, as `valutare`.
  * @param gerund
  *   The gerund, as `valutando`.
  * @param participle
  *   The past participle, masculine singular, as `valutato`.
  * @param present
  *   The present tense, `Lei` taking the third person singular.
  * @param imperative
  *   The commands to `tu`, `Lei`, `voi` and `Loro`.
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
    * A verb all of whose forms Italian writes by its usual rules for `-are`,
    * `-ere` and `-ire`, with the spelling `-care`, `-gare` and `-iare` ask
    * (`cerchi`, `mangi`, `studi`). An `-ire` verb taking `isc` (`finisco`) is
    * [[incoative]] instead.
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb = conjugated(infinitive, "")

  /**
    * An `-ire` verb taking `isc` in the singular and the third person plural,
    * as `finire` (`finisco`, `finiamo`).
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def incoative(infinitive: String): Verb = conjugated(infinitive, "isc")

  /** A verb, `isc` coming before the stressed endings. */
  private def conjugated(infinitive: String, isc: String): Verb =
    val stem                              = infinitive.dropRight(3)
    val vowel                             = infinitive.takeRight(3).head
    val first                             = vowel == 'a'
    val long                              = stem + isc
    def at(start: String, ending: String) = before(start, ending, first)
    val second                            = vowel match
      case 'a' => "ate"
      case 'e' => "ete"
      case _   => "ite"
    Verb(
      infinitive,
      stem + (if first then "ando" else "endo"),
      stem +
        (vowel match
          case 'a' => "ato"
          case 'e' => "uto"
          case _   => "ito"),
      Persons(
        long + "o",
        at(long, "i"),
        long + (if first then "a" else "e"),
        at(stem, "iamo"),
        stem + second,
        long + (if first then "ano" else "ono"),
      ),
      Imperatives(
        if first then stem + "a" else at(long, "i"),
        if first then at(stem, "i") else long + "a",
        stem + second,
        if first then at(stem, "ino") else long + "ano",
      ),
    )

  /**
    * A stem before an ending, an ending's `i` dropped after an `i` of the
    * stem's (`mangi`), and `h` kept a first-conjugation `c` or `g` hard
    * (`cerchi`).
    */
  private def before
    (
      stem: String,
      ending: String,
      first: Boolean,
    )
    : String =
    if !ending.startsWith("i") then stem + ending
    else if stem.endsWith("i") then stem + ending.drop(1)
    else if first && (stem.endsWith("c") || stem.endsWith("g")) then
      s"${ stem }h$ending"
    else stem + ending
