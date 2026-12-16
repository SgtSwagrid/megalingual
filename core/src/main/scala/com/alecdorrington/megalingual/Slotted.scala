package com.alecdorrington.megalingual

import com.alecdorrington.megalingual.Slotted.Part

/**
  * A phrase naming some things, cut apart at each place it names one, so that
  * something else may stand there in place of the name: a link in a page, where
  * the phrase alone would give only text. The phrase stays a function from the
  * names to its text, each language putting the names where it will, in any
  * order.
  *
  * @param parts
  *   The phrase's words and the things it names, in the order it has them. A
  *   thing the phrase names twice is there twice, and one it leaves out is not
  *   there.
  *
  * @param text
  *   The phrase as plain text, for where nothing else can stand for a name, as
  *   in an attribute.
  *
  * @tparam A
  *   The things' type.
  */
final case class Slotted[+A](parts: List[Part[A]], text: String):

  /** The things the phrase names, in the order and as often as it does. */
  def things: List[A] = parts.collect:
    case Part.Thing(thing) => thing

  /**
    * Changes each thing the phrase names, as into what stands for it.
    *
    * @param change
    *   What each thing becomes, asked once for each place the thing is named.
    *
    * @tparam B
    *   The type of what the things become.
    *
    * @return
    *   A copy of this phrase with its things changed.
    */
  def map[B](change: A => B): Slotted[B] =
    copy(parts = parts.map(_.map(change)))

object Slotted:

  /** A part of a phrase. */
  enum Part[+A]:

    /** Some of the phrase's own words, with any spaces about them. */
    case Words(text: String)

    /** A thing named there. */
    case Thing(thing: A)

    /** This part with its thing, if it is one, changed. */
    def map[B](change: A => B): Part[B] = this match
      case Words(text)  => Words(text)
      case Thing(thing) => Thing(change(thing))

  /**
    * Cuts apart a phrase naming one thing.
    *
    * @param thing
    *   The thing.
    *
    * @param name
    *   Names a thing, in plain text.
    *
    * @param phrase
    *   The phrase, given the thing's name.
    *
    * @tparam A
    *   The thing's type.
    *
    * @return
    *   The phrase's parts and its text.
    */
  def apply[A]
    (thing: A)
    (name: A => String)
    (phrase: String => String)
    : Slotted[A] = of(List(thing))(name)(names => phrase(names(0)))

  /**
    * Cuts apart a phrase naming two things.
    *
    * @param first
    *   The thing whose name the phrase is given first.
    *
    * @param second
    *   The thing whose name the phrase is given second.
    *
    * @param name
    *   Names a thing, in plain text.
    *
    * @param phrase
    *   The phrase, given the things' names.
    *
    * @tparam A
    *   The things' type.
    *
    * @return
    *   The phrase's parts and its text.
    */
  def apply[A]
    (first: A, second: A)
    (name: A => String)
    (phrase: (String, String) => String)
    : Slotted[A] =
    of(List(first, second))(name)(names => phrase(names(0), names(1)))

  /**
    * Cuts apart a phrase naming three things.
    *
    * @param first
    *   The thing whose name the phrase is given first.
    *
    * @param second
    *   The thing whose name the phrase is given second.
    *
    * @param third
    *   The thing whose name the phrase is given third.
    *
    * @param name
    *   Names a thing, in plain text.
    *
    * @param phrase
    *   The phrase, given the things' names.
    *
    * @tparam A
    *   The things' type.
    *
    * @return
    *   The phrase's parts and its text.
    */
  def apply[A]
    (first: A, second: A, third: A)
    (name: A => String)
    (phrase: (String, String, String) => String)
    : Slotted[A] = of(List(first, second, third))(name)(names =>
    phrase(names(0), names(1), names(2)),
  )

  /**
    * Cuts apart a phrase naming any number of things. The phrase is asked
    * twice: once with the things' names, for its text, and once with a marker
    * for each (private-use characters, which no phrase and no name holds), for
    * where each goes. So a phrase must put the names it is given into its text
    * whole: where it changes its words by a name's letters (an article elided
    * before a vowel), its text is right, but its parts hold the words it has
    * about a marker.
    *
    * @param things
    *   The things, in the order the phrase is given their names.
    *
    * @param name
    *   Names a thing, in plain text.
    *
    * @param phrase
    *   The phrase, given as many names as there are things.
    *
    * @tparam A
    *   The things' type.
    *
    * @return
    *   The phrase's parts and its text.
    */
  def of[A]
    (things: List[A])
    (name: A => String)
    (phrase: List[String] => String)
    : Slotted[A] = Slotted(
    cut(
      phrase(things.indices.toList.map(marker)),
      things.length,
    ).map:
      case Left(words) => Part.Words(words)
      case Right(slot) => Part.Thing(things(slot)),
    phrase(things.map(name)),
  )

  /**
    * Cuts a marked text at its markers.
    *
    * @param marked
    *   A phrase's text, with a marker ([[marker]]) for each name.
    *
    * @param count
    *   The number of things named, beyond which nothing is a marker.
    *
    * @return
    *   The text's words, none of them empty, and the indices its markers name,
    *   in the text's order.
    */
  private[megalingual] def cut
    (marked: String, count: Int)
    : List[Either[String, Int]] =
    val found  = markers.findAllMatchIn(marked).filter(index(_) < count).toList
    val starts = 0 :: found.map(_.end)
    val ends   = found.map(_.start) :+ marked.length
    val words  = starts
      .zip(ends)
      .map((start, end) => Left(marked.substring(start, end)))
    val slots = found.map(at => Right(index(at)))
    words
      .zipAll(slots.map(Some(_)), Left(""), None)
      .flatMap((between, slot) => between :: slot.toList)
      .filterNot(_ == Left(""))

  /** What stands for the name of the thing at an index, to find its place. */
  private[megalingual] def marker(index: Int): String = s"$index"

  private val markers = "(\\d{1,9})".r

  private def index(found: scala.util.matching.Regex.Match): Int = found
    .group(1)
    .toInt
