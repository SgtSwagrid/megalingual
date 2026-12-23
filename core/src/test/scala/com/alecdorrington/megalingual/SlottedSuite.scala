package com.alecdorrington.megalingual

import com.alecdorrington.megalingual.Slotted.{cut, marker}
import com.alecdorrington.megalingual.Slotted.Part.{Thing, Words}
import munit.FunSuite

class SlottedSuite extends FunSuite:

  private case class Book(title: String)

  private val emma    = Book("Emma")
  private val ulysses = Book("Ulysses")
  private val dune    = Book("Dune")

  test("A phrase is cut at each name, wherever its language puts them"):
    val english = Slotted(emma, ulysses)(_.title)((first, second) =>
      s"Readers of $first also borrowed $second.",
    )
    assertEquals(
      english.parts,
      List(
        Words("Readers of "),
        Thing(emma),
        Words(" also borrowed "),
        Thing(ulysses),
        Words("."),
      ),
    )
    assertEquals(
      english.text,
      "Readers of Emma also borrowed Ulysses.",
    )
    val reversed = Slotted(emma, ulysses)(_.title)((first, second) =>
      s"$second wurde auch von Lesern von $first ausgeliehen",
    )
    assertEquals(
      reversed.parts,
      List(
        Thing(ulysses),
        Words(" wurde auch von Lesern von "),
        Thing(emma),
        Words(" ausgeliehen"),
      ),
    )

  test("A phrase of names alone has no words, and one of none only words"):
    assertEquals(
      Slotted(emma, dune)(_.title)(_ + _).parts,
      List(Thing(emma), Thing(dune)),
    )
    assertEquals(
      Slotted.of(List.empty[Book])(_.title)(_ => "No books").parts,
      List(Words("No books")),
    )
    assertEquals(
      Slotted(emma)(_.title)(_ => "").parts,
      Nil,
    )

  test("A thing named twice is there twice, and one left out is not there"):
    val twice = Slotted(emma)(_.title)(title => s"$title: about $title")
    assertEquals(
      twice.parts,
      List(
        Thing(emma),
        Words(": about "),
        Thing(emma),
      ),
    )
    assertEquals(twice.things, List(emma, emma))
    val dropped = Slotted(emma, ulysses, dune)(_.title)((first, _, third) =>
      s"$first and $third",
    )
    assertEquals(dropped.things, List(emma, dune))
    assertEquals(dropped.text, "Emma and Dune")

  test("The text is the phrase's own for the names, whatever it does by them"):
    val elided = Slotted(emma)(_.title): title =>
      if "AEIOU".contains(title.take(1)) then s"l'$title" else s"le $title"
    assertEquals(elided.text, "l'Emma")
    assertEquals(
      elided.parts,
      List(Words("le "), Thing(emma)),
    )

  test("A phrase changing its text's case still has its names found"):
    assertEquals(
      Slotted(emma)(_.title)(title => s"see $title".toUpperCase).parts,
      List(Words("SEE "), Thing(emma)),
    )

  test("Mapping changes each thing where it is named, and keeps the text"):
    val mapped =
      Slotted(emma)(_.title)(title => s"$title, $title").map(_.title.length)
    assertEquals(
      mapped.parts,
      List(Thing(4), Words(", "), Thing(4)),
    )
    assertEquals(mapped.text, "Emma, Emma")

  test("A marker beyond the things named is left as words"):
    assertEquals(
      cut(s"a ${ marker(0) } b ${ marker(7) }", 1),
      List(
        Words("a "),
        Thing(0),
        Words(s" b ${ marker(7) }"),
      ),
    )
