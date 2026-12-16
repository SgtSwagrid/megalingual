package com.alecdorrington.megalingual
package laminar

import com.raquo.laminar.api.L.*
import munit.FunSuite

class PlacedSuite extends FunSuite:

  private case class Book(title: String, page: String)

  private val phrase = Slotted(
    Book("Emma", "/emma"),
    Book("Ulysses", "/ulysses"),
  )(_.title)((first, second) => s"Readers of $first also borrowed $second.")

  /** Built only by a browser, as Node has no DOM: here, only compiled. */
  def paragraph: HtmlElement = p(
    aria.label := phrase.text,
    phrase.children(book => a(href := book.page, book.title)),
  )

  test("A phrase holding elements says the same in plain text"):
    assertEquals(
      phrase.text,
      "Readers of Emma also borrowed Ulysses.",
    )
    assertEquals(
      phrase.things.map(_.page),
      List("/emma", "/ulysses"),
    )
