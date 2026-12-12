package com.alecdorrington.megalingual.grammar.spanish

import com.alecdorrington.megalingual.grammar.{
  Conjugated, Imperatives, Persons, Spelling,
}

/**
  * A Spanish verb. The formal commands are those of `usted` and `ustedes`.
  *
  * @param infinitive
  *   The infinitive, as `calificar`.
  * @param gerund
  *   The gerund, as `calificando`.
  * @param participle
  *   The past participle, masculine singular, as `calificado`.
  * @param present
  *   The present tense, `usted` taking the third person singular.
  * @param imperative
  *   The commands to `tú`, `usted`, `vosotros` and `ustedes`.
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
    * A verb all of whose forms Spanish writes by its usual rules for `-ar`,
    * `-er` and `-ir`, with the spelling changes those rules ask: `busque`,
    * `pague`, `empiece`, `escoja`, `conozca`, `leyendo`, `leído`. A verb
    * changing its stem (`pensar`, `pienso`) is irregular, and is written out
    * whole.
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    val stem  = infinitive.dropRight(2)
    val first = infinitive.endsWith("ar")
    val vowel = infinitive.takeRight(2).head
    Verb(
      infinitive,
      gerund(stem, first),
      participle(stem, first),
      present(stem, vowel),
      imperative(infinitive, stem, vowel),
    )

  /** The gerund: `ando`, else `iendo`, or `yendo` after a vowel. */
  private def gerund(stem: String, first: Boolean): String =
    if first then stem + "ando"
    else if stem.lastOption.exists(Spelling.vowel) then stem + "yendo"
    else stem + "iendo"

  /** The participle: `ado`, else `ido`, or `ído` after `a`, `e` or `o`. */
  private def participle(stem: String, first: Boolean): String =
    if first then stem + "ado"
    else if stem.lastOption.exists("aeo".contains(_)) then stem + "ído"
    else stem + "ido"

  /** The present tense, by the infinitive's vowel. */
  private def present(stem: String, vowel: Char): Persons =
    val theme  = if vowel == 'a' then 'a' else 'e'
    val second = vowel match
      case 'a' => "áis"
      case 'e' => "éis"
      case _   => "ís"
    Persons(
      firstSingular(stem, vowel),
      s"$stem${ theme }s",
      s"$stem$theme",
      s"$stem${ vowel }mos",
      stem + second,
      s"$stem${ theme }n",
    )

  /** The first person singular, with the spelling changes its `o` asks. */
  private def firstSingular(stem: String, vowel: Char): String =
    if vowel == 'a' then stem + "o" else subjunctiveStem(stem, vowel) + "o"

  /**
    * The stem of the present subjunctive, which the formal commands take: the
    * first person singular's, spelt for the ending that follows.
    */
  private def subjunctiveStem(stem: String, vowel: Char): String =
    if vowel == 'a' then
      List(
        "c"  -> "qu",
        "gu" -> "gü",
        "g"  -> "gu",
        "z"  -> "c",
      ).find((end, _) => stem.endsWith(end))
        .fold(stem)((end, to) => Spelling.ending(stem, end.length, to))
    else if stem.endsWith("gu") then Spelling.ending(stem, 2, "g")
    else if stem.endsWith("g") then Spelling.ending(stem, 1, "j")
    else if stem.endsWith("c") &&
      stem.dropRight(1).lastOption.exists(Spelling.vowel)
    then Spelling.ending(stem, 1, "zc")
    else if stem.endsWith("c") then Spelling.ending(stem, 1, "z")
    else stem

  /** The commands to `tú`, `usted`, `vosotros` and `ustedes`. */
  private def imperative
    (
      infinitive: String,
      stem: String,
      vowel: Char,
    )
    : Imperatives =
    val subjunctive = subjunctiveStem(stem, vowel)
    val ending      = if vowel == 'a' then "e" else "a"
    val theme       = if vowel == 'a' then "a" else "e"
    Imperatives(
      stem + theme,
      subjunctive + ending,
      Spelling.ending(infinitive, 1, "d"),
      s"$subjunctive${ ending }n",
    )
