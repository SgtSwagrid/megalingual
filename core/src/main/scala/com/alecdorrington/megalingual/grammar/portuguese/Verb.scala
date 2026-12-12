package com.alecdorrington.megalingual.grammar.portuguese

import com.alecdorrington.megalingual.grammar.{
  Conjugated, Imperatives, Persons, Spelling,
}

/**
  * A Portuguese verb. The formal commands are those of `você` and `vocês`.
  *
  * @param infinitive
  *   The infinitive, as `classificar`.
  * @param gerund
  *   The gerund, as `classificando`.
  * @param participle
  *   The past participle, masculine singular, as `classificado`.
  * @param present
  *   The present tense, `você` taking the third person singular.
  * @param imperative
  *   The commands to `tu`, `você`, `vós` and `vocês`.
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
    * A verb all of whose forms Portuguese writes by its usual rules for `-ar`,
    * `-er` and `-ir`, with the spelling changes those rules ask: `classifique`,
    * `chegue`, `comece`, `conheço`, `proteja`. A verb changing its stem
    * (`servir`, `sirvo`), or in `-uir` or `-zir`, is irregular, and is written
    * out whole.
    *
    * @param infinitive
    *   The infinitive.
    * @return
    *   The verb.
    */
  def regular(infinitive: String): Verb =
    val stem  = infinitive.dropRight(2)
    val vowel = infinitive.takeRight(2).head
    Verb(
      infinitive,
      s"$stem${ vowel }ndo",
      stem + (if vowel == 'a' then "ado" else "ido"),
      present(stem, vowel),
      imperative(stem, vowel),
    )

  /** The present tense, by the infinitive's vowel. */
  private def present(stem: String, vowel: Char): Persons =
    val theme  = if vowel == 'a' then 'a' else 'e'
    val second = vowel match
      case 'a' => "ais"
      case 'e' => "eis"
      case _   => "is"
    Persons(
      soft(stem, vowel) + "o",
      s"$stem${ theme }s",
      s"$stem$theme",
      s"$stem${ vowel }mos",
      stem + second,
      s"$stem${ theme }m",
    )

  /**
    * The stem before `o` or `a`, which `-er` and `-ir` verbs spell to keep its
    * sound: `conheç`, `protej`, `disting`.
    */
  private def soft(stem: String, vowel: Char): String =
    if vowel == 'a' then stem
    else
      List("gu" -> "g", "c" -> "ç", "g" -> "j")
        .find((end, _) => stem.endsWith(end))
        .fold(stem)((end, to) => Spelling.ending(stem, end.length, to))

  /** The stem before `e`, which `-ar` verbs spell to keep its sound. */
  private def hard(stem: String): String =
    List("ç" -> "c", "c" -> "qu", "g" -> "gu")
      .find((end, _) => stem.endsWith(end))
      .fold(stem)((end, to) => Spelling.ending(stem, end.length, to))

  /** The commands to `tu`, `você`, `vós` and `vocês`. */
  private def imperative(stem: String, vowel: Char): Imperatives =
    val subjunctive =
      if vowel == 'a' then hard(stem) + "e" else soft(stem, vowel) + "a"
    val theme = if vowel == 'a' then "a" else "e"
    Imperatives(
      stem + theme,
      subjunctive,
      s"$stem${ if vowel == 'i' then "i" else theme + "i" }",
      subjunctive + "m",
    )
