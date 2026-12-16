package com.alecdorrington.megalingual
package laminar

import scala.collection.mutable
import scala.math.BigDecimal.RoundingMode
import scala.scalajs.js
import scala.util.Try

/**
  * The browser's own rules for a language's text (`Intl`), for what Megalingual
  * does not write itself: how a language orders words, how it lists them, what
  * it calls a region, and how it writes numbers, dates and how long ago a
  * moment was. Each asks for the language, else the nearest it is a variety of
  * that the browser knows, and where the browser lacks a rule, each falls back
  * to a plain one. Each of the browser's formatters is made once for a language
  * and kept.
  */
object Intl:

  /** When a number is written with its sign. */
  enum Sign(private[Intl] val display: String):

    /** Only a negative number has its sign (`-2`, `0`, `2`). */
    case Negative extends Sign("auto")

    /** Every number but zero has its sign (`-2`, `0`, `+2`). */
    case ExceptZero extends Sign("exceptZero")

    /** Every number has its sign (`-2`, `+0`, `+2`). */
    case Always extends Sign("always")

    /** No number has its sign (`2`, `0`, `2`). */
    case Never extends Sign("never")

  /** How much of a moment is written. */
  enum Detail(private[Intl] val fields: List[(String, String)]):

    /** Its day and month, the month shortened (`5 Mar`). */
    case Day extends Detail(List("day" -> "numeric", "month" -> "short"))

    /** Its date, in numbers (`05/03/2024`). */
    case Date extends Detail(dated)

    /** Its date and its time of day (`05/03/2024, 14:30:00`). */
    case Time extends Detail(dated ++ timed)

  private def numeric(fields: String*): List[(String, String)] = fields
    .toList
    .map(_ -> "numeric")

  private def dated: List[(String, String)] = numeric("year", "month", "day")

  private def timed: List[(String, String)] =
    numeric("hour", "minute", "second")

  /**
    * Sorts things by their names, as a language orders words.
    *
    * @param things
    *   The things to sort.
    *
    * @param in
    *   The language whose order to follow.
    *
    * @param name
    *   Names each thing in that language.
    *
    * @tparam A
    *   The things' type.
    *
    * @return
    *   The things in order.
    */
  def sorted[A](things: List[A], in: Language)(name: A => String): List[A] =
    val compare = comparison(in)
    things
      .map(thing => thing -> name(thing))
      .sortWith((a, b) => compare(a._2, b._2) < 0)
      .map(_._1)

  /**
    * Joins names into one list, as a language lists things (`Ana, Ben and
    * Cal`).
    *
    * @param names
    *   The names, in order.
    *
    * @param in
    *   The language to list them in.
    *
    * @return
    *   A list of the names.
    */
  def listed(names: List[String], in: Language): String =
    formatter("ListFormat", in, "type" -> "conjunction")
      .map(_.format(js.Array(names*)).asInstanceOf[String])
      .getOrElse(names.mkString(", "))

  /**
    * Names a region as a language names it (`Schweiz` for `CH` in German).
    *
    * @param code
    *   The region's code, as [[Language.region]] gives one: ISO 3166-1's two
    *   letters (`CH`), or UN M.49's three digits (`419`).
    *
    * @param in
    *   The language to name it in.
    *
    * @return
    *   A name for the region, or its code where the browser knows none.
    */
  def region(code: String, in: Language): String =
    formatter("DisplayNames", in, "type" -> "region")
      .flatMap(names => Try(names.of(code).asInstanceOf[js.UndefOr[String]]))
      .toOption
      .flatMap(_.toOption)
      .getOrElse(code)

  /**
    * Writes a number as a language does, with its digits and separators
    * (`1,234.5`, `1.234,5`, `١٬٢٣٤٫٥`).
    *
    * @param value
    *   The number.
    *
    * @param in
    *   The language to write it in.
    *
    * @param decimals
    *   The number of decimal places, to which the number is rounded and which
    *   are all written (`2.0`).
    *
    * @param sign
    *   When the number has its sign.
    *
    * @return
    *   The number as written in the language.
    */
  def number
    (
      value: Double,
      in: Language,
      decimals: Int = 0,
      sign: Sign = Sign.Negative,
    )
    : String = numbers(in, decimals, sign, "style" -> "decimal")
    .flatMap(format(_, value))
    .getOrElse(plain(value, decimals, sign))

  /**
    * Writes a fraction as a percentage, as a language does (`71%`, `71 %`,
    * `%71`).
    *
    * @param fraction
    *   The fraction, where `1` is the whole (`0.71` for `71%`).
    *
    * @param in
    *   The language to write it in.
    *
    * @param decimals
    *   The number of decimal places of the percentage.
    *
    * @param sign
    *   When the percentage has its sign.
    *
    * @return
    *   The percentage as written in the language.
    */
  def percent
    (
      fraction: Double,
      in: Language,
      decimals: Int = 0,
      sign: Sign = Sign.Negative,
    )
    : String = numbers(in, decimals, sign, "style" -> "percent")
    .flatMap(format(_, fraction))
    .getOrElse(plain(fraction * 100, decimals, sign) + "%")

  /**
    * Writes a moment as a language writes dates.
    *
    * @param moment
    *   The moment, in milliseconds since the epoch, as `Date.now()` counts.
    *
    * @param in
    *   The language to write it in.
    *
    * @param detail
    *   How much of the moment to write.
    *
    * @param zone
    *   The time zone to read the moment in, by its IANA name
    *   (`Australia/Sydney`), else the browser's own.
    *
    * @return
    *   The moment as written in the language, or by ISO 8601 in UTC where the
    *   browser knows no way.
    */
  def date
    (
      moment: Double,
      in: Language,
      detail: Detail = Detail.Date,
      zone: Option[String] = None,
    )
    : String = formatter(
    "DateTimeFormat",
    in,
    detail.fields ++ zone.map("timeZone" -> _)*,
  ).flatMap(format(_, moment)).getOrElse(iso(moment, detail))

  /**
    * Says how long before or after now a moment is, as a language does (`5
    * minutes ago`, `yesterday`, `in 2 hours`): in seconds within a minute, in
    * minutes within an hour, in hours within a day and in days within a week,
    * each rounded down. A moment a week or more away is written as a date
    * instead.
    *
    * @param moment
    *   The moment, in milliseconds since the epoch.
    *
    * @param now
    *   The present moment, in milliseconds since the epoch.
    *
    * @param in
    *   The language to say it in.
    *
    * @param beyond
    *   How much of a moment a week or more away is written.
    *
    * @param zone
    *   The time zone to read such a moment in, else the browser's own.
    *
    * @return
    *   How long ago, or how far ahead, the moment is, or its date.
    */
  def relative
    (
      moment: Double,
      now: Double,
      in: Language,
      beyond: Detail = Detail.Day,
      zone: Option[String] = None,
    )
    : String = Option
    .when((moment - now).abs < week)(span(moment - now))
    .flatMap((count, unit) =>
      formatter(
        "RelativeTimeFormat",
        in,
        "numeric" -> "auto",
      ).flatMap(relative => Try(relative.format(count, unit)))
        .map(_.asInstanceOf[String])
        .toOption,
    )
    .getOrElse(date(moment, in, beyond, zone))

  private def comparison(in: Language): (String, String) => Double =
    formatter("Collator", in).fold(
      _ => (a, b) => a.compareTo(b).toDouble,
      collator => (a, b) => collator.compare(a, b).asInstanceOf[Double],
    )

  /** The formatter writing numbers to some decimal places in a language. */
  private def numbers
    (
      in: Language,
      decimals: Int,
      sign: Sign,
      style: (String, String),
    )
    : Try[js.Dynamic] = formatter(
    "NumberFormat",
    in,
    style,
    "minimumFractionDigits" -> decimals.toString,
    "maximumFractionDigits" -> decimals.toString,
    "signDisplay"           -> sign.display,
  )

  /** What a formatter writes for a number or a moment. */
  private def format(formatter: js.Dynamic, value: Double): Try[String] =
    Try(formatter.format(value).asInstanceOf[String])

  /** A number written plainly, as no language in particular writes it. */
  private def plain(value: Double, decimals: Int, sign: Sign): String = Try(
    BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP),
  ).fold(_ => value.toString, signed(_, sign))

  private def signed(value: BigDecimal, sign: Sign): String = sign match
    case Sign.Never                   => value.abs.toString
    case Sign.ExceptZero if value > 0 => s"+$value"
    case Sign.Always if value >= 0    => s"+$value"
    case _                            => value.toString

  /** A moment written by ISO 8601, in UTC, as no language writes it. */
  private def iso(moment: Double, detail: Detail): String =
    Try(new js.Date(moment).toISOString()).fold(
      _ => moment.toString,
      written =>
        if detail == Detail.Time then written.take(16).replace('T', ' ')
        else written.take(10),
    )

  private val units: List[(String, Double)] = List(
    "day"    -> 86400000.0,
    "hour"   -> 3600000.0,
    "minute" -> 60000.0,
    "second" -> 1000.0,
  )

  private val week: Double = 7 * 86400000.0

  /** A span of milliseconds in the longest unit it fills, rounded down. */
  private def span(milliseconds: Double): (Double, String) = units
    .find((_, length) => milliseconds.abs >= length)
    .orElse(units.lastOption)
    .fold(0.0 -> "second")((unit, length) =>
      (milliseconds / length).toLong.toDouble -> unit,
    )

  /** Every formatter made, by its kind, language and options. */
  private val formatters = mutable
    .Map
    .empty[
      (String, Language, Seq[(String, String)]),
      Try[js.Dynamic],
    ]

  /**
    * The browser's formatter of a kind (`NumberFormat`) for a language, made
    * the first time it is asked for, or its failure where the browser has none
    * or refuses the options.
    */
  private def formatter
    (
      kind: String,
      in: Language,
      options: (String, String)*,
    )
    : Try[js.Dynamic] = formatters.getOrElseUpdate(
    (kind, in, options),
    Try(
      js.Dynamic
        .newInstance(js.Dynamic.global.Intl.selectDynamic(kind))(
          js.Array(in.lineage.map(_.code)*),
          js.Dictionary(options*),
        ),
    ),
  )
