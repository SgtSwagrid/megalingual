package com.alecdorrington.megalingual
package web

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

    /**
      * Only a negative number has its sign (`-2`, `0`, `2`), and none that
      * rounds to zero.
      */
    case Negative extends Sign("negative")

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
      .map(_.of(code).asInstanceOf[js.UndefOr[String]].toOption)
      .toOption
      .flatten
      .getOrElse(code)

  /**
    * Writes a number as a language does, with its digits and separators
    * (`1,234.5`, `1.234,5`, `۱٬۲۳۴٫۵`).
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
    .map(_.format(value).asInstanceOf[String])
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
    .map(_.format(fraction).asInstanceOf[String])
    .getOrElse(plain(fraction, decimals, sign, times = 100) + "%")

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
  ).map(_.format(moment).asInstanceOf[String]).getOrElse(iso(moment, detail))

  /**
    * Says how long before or after now a moment is, as a language does (`5
    * minutes ago`, `in 2 hours`, `1 day ago`): in seconds within a minute, in
    * minutes within an hour, in hours within a day and in days within a week,
    * each rounded down. Days are always counted, never named (`yesterday`), as
    * they are spans of 24 hours, not days of the calendar. A moment a week or
    * more away is written as a date instead.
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
      spans(
        in,
        if unit == "day" then "always" else "auto",
      ).map(_.format(count, unit).asInstanceOf[String]),
    )
    .getOrElse(date(moment, in, beyond, zone))

  /**
    * The formatter of spans of time for the nearest of a language's lineage the
    * browser has words for: some (Swiss German) it lists without any, and
    * writes as no language does (`+1 h`).
    */
  private def spans(in: Language, numeric: String): Option[js.Dynamic] = in
    .lineage
    .iterator
    .flatMap(
      formatter(
        "RelativeTimeFormat",
        _,
        "numeric" -> numeric,
      ).toOption,
    )
    .find(_.format(1, "hour").asInstanceOf[String] != "+1 h")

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

  /**
    * A number, some times over, written plainly, as no language in particular
    * writes it.
    */
  private def plain
    (
      value: Double,
      decimals: Int,
      sign: Sign,
      times: Int = 1,
    )
    : String =
    Try((BigDecimal(value) * times).setScale(decimals, RoundingMode.HALF_UP))
      .fold(
        _ => (value * times).toString,
        signed(_, sign),
      )

  private def signed(value: BigDecimal, sign: Sign): String =
    // Never by exponent, which `toString` writes a small number by.
    val written = value.bigDecimal.toPlainString
    sign match
      case Sign.Never                   => written.stripPrefix("-")
      case Sign.ExceptZero if value > 0 => s"+$written"
      case Sign.Always if value >= 0    => s"+$written"
      case _                            => written

  /** A moment written by ISO 8601, in UTC, as no language writes it. */
  private def iso(moment: Double, detail: Detail): String =
    Try(new js.Date(moment).toISOString()).fold(
      _ => moment.toString,
      written =>
        if detail == Detail.Time then written.take(16).replace('T', ' ')
        else written.take(10),
    )

  private val day: Double = 86400000.0

  private val week: Double = 7 * day

  private val units: List[(String, Double)] = List(
    "day"    -> day,
    "hour"   -> 3600000.0,
    "minute" -> 60000.0,
  )

  /** A span of milliseconds in the longest unit it fills, rounded down. */
  private def span(milliseconds: Double): (Double, String) =
    val (unit, length) = units
      .find((_, length) => milliseconds.abs >= length)
      .getOrElse("second" -> 1000.0)
    (milliseconds / length).toLong.toDouble -> unit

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
