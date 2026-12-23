package com.alecdorrington.megalingual
package web

import com.alecdorrington.megalingual.Language.*
import com.alecdorrington.megalingual.web.Intl.{Detail, Sign}
import munit.FunSuite

class IntlSuite extends FunSuite:

  /** Noon in UTC on the fifth of March 2024. */
  private val noon = 1709640000000.0

  private val minute = 60000.0
  private val hour   = 60 * minute
  private val day    = 24 * hour

  private val utc = Some("UTC")

  /** Text with each kind of space a plain one, as browsers differ in them. */
  private def spaced(text: String): String =
    text.replaceAll("[\\u00A0\\u202F\\u2009]", " ")

  test(
    "Lists are joined as the language lists things, and names sorted as it orders words",
  ):
    assertEquals(
      Intl.listed(List("A", "B", "C"), German),
      "A, B und C",
    )
    assertEquals(Intl.listed(List("A"), German), "A")
    assertEquals(
      Intl.sorted(
        List("Österreich", "Zypern", "Ost"),
        German,
      )(identity),
      List("Ost", "Österreich", "Zypern"),
    )

  test("A region is named as its language names it, else by its code"):
    assertEquals(Intl.region("CH", German), "Schweiz")
    assertEquals(Intl.region("CH", French), "Suisse")
    assertEquals(
      Intl.region("CH", GermanGerman),
      "Schweiz",
    )
    assertEquals(Intl.region("C", English), "C")

  test("A whole number has its language's separators"):
    assertEquals(
      Intl.number(1234567, BritishEnglish),
      "1,234,567",
    )
    assertEquals(
      Intl.number(1234567, GermanGerman),
      "1.234.567",
    )
    assertEquals(
      spaced(Intl.number(1234567, French)),
      "1 234 567",
    )
    assertEquals(Intl.number(2.5, BritishEnglish), "3")
    assertEquals(Intl.number(-2, BritishEnglish), "-2")

  test("A number has as many decimal places as asked for, all written"):
    assertEquals(
      Intl.number(1234.56, BritishEnglish, decimals = 1),
      "1,234.6",
    )
    assertEquals(
      Intl.number(1234.56, German, decimals = 1),
      "1.234,6",
    )
    assertEquals(
      Intl.number(2, BritishEnglish, decimals = 2),
      "2.00",
    )
    assertEquals(
      Intl.number(3.14159, German, decimals = 2),
      "3,14",
    )

  test("A number has its sign when asked for"):
    def signed(value: Double, sign: Sign): String =
      Intl.number(value, BritishEnglish, decimals = 1, sign)
    assertEquals(signed(1.5, Sign.ExceptZero), "+1.5")
    assertEquals(signed(0, Sign.ExceptZero), "0.0")
    assertEquals(signed(-1.5, Sign.ExceptZero), "-1.5")
    assertEquals(signed(0, Sign.Always), "+0.0")
    assertEquals(signed(1.5, Sign.Negative), "1.5")
    assertEquals(signed(-1.5, Sign.Negative), "-1.5")
    assertEquals(signed(-0.04, Sign.Negative), "0.0")
    assertEquals(signed(-1.5, Sign.Never), "1.5")

  test("A number the browser refuses is written plainly, never by exponent"):
    def plain(value: Double, sign: Sign): String = Intl
      .number(
        value,
        BritishEnglish,
        decimals = 101,
        sign,
      )
      .take(6)
    assertEquals(plain(0, Sign.Negative), "0.0000")
    assertEquals(plain(-1.5, Sign.Never), "1.5000")
    assertEquals(plain(1.5, Sign.ExceptZero), "+1.500")

  test("A percentage is written where its language writes the sign"):
    assertEquals(
      Intl.percent(0.71, BritishEnglish),
      "71%",
    )
    assertEquals(
      spaced(Intl.percent(0.71, German)),
      "71 %",
    )
    assertEquals(
      spaced(Intl.percent(0.71, French)),
      "71 %",
    )
    assertEquals(
      Intl.percent(0.715, BritishEnglish, decimals = 1),
      "71.5%",
    )
    assertEquals(
      Intl.percent(0.05, BritishEnglish, sign = Sign.Always),
      "+5%",
    )

  test("A date is written as its language writes dates"):
    assertEquals(
      Intl.date(noon, BritishEnglish, zone = utc),
      "05/03/2024",
    )
    assertEquals(
      Intl.date(noon, AmericanEnglish, zone = utc),
      "3/5/2024",
    )
    assertEquals(
      Intl.date(noon, German, zone = utc),
      "5.3.2024",
    )

  test("A day is written with its month shortened"):
    assertEquals(
      Intl.date(noon, BritishEnglish, Detail.Day, utc),
      "5 Mar",
    )
    assertEquals(
      Intl.date(noon, AmericanEnglish, Detail.Day, utc),
      "Mar 5",
    )
    assertEquals(
      Intl.date(noon, German, Detail.Day, utc),
      "5. März",
    )

  test("A moment's time of day follows its date, in the zone asked for"):
    assertEquals(
      Intl.date(noon, BritishEnglish, Detail.Time, utc),
      "05/03/2024, 12:00:00",
    )
    assertEquals(
      Intl.date(
        noon,
        German,
        Detail.Time,
        Some("Europe/Berlin"),
      ),
      "5.3.2024, 13:00:00",
    )
    assertEquals(
      Intl.date(
        noon,
        BritishEnglish,
        zone = Some("Pacific/Auckland"),
      ),
      "06/03/2024",
    )

  test("A zone the browser does not know leaves the date in ISO 8601"):
    val nowhere = Some("Nowhere/Atlantis")
    assertEquals(
      Intl.date(noon, German, zone = nowhere),
      "2024-03-05",
    )
    assertEquals(
      Intl.date(noon, German, Detail.Time, nowhere),
      "2024-03-05 12:00",
    )

  test("A moment within a week is said by how long ago it was"):
    def ago
      (
        elapsed: Double,
        in: Language = BritishEnglish,
      )
      : String = Intl.relative(noon - elapsed, noon, in, zone = utc)
    assertEquals(ago(0), "now")
    assertEquals(ago(30000), "30 seconds ago")
    assertEquals(ago(5 * minute), "5 minutes ago")
    assertEquals(ago(hour - 1), "59 minutes ago")
    assertEquals(ago(hour), "1 hour ago")
    assertEquals(ago(day - 1), "23 hours ago")
    assertEquals(ago(day), "1 day ago")
    assertEquals(ago(2 * day - 1, German), "vor 1 Tag")
    assertEquals(ago(7 * day - 1), "6 days ago")
    assertEquals(ago(5 * minute, German), "vor 5 Minuten")
    assertEquals(
      ago(5 * minute, SwissGerman),
      "vor 5 Minuten",
    )
    assertEquals(
      ago(5 * minute, French),
      "il y a 5 minutes",
    )

  test("A moment a week or more away is written as a date"):
    assertEquals(
      Intl.relative(
        noon - 7 * day,
        noon,
        BritishEnglish,
        zone = utc,
      ),
      "27 Feb",
    )
    assertEquals(
      Intl.relative(
        noon - 400 * day,
        noon,
        German,
        Detail.Date,
        utc,
      ),
      "30.1.2023",
    )
    assertEquals(
      Intl.relative(
        noon + 30 * day,
        noon,
        BritishEnglish,
        zone = utc,
      ),
      "4 Apr",
    )

  test("A moment yet to come is said by how far ahead it is"):
    assertEquals(
      Intl.relative(noon + 2 * hour, noon, BritishEnglish),
      "in 2 hours",
    )
    assertEquals(
      Intl.relative(noon + day, noon, BritishEnglish),
      "in 1 day",
    )
