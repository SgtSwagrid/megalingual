package com.alecdorrington.megalingual.grammar.german

import com.alecdorrington.megalingual.grammar.{Case, Gender, Number}

/**
  * A German determiner, by which the adjectives after it are declined.
  *
  * @param declension
  *   How adjectives after it are declined.
  */
enum Article(val declension: Declension):

  /** `der`, `die`, `das`. */
  case Definite extends Article(Declension.Weak)

  /** `ein`, `eine`, `ein`, with no plural. */
  case Indefinite extends Article(Declension.Mixed)

  /** `kein`, `keine`, `kein`. */
  case Negative extends Article(Declension.Mixed)

  /** `dieser`, `diese`, `dieses`. */
  case Demonstrative extends Article(Declension.Weak)

  /** `Ihr`, `Ihre`, `Ihr`, the possessive of `Sie`. */
  case Formal extends Article(Declension.Mixed)

  /** No determiner. */
  case Bare extends Article(Declension.Strong)

  /**
    * The determiner before a noun of a gender, in a case and a number.
    *
    * @param grammaticalCase
    *   The case.
    * @param gender
    *   The noun's gender.
    * @param number
    *   The number.
    * @return
    *   The determiner, or nothing where none is written.
    */
  def apply
    (
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : Option[String] = this match
    case Definite   => Some(Table.definite(grammaticalCase, gender, number))
    case Indefinite => Option.when(number == Number.Singular)(
        "ein" + Table.possessive(grammaticalCase, gender, number),
      )
    case Negative =>
      Some("kein" + Table.possessive(grammaticalCase, gender, number))
    case Demonstrative =>
      Some("dies" + Table.strong(grammaticalCase, gender, number))
    case Formal =>
      Some("Ihr" + Table.possessive(grammaticalCase, gender, number))
    case Bare => Option.empty

/** How an adjective is declined, by the determiner before it. */
enum Declension:

  /** After no determiner. */
  case Strong

  /** After `der` and `dieser`. */
  case Weak

  /** After `ein`, `kein` and the possessives. */
  case Mixed

/** German's declension tables. */
private[german] object Table:

  /** A row of a table: masculine, feminine, neuter, plural. */
  private final case class Row
    (
      masculine: String,
      feminine: String,
      neuter: String,
      plural: String,
    ):

    def apply(gender: Gender, number: Number): String =
      if number == Number.Plural then plural
      else
        gender match
          case Gender.Feminine => feminine
          case Gender.Neuter   => neuter
          case _               => masculine

  /** A table: a row for each case. */
  private type Rows = Case => Row

  /** The definite article. */
  private val definiteRows: Rows =
    case Case.Accusative => Row("den", "die", "das", "die")
    case Case.Dative     => Row("dem", "der", "dem", "den")
    case Case.Genitive   => Row("des", "der", "des", "der")
    case _               => Row("der", "die", "das", "die")

  /** The endings of `dieser`, and of adjectives declined strong. */
  private val strongRows: Rows =
    case Case.Accusative => Row("en", "e", "es", "e")
    case Case.Dative     => Row("em", "er", "em", "en")
    case Case.Genitive   => Row("es", "er", "es", "er")
    case _               => Row("er", "e", "es", "e")

  /** The endings of `ein`, `kein` and the possessives. */
  private val possessiveRows: Rows =
    case Case.Accusative => Row("en", "e", "", "e")
    case Case.Dative     => Row("em", "er", "em", "en")
    case Case.Genitive   => Row("es", "er", "es", "er")
    case _               => Row("", "e", "", "e")

  /** The endings of adjectives declined weak. */
  private val weakRows: Rows =
    case Case.Nominative => Row("e", "e", "e", "en")
    case Case.Accusative => Row("en", "e", "e", "en")
    case _               => Row("en", "en", "en", "en")

  /** The endings of adjectives declined mixed. */
  private val mixedRows: Rows =
    case Case.Nominative => Row("er", "e", "es", "en")
    case Case.Accusative => Row("en", "e", "es", "en")
    case _               => Row("en", "en", "en", "en")

  /** The endings of adjectives declined strong: the genitive takes `en`. */
  private val adjectiveRows: Rows =
    case Case.Genitive => Row("en", "er", "en", "er")
    case other         => strongRows(other)

  def definite
    (
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : String = definiteRows(grammaticalCase)(gender, number)

  def strong
    (
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : String = strongRows(grammaticalCase)(gender, number)

  def possessive
    (
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : String = possessiveRows(grammaticalCase)(gender, number)

  def adjective
    (
      declension: Declension,
      grammaticalCase: Case,
      gender: Gender,
      number: Number,
    )
    : String =
    val rows = declension match
      case Declension.Strong => adjectiveRows
      case Declension.Weak   => weakRows
      case Declension.Mixed  => mixedRows
    rows(grammaticalCase)(gender, number)
